package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.attachment.AttachmentContainer;
import io.github.lyphmods.backpack.attachment.AttachmentSlot;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import java.util.Optional;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The backpack screen's logic: a chest-sized grid of {@link BackpackSlot}s, the specialized slots
 * in a side panel (SPEC.md §12), then the player's inventory. Whatever holds the backpack (block
 * entity, worn backpack) supplies both containers; the grid's {@code stillValid} decides when the
 * screen closes. Right-clicking a switchable slot (lantern, SPEC.md §14; compass, §15) with an
 * empty cursor switches it off or on.
 *
 * <p>The crafting grid upgrade (SPEC.md §16) adds a 3×3 grid and its result in a panel on the left.
 * Its slots come last and always exist, so the other slots keep their numbers; they are only
 * active once the backpack has the upgrade, which a data slot tells the client. Like a crafting
 * table, the grid holds nothing: it empties into the player's inventory when the screen closes.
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
	private static final int FIRST_CRAFTING_SLOT = FIRST_PLAYER_SLOT + 36;
	private static final int RESULT_SLOT = FIRST_CRAFTING_SLOT + 9;
	/** Crafting panel: left of the chest background, its right border hidden under the chest's (BackpackScreen). */
	public static final int CRAFTING_PANEL_LEFT = -67;
	public static final int CRAFTING_LEFT = CRAFTING_PANEL_LEFT + 8;
	public static final int CRAFTING_TOP = GRID_TOP + 7;
	public static final int RESULT_LEFT = CRAFTING_LEFT + SLOT_SIZE;
	public static final int RESULT_TOP = CRAFTING_TOP + 3 * SLOT_SIZE + 14;
	private static final int RIGHT_BUTTON = 1;
	/** The compass's lock sound, a little lower when its corner display is switched off (SPEC.md §15). */
	private static final float COMPASS_OFF_PITCH = 0.8F;

	private final Container grid;
	private final AttachmentContainer attachments;
	private final Player player;
	private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 3, 3);
	private final ResultContainer resultSlots = new ResultContainer();
	/** Whether the backpack has the crafting grid upgrade: set by the server, synced to the client. */
	private boolean craftingGrid;

	/** Client side: the server sends the contents, and whether the crafting grid is there. */
	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainer(BackpackStorage.SIZE), new AttachmentContainer(), false);
	}

	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory, Container grid, AttachmentContainer attachments,
			boolean craftingGrid) {
		super(type, containerId);
		this.player = inventory.player;
		this.craftingGrid = craftingGrid;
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
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 3; column++) {
				addSlot(new CraftingGridSlot(craftSlots, column + row * 3,
						CRAFTING_LEFT + column * SLOT_SIZE, CRAFTING_TOP + row * SLOT_SIZE));
			}
		}
		addSlot(new ResultSlot(player, craftSlots, resultSlots, 0, RESULT_LEFT, RESULT_TOP) {
			@Override
			public boolean isActive() {
				return BackpackMenu.this.craftingGrid;
			}

			@Override
			public boolean mayPickup(Player player) {
				return BackpackMenu.this.craftingGrid && super.mayPickup(player);
			}
		});
		addDataSlot(new DataSlot() {
			@Override
			public int get() {
				return BackpackMenu.this.craftingGrid ? 1 : 0;
			}

			@Override
			public void set(int value) {
				BackpackMenu.this.craftingGrid = value != 0;
			}
		});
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

	/** Whether the backpack has the crafting grid upgrade (the screen draws its panel). */
	public boolean hasCraftingGrid() {
		return craftingGrid;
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

	/** The crafting grid changed: work out its result, on the server like a crafting table. */
	@Override
	public void slotsChanged(Container container) {
		if (container == craftSlots && craftingGrid && player instanceof ServerPlayer serverPlayer
				&& serverPlayer.level() instanceof ServerLevel level) {
			CraftingInput input = craftSlots.asCraftInput();
			ItemStack result = ItemStack.EMPTY;
			Optional<RecipeHolder<CraftingRecipe>> recipe = level.getServer().getRecipeManager()
					.getRecipeFor(RecipeType.CRAFTING, input, level);
			if (recipe.isPresent() && resultSlots.setRecipeUsed(serverPlayer, recipe.get())) {
				ItemStack assembled = recipe.get().value().assemble(input);
				if (assembled.isItemEnabled(level.enabledFeatures())) {
					result = assembled;
				}
			}
			resultSlots.setItem(0, result);
			setRemoteSlot(RESULT_SLOT, result);
			serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), RESULT_SLOT, result));
		}
		super.slotsChanged(container);
	}

	@Override
	public boolean stillValid(Player player) {
		return grid.stillValid(player);
	}

	/**
	 * Shift-click: backpack to inventory; inventory to the matching specialized slot first, then
	 * the grid. The slots' rules still apply. The crafting grid goes to the inventory, never back
	 * into it; its result crafts as many as fit, like a crafting table.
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
		if (slotIndex == RESULT_SLOT) {
			stack.getItem().onCraftedBy(stack, player);
			if (!moveItemStackTo(stack, FIRST_PLAYER_SLOT, FIRST_CRAFTING_SLOT, true)) {
				return ItemStack.EMPTY;
			}
			slot.onQuickCraft(stack, moved);
			done = true;
		} else if (slotIndex < FIRST_PLAYER_SLOT || slotIndex >= FIRST_CRAFTING_SLOT) {
			done = moveItemStackTo(stack, FIRST_PLAYER_SLOT, FIRST_CRAFTING_SLOT, true);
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
		if (slotIndex == RESULT_SLOT) {
			if (stack.getCount() == moved.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(player, stack);
		}
		return moved;
	}

	/** Like a crafting table: what is left in the grid goes back to the inventory, or at the player's feet. */
	@Override
	public void removed(Player player) {
		super.removed(player);
		grid.stopOpen(player);
		if (!player.level().isClientSide()) {
			clearContainer(player, craftSlots);
		}
	}

	/** A crafting grid slot: only there once the backpack has the upgrade. */
	private class CraftingGridSlot extends Slot {
		CraftingGridSlot(Container container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean isActive() {
			return craftingGrid;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return craftingGrid;
		}
	}
}
