package io.github.lyphmods.backpack.fabric;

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
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/** Fabric entry point: registers the common content and wires Fabric's events to the common code. */
public final class LyphBackpackFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		BackpackAttachments.register((key, type) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, key, type));
		BackpackUpgrades.register((key, type) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, key, type));
		BackpackUpgradeRecipe.register((key, serializer) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, key, serializer));
		BackpackBlocks.registerBlocks((key, block) -> Registry.register(BuiltInRegistries.BLOCK, key, block));
		BackpackBlocks.registerBlockEntityTypes((key, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, type));
		BackpackItems.register((key, item) -> Registry.register(BuiltInRegistries.ITEM, key, item));
		BackpackMenus.register((key, type) -> Registry.register(BuiltInRegistries.MENU, key, type),
				factory -> new MenuType<>(factory::create, FeatureFlags.VANILLA_SET));
		CreativeModeTabEvents.modifyOutputEvent(BackpackItems.CREATIVE_TAB)
				.register(output -> output.insertAfter(BackpackItems.creativeTabAnchor(), BackpackItems.backpack(), BackpackItems.upgradeTemplate()));

		WornBackpacks.install(new FabricWornBackpackStorage());
		PayloadTypeRegistry.serverboundPlay().register(BackpackKeyPayload.TYPE, BackpackKeyPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(BackpackKeyPayload.TYPE, (payload, context) -> WornBackpackActions.onKey(context.player()));
		PayloadTypeRegistry.serverboundPlay().register(ZoomPayload.TYPE, ZoomPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ZoomPayload.TYPE, (payload, context) -> WornZoom.onZoom(context.player(), payload.zooming()));
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof ServerPlayer player) {
				ItemEntity drop = WornBackpackActions.takeDeathDrop(player);
				if (drop != null) {
					player.level().addFreshEntity(drop);
				}
			}
		});
		LyphBackpack.init();
	}
}
