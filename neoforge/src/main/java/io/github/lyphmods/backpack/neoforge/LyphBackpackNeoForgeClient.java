package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.upgrade.UpgradeTooltip;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.client.BackpackBlockEntityRenderer;
import io.github.lyphmods.backpack.client.BackpackKeys;
import io.github.lyphmods.backpack.client.BackpackLayer;
import io.github.lyphmods.backpack.client.CompassHud;
import io.github.lyphmods.backpack.client.SpyglassAtEye;
import io.github.lyphmods.backpack.client.WornBackpackRendering;
import io.github.lyphmods.backpack.client.zoom.SpyglassZoom;
import io.github.lyphmods.backpack.core.ZoomMath;
import io.github.lyphmods.backpack.client.BackpackScreen;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge client entry point: screen, keys, backpack drawn on the back, spyglass zoom (mouse and wheel through NeoForge's events), compass display. */
@Mod(value = LyphBackpack.MOD_ID, dist = Dist.CLIENT)
public final class LyphBackpackNeoForgeClient {
	public LyphBackpackNeoForgeClient(IEventBus modBus) {
		UpgradeTooltip.detailsKeyDown = () -> Minecraft.getInstance().hasShiftDown();
		modBus.addListener(LyphBackpackNeoForgeClient::registerScreens);
		modBus.addListener(LyphBackpackNeoForgeClient::registerKeys);
		modBus.addListener(LyphBackpackNeoForgeClient::addLayers);
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
				event.registerBlockEntityRenderer(BackpackBlocks.blockEntityType(), BackpackBlockEntityRenderer::new));
		modBus.addListener(LyphBackpackNeoForgeClient::adjustPlayerRenderStates);
		modBus.addListener((RegisterGuiLayersEvent event) ->
				event.registerAboveAll(LyphBackpack.id("compass"), (graphics, deltaTracker) -> CompassHud.extract(graphics)));
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) ->
				BackpackKeys.tick(Minecraft.getInstance(), payload -> ClientPacketDistributor.sendToServer(payload)));
		SpyglassZoom.install(payload -> ClientPacketDistributor.sendToServer(payload));
		NeoForge.EVENT_BUS.addListener(LyphBackpackNeoForgeClient::slowTurnWhileZooming);
		NeoForge.EVENT_BUS.addListener(LyphBackpackNeoForgeClient::scrollZoom);
	}

	private static void slowTurnWhileZooming(CalculatePlayerTurnEvent event) {
		double scale = SpyglassZoom.sensitivityScale();
		if (scale < 1.0) {
			event.setMouseSensitivity(ZoomMath.vanillaSensitivityFor(event.getMouseSensitivity(), scale));
		}
	}

	private static void scrollZoom(InputEvent.MouseScrollingEvent event) {
		if (SpyglassZoom.onScroll(event.getScrollDeltaY())) {
			event.setCanceled(true);
		}
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		BackpackMenus.all().forEach(type -> event.register(type, BackpackScreen::new));
	}

	private static void registerKeys(RegisterKeyMappingsEvent event) {
		KeyMapping.Category category = new KeyMapping.Category(LyphBackpack.id("backpack"));
		event.registerCategory(category);
		BackpackKeys.create(category).forEach(event::register);
	}

	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (var skin : event.getSkins()) {
			AvatarRenderer<?> renderer = event.getPlayerRenderer(skin);
			if (renderer != null) {
				renderer.addLayer(new BackpackLayer(renderer, event.getContext().getBlockModelResolver()));
			}
		}
	}

	/** Cape hidden under the backpack; spyglass at the eye while zooming (Fabric: AvatarRendererMixin). */
	private static void adjustPlayerRenderStates(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				if (WornBackpackRendering.hidesCape(state)) {
					state.showCape = false;
				}
				if (avatar instanceof Player player) {
					SpyglassAtEye.apply(player, state);
				}
			}
		});
	}
}
