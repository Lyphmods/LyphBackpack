package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.client.BackpackKeys;
import io.github.lyphmods.backpack.client.BackpackScreen;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;

/** Fabric client entry point: screen, backpack key. */
public final class LyphBackpackFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(BackpackMenus.backpack(), BackpackScreen::new);
		KeyMapping.Category category = KeyMapping.Category.register(LyphBackpack.id("backpack"));
		KeyMappingHelper.registerKeyMapping(BackpackKeys.create(category));
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> BackpackKeys.tick(minecraft, ClientPlayNetworking::send));
	}
}
