package io.github.lyphmods.backpack.compat.dynamiclights;

import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;

/**
 * LambDynamicLights compat (client): makes the lantern stored in a worn backpack light up the
 * world around its wearer (SPEC.md §14, DECISIONS.md 2026-12-11). Only loaded by LambDynamicLights
 * itself, through its {@code lambdynlights:initializer} entrypoint, so nothing here runs without it.
 * The player light source is declared in {@code assets/lyph_backpack/dynamiclights/entity/worn_lantern.json}.
 */
public final class BackpackDynamicLights implements DynamicLightsInitializer {
	@Override
	public void onInitializeDynamicLights(DynamicLightsContext context) {
		WornLanternLuminance.register();
	}
}
