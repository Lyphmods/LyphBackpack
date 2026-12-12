package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.network.BackpackKeyPayload;
import io.github.lyphmods.backpack.network.ZoomPayload;
import io.github.lyphmods.backpack.upgrade.BackpackUpgradeRecipe;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import io.github.lyphmods.backpack.worn.WornZoom;
import io.github.lyphmods.backpack.worn.WornBackpackActions;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entry point: registers the common content and wires NeoForge's events to the common code. */
@Mod(LyphBackpack.MOD_ID)
public final class LyphBackpackNeoForge {
	public LyphBackpackNeoForge(IEventBus modBus) {
		modBus.addListener(LyphBackpackNeoForge::register);
		modBus.addListener(NeoForgeWornBackpackStorage::register);
		modBus.addListener(LyphBackpackNeoForge::addToCreativeTab);
		modBus.addListener(LyphBackpackNeoForge::registerPayloads);
		NeoForge.EVENT_BUS.addListener(LyphBackpackNeoForge::addDeathDrop);
		WornBackpacks.install(new NeoForgeWornBackpackStorage());
		LyphBackpack.init();
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.DATA_COMPONENT_TYPE, helper -> BackpackAttachments.register(helper::register));
		event.register(Registries.DATA_COMPONENT_TYPE, helper -> BackpackUpgrades.register(helper::register));
		event.register(Registries.RECIPE_SERIALIZER, helper -> BackpackUpgradeRecipe.register(helper::register));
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
			event.insertAfter(new ItemStack(BackpackItems.backpack()), new ItemStack(BackpackItems.upgradeTemplate()),
					CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		}
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1")
				.playToServer(BackpackKeyPayload.TYPE, BackpackKeyPayload.STREAM_CODEC,
						(payload, context) -> WornBackpackActions.onKey((ServerPlayer) context.player()))
				.playToServer(ZoomPayload.TYPE, ZoomPayload.STREAM_CODEC,
						(payload, context) -> WornZoom.onZoom((ServerPlayer) context.player(), payload.zooming()));
	}

	/** Through the death drops list rather than the world, so grave mods collect the backpack too. */
	private static void addDeathDrop(LivingDropsEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) {
			ItemEntity drop = WornBackpackActions.takeDeathDrop(player);
			if (drop != null) {
				event.getDrops().add(drop);
			}
		}
	}
}
