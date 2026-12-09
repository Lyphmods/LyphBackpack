package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.client.BackpackScreen;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

/** Fabric client entry point: client-only wiring (screens). */
public final class LyphBackpackFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(BackpackMenus.backpack(), BackpackScreen::new);
	}
}
