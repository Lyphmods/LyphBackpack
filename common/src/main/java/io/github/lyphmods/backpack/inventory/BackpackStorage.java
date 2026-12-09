package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.LyphBackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What a backpack accepts (SPEC.md §2): anything the game lets into a carried container
 * ({@link Item#canFitInsideContainerItems()}: no shulker box, no backpack, hence no backpack inside
 * a backpack by any route), minus the {@code lyph_backpack:not_storable} tag for modpacks.
 */
public final class BackpackStorage {
	public static final int ROWS = 3;
	public static final int SIZE = ROWS * 9;
	public static final TagKey<Item> NOT_STORABLE = TagKey.create(Registries.ITEM, LyphBackpack.id("not_storable"));

	private BackpackStorage() {
	}

	public static boolean canStore(ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems() && !stack.is(NOT_STORABLE);
	}
}
