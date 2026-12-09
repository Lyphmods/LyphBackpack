package io.github.lyphmods.backpack.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The backpack screen's logic: a chest-sized grid of {@link BackpackSlot}s above the player's
 * inventory. Same layout as a single chest, so the client can draw the vanilla chest background.
 * Whatever holds the backpack (block entity, worn backpack) supplies the {@link Container}; its
 * {@code stillValid} decides when the screen closes.
 */
public class BackpackMenu extends AbstractContainerMenu {
	private static final int SLOT_SIZE = 18;
	private static final int GRID_LEFT = 8;
	private static final int GRID_TOP = 18;

	private final Container container;

	/** Client side: the server sends the contents. */
	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory) {
		this(type, containerId, inventory, new SimpleContainer(BackpackStorage.SIZE));
	}

	public BackpackMenu(MenuType<BackpackMenu> type, int containerId, Inventory inventory, Container container) {
		super(type, containerId);
		checkContainerSize(container, BackpackStorage.SIZE);
		this.container = container;
		container.startOpen(inventory.player);
		for (int row = 0; row < BackpackStorage.ROWS; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new BackpackSlot(container, column + row * 9,
						GRID_LEFT + column * SLOT_SIZE, GRID_TOP + row * SLOT_SIZE));
			}
		}
		addStandardInventorySlots(inventory, GRID_LEFT, GRID_TOP + BackpackStorage.ROWS * SLOT_SIZE + 13);
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	/** Shift-click: grid to inventory and back, like a chest; the slots' rules still apply. */
	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack moved = stack.copy();
		boolean fromGrid = slotIndex < BackpackStorage.SIZE;
		boolean done = fromGrid
				? moveItemStackTo(stack, BackpackStorage.SIZE, slots.size(), true)
				: moveItemStackTo(stack, 0, BackpackStorage.SIZE, false);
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
		container.stopOpen(player);
	}
}
