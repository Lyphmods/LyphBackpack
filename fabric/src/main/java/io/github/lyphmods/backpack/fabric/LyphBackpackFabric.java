package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import io.github.lyphmods.backpack.item.BackpackItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/** Fabric entry point: registers the common content directly, then hands over to the common code. */
public final class LyphBackpackFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		BackpackBlocks.registerBlocks((key, block) -> Registry.register(BuiltInRegistries.BLOCK, key, block));
		BackpackBlocks.registerBlockEntityTypes((key, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, type));
		BackpackItems.register((key, item) -> Registry.register(BuiltInRegistries.ITEM, key, item));
		BackpackMenus.register((key, type) -> Registry.register(BuiltInRegistries.MENU, key, type),
				factory -> new MenuType<>(factory::create, FeatureFlags.VANILLA_SET));
		CreativeModeTabEvents.modifyOutputEvent(BackpackItems.CREATIVE_TAB)
				.register(output -> output.insertAfter(BackpackItems.creativeTabAnchor(), BackpackItems.backpack()));
		LyphBackpack.init();
	}
}
