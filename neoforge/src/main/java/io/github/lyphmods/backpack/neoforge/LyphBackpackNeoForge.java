package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/** NeoForge entry point: hands over to the common code. */
@Mod(LyphBackpack.MOD_ID)
public final class LyphBackpackNeoForge {
	public LyphBackpackNeoForge(IEventBus modBus) {
		LyphBackpack.init();
	}
}
