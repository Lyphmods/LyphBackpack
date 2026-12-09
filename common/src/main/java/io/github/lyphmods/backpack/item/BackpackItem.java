package io.github.lyphmods.backpack.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The backpack as an item. Its contents live in the vanilla {@code minecraft:container} component,
 * like a shulker box, so they follow the item everywhere (DECISIONS.md, "Contenu dans l'objet").
 */
public class BackpackItem extends Item {
	public BackpackItem(Item.Properties properties) {
		super(properties);
	}

	/**
	 * No backpack inside another container item: this is the vanilla rule shulker boxes use, so
	 * bundles, shulker boxes and backpacks all refuse it (SPEC.md §2).
	 */
	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	/** Burnt, cactus, despawned in lava…: the contents fall out, like a destroyed shulker box (SPEC.md §7). */
	@Override
	public void onDestroyed(ItemEntity entity) {
		ItemContainerContents contents = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		if (contents != null) {
			ItemUtils.onContainerDestroyed(entity, contents.nonEmptyItemCopyStream());
		}
	}
}
