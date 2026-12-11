package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.attachment.AttachmentContainer;
import io.github.lyphmods.backpack.attachment.AttachmentSlot;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The backpack screen's logic: a chest-sized grid of {@link BackpackSlot}s, the specialized slots
 * in a side panel (SPEC.md §12), then the player's inventory. Whatever holds the backpack (block
 * entity, worn backpack) supplies both containers; the grid's {@code stillValid} decides when the
 * screen closes.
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

	private final Container grid;

	/** Client side: the server sends the contents. */
	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainer(BackpackStorage.SIZE), new AttachmentContainer());
	}

	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory, Container grid, Container attachments) {
		super(type, containerId);
		checkContainerSize(grid, BackpackStorage.SIZE);
		checkContainerSize(attachments, BackpackAttachment.count());
		this.grid = grid;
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
