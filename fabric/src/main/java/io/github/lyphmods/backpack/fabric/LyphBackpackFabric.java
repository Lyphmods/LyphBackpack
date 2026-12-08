package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.LyphBackpack;
import net.fabricmc.api.ModInitializer;

/** Fabric entry point: hands over to the common code. */
public final class LyphBackpackFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		LyphBackpack.init();
	}
}
