package io.github.lyphmods.backpack.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** A slot of the backpack's own grid: refuses what {@link BackpackStorage#canStore} refuses. */
public class BackpackSlot extends Slot {
	public BackpackSlot(Container container, int slot, int x, int y) {
		super(container, slot, x, y);
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return BackpackStorage.canStore(stack);
	}
}
