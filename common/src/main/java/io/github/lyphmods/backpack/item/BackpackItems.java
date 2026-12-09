package io.github.lyphmods.backpack.item;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.platform.Registrar;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;

/** The backpack item and where it shows in the creative menu. Filled by {@link #register} at startup. */
public final class BackpackItems {
	/** Next to the bundles, the other carried containers. */
	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

	private static BackpackItem backpack;

	private BackpackItems() {
	}

	public static void register(Registrar<Item> registrar) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, LyphBackpack.id("backpack"));
		backpack = new BackpackItem(BackpackBlocks.block(), new Item.Properties()
				.setId(key)
				.stacksTo(1)
				.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		registrar.register(key, backpack);
	}

	public static BackpackItem backpack() {
		return backpack;
	}

	/** The item the backpack follows in its creative tab. Looked up by id, stabler than an {@code Items} field. */
	public static Item creativeTabAnchor() {
		return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("black_bundle"));
	}
}
