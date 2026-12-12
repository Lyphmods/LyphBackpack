package io.github.lyphmods.backpack.worn;

import io.github.lyphmods.backpack.inventory.BackpackStorage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The contents of the backpack a player wears, while its screen is open. Every change is written
 * back to the worn stack at once, so nothing lives only in the screen. Valid only while that very
 * stack is still worn by a living player: taking it off, dying or being swapped closes the screen,
 * which is what prevents duplication (SPEC.md §8).
 */
public class WornBackpackContainer extends SimpleContainer {
	private final Player wearer;
	private final ItemStack backpack;

	public WornBackpackContainer(Player wearer, ItemStack backpack) {
		super(BackpackStorage.rows(backpack) * 9);
		this.wearer = wearer;
		this.backpack = backpack;
		backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItems());
	}

	@Override
	public void setChanged() {
		super.setChanged();
		List<ItemStack> contents = new ArrayList<>(getContainerSize());
		for (int slot = 0; slot < getContainerSize(); slot++) {
			contents.add(getItem(slot));
		}
		backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
	}

	@Override
	public boolean stillValid(Player player) {
		return player == wearer && wearer.isAlive() && WornBackpacks.get(wearer) == backpack;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return BackpackStorage.canStore(stack);
	}
}
