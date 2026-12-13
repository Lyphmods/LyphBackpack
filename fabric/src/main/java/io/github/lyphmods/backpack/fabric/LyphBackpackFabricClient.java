package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.upgrade.UpgradeTooltip;
import net.minecraft.client.Minecraft;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.client.BackpackBlockEntityRenderer;
import io.github.lyphmods.backpack.client.BackpackKeys;
import io.github.lyphmods.backpack.client.BackpackLayer;
import io.github.lyphmods.backpack.client.CompassHud;
import io.github.lyphmods.backpack.client.WornBackpackRendering;
import io.github.lyphmods.backpack.client.BackpackScreen;
import io.github.lyphmods.backpack.client.zoom.SpyglassZoom;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

/** Fabric client entry point: screen, backpack key, backpack drawn on the back, compass display. */
public final class LyphBackpackFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpgradeTooltip.detailsKeyDown = () -> Minecraft.getInstance().hasShiftDown();
		BackpackMenus.all().forEach(type -> MenuScreens.register(type, BackpackScreen::new));
		BlockEntityRenderers.register(BackpackBlocks.blockEntityType(), BackpackBlockEntityRenderer::new);
		KeyMapping.Category category = KeyMapping.Category.register(LyphBackpack.id("backpack"));
		BackpackKeys.create(category).forEach(KeyMappingHelper::registerKeyMapping);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> BackpackKeys.tick(minecraft, ClientPlayNetworking::send));
		SpyglassZoom.install(ClientPlayNetworking::send);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatarRenderer) {
				helper.register(new BackpackLayer(avatarRenderer, context.getBlockModelResolver()));
			}
		});
		LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER.register(state -> !WornBackpackRendering.hidesCape(state));
		HudElementRegistry.addLast(LyphBackpack.id("compass"), (graphics, deltaTracker) -> CompassHud.extract(graphics));
	}
}
