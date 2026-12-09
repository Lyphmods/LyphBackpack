package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.client.BackpackScreen;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** NeoForge client entry point: client-only wiring (screens). */
@Mod(value = LyphBackpack.MOD_ID, dist = Dist.CLIENT)
public final class LyphBackpackNeoForgeClient {
	public LyphBackpackNeoForgeClient(IEventBus modBus) {
		modBus.addListener(LyphBackpackNeoForgeClient::registerScreens);
	}

	private static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(BackpackMenus.backpack(), BackpackScreen::new);
	}
}
