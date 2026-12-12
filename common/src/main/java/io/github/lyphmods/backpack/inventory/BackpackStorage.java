package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What a backpack accepts (SPEC.md §2): anything the game lets into a carried container
 * ({@link Item#canFitInsideContainerItems()}: no shulker box, no backpack, hence no backpack inside
 * a backpack by any route), minus the {@code lyph_backpack:not_storable} tag for modpacks. And how
 * big it is: three rows, one more per level of the extra rows upgrade (SPEC.md §17).
 */
public final class BackpackStorage {
	public static final int BASE_ROWS = 3;
	public static final int MAX_ROWS = BASE_ROWS + BackpackUpgrade.EXTRA_ROWS.maxLevel();
	/** A backpack without the extra rows upgrade. */
	public static final int BASE_SIZE = BASE_ROWS * 9;
	public static final TagKey<Item> NOT_STORABLE = TagKey.create(Registries.ITEM, LyphBackpack.id("not_storable"));

	private BackpackStorage() {
	}

	/** Rows of a backpack item, or of a placed backpack's components. */
	public static int rows(DataComponentGetter backpack) {
		return BASE_ROWS + BackpackUpgrades.level(backpack, BackpackUpgrade.EXTRA_ROWS);
	}

	public static boolean canStore(ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems() && !stack.is(NOT_STORABLE);
	}
}
