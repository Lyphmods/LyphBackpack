package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.attachment.AttachmentContainer;
import io.github.lyphmods.backpack.attachment.AttachmentSlot;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The backpack screen's logic: a chest-sized grid of {@link BackpackSlot}s, the specialized slots
 * in a side panel (SPEC.md §12), then the player's inventory. Whatever holds the backpack (block
 * entity, worn backpack) supplies both containers; the grid's {@code stillValid} decides when the
 * screen closes. Right-clicking a switchable slot (lantern, SPEC.md §14; compass, §15) with an
 * empty cursor switches it off or on.
 */
public class BackpackMenu extends AbstractContainerMenu {
	public static final int SLOT_SIZE = 18;
	public static final int GRID_LEFT = 8;
	public static final int GRID_TOP = 18;
	/** Specialized slots: a column right of the chest background (BackpackScreen draws its panel). */
	public static final int ATTACHMENTS_LEFT = 176 + 5;
	public static final int ATTACHMENTS_TOP = GRID_TOP + 7;
	private static final int FIRST_ATTACHMENT = BackpackStorage.SIZE;
	private static final int FIRST_PLAYER_SLOT = FIRST_ATTACHMENT + BackpackAttachment.count();
	private static final int RIGHT_BUTTON = 1;
	/** The compass's lock sound, a little lower when its corner display is switched off (SPEC.md §15). */
	private static final float COMPASS_OFF_PITCH = 0.8F;

	private final Container grid;
	private final AttachmentContainer attachments;

	/** Client side: the server sends the contents. */
	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainer(BackpackStorage.SIZE), new AttachmentContainer());
	}

	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory, Container grid, AttachmentContainer attachments) {
		super(type, containerId);
		checkContainerSize(grid, BackpackStorage.SIZE);
		checkContainerSize(attachments, BackpackAttachment.count());
		this.grid = grid;
		this.attachments = attachments;
		grid.startOpen(inventory.player);
		for (int row = 0; row < BackpackStorage.ROWS; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new BackpackSlot(grid, column + row * 9,
						GRID_LEFT + column * SLOT_SIZE, GRID_TOP + row * SLOT_SIZE));
			}
		}
		for (BackpackAttachment kind : BackpackAttachment.values()) {
			addSlot(new AttachmentSlot(attachments, kind, ATTACHMENTS_LEFT, ATTACHMENTS_TOP + kind.index() * SLOT_SIZE));
		}
		addStandardInventorySlots(inventory, GRID_LEFT, GRID_TOP + BackpackStorage.ROWS * SLOT_SIZE + 13);
		addDataSlot(new DataSlot() {
			/** One bit per kind, set while it is switched off. */
			@Override
			public int get() {
				int bits = 0;
				for (BackpackAttachment kind : attachments.switchedOff()) {
					bits |= 1 << kind.index();
				}
				return bits;
			}

			@Override
			public void set(int bits) {
				for (BackpackAttachment kind : BackpackAttachment.values()) {
					attachments.setOn(kind, (bits & 1 << kind.index()) == 0);
				}
			}
		});
	}

	/** Whether this specialized slot is switched on (the screen dims it when off). */
	public boolean isOn(BackpackAttachment kind) {
		return attachments.isOn(kind);
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		BackpackAttachment kind = slotId >= FIRST_ATTACHMENT && slotId < FIRST_PLAYER_SLOT
				? BackpackAttachment.values()[slotId - FIRST_ATTACHMENT] : null;
		if (kind != null && kind.switchable() && button == RIGHT_BUTTON && input == ContainerInput.PICKUP
				&& getCarried().isEmpty() && slots.get(slotId).hasItem()) {
			toggle(kind, player);
			return;
		}
		super.clicked(slotId, button, input, player);
	}

	/**
	 * Runs on both sides, like every click: the client hears its own sound at once, the server plays
	 * it to the players around (handbook, STYLE.md, "Sounds").
	 */
	private void toggle(BackpackAttachment kind, Player player) {
		boolean on = !attachments.isOn(kind);
		attachments.setOn(kind, on);
		playSwitchSound(kind, on, player);
	}

	private static void playSwitchSound(BackpackAttachment kind, boolean on, Player player) {
		SoundEvent sound = kind == BackpackAttachment.COMPASS ? SoundEvents.LODESTONE_COMPASS_LOCK
				: on ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.CANDLE_EXTINGUISH;
		float pitch = kind == BackpackAttachment.COMPASS && !on ? COMPASS_OFF_PITCH : 1.0F;
		player.level().playSound(player, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, pitch);
	}

	@Override
	public boolean stillValid(Player player) {
		return grid.stillValid(player);
	}

	/**
	 * Shift-click: backpack to inventory; inventory to the matching specialized slot first, then
	 * the grid. The slots' rules still apply.
	 */
	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack moved = stack.copy();
		boolean done;
		if (slotIndex < FIRST_PLAYER_SLOT) {
			done = moveItemStackTo(stack, FIRST_PLAYER_SLOT, slots.size(), true);
		} else {
			done = moveItemStackTo(stack, FIRST_ATTACHMENT, FIRST_PLAYER_SLOT, false)
					|| moveItemStackTo(stack, 0, FIRST_ATTACHMENT, false);
		}
		if (!done) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return moved;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		grid.stopOpen(player);
	}
}
