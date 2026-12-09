package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import io.github.lyphmods.backpack.item.BackpackItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entry point: registers the common content in NeoForge's events, then hands over to the common code. */
@Mod(LyphBackpack.MOD_ID)
public final class LyphBackpackNeoForge {
	public LyphBackpackNeoForge(IEventBus modBus) {
		modBus.addListener(LyphBackpackNeoForge::register);
		modBus.addListener(LyphBackpackNeoForge::addToCreativeTab);
		LyphBackpack.init();
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.BLOCK, helper -> BackpackBlocks.registerBlocks(helper::register));
		event.register(Registries.BLOCK_ENTITY_TYPE, helper -> BackpackBlocks.registerBlockEntityTypes(helper::register));
		event.register(Registries.ITEM, helper -> BackpackItems.register(helper::register));
		event.register(Registries.MENU, helper -> BackpackMenus.register(helper::register,
				factory -> new MenuType<>(factory::create, FeatureFlags.VANILLA_SET)));
	}

	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey().equals(BackpackItems.CREATIVE_TAB)) {
			event.insertAfter(new ItemStack(BackpackItems.creativeTabAnchor()), new ItemStack(BackpackItems.backpack()),
					CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		}
	}
}
