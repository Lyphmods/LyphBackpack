package io.github.lyphmods.backpack;

import io.github.lyphmods.core.api.ConfigOption;
import io.github.lyphmods.core.api.LyphConfig;
import io.github.lyphmods.core.api.Scope;

/**
 * LyphBackpack's options, shown in LyphCore's Lyph menu. All client options: each player tunes
 * their own zoom (SPEC.md §13) and places their own compass (§15).
 */
public final class BackpackConfig {
	private static final LyphConfig.Builder BUILDER = LyphConfig.builder(LyphBackpack.MOD_ID);

	/** Zoom factor each press of the zoom key starts from. */
	public static final ConfigOption<Double> ZOOM_START = BUILDER.doubleRange("zoom.start", 4.0, 1.5, 10.0, Scope.CLIENT);
	/** Ease the field of view in and out instead of jumping. */
	public static final ConfigOption<Boolean> ZOOM_SMOOTH = BUILDER.bool("zoom.smooth", true, Scope.CLIENT);
	/** Multiplies the automatic sensitivity drop while zoomed (1 = sensitivity divided by the zoom factor). */
	public static final ConfigOption<Double> ZOOM_SENSITIVITY = BUILDER.doubleRange("zoom.sensitivity", 1.0, 0.25, 2.0, Scope.CLIENT);

	/** Corner of the screen where the backpack's compass shows. */
	public static final ConfigOption<HudCorner> COMPASS_CORNER = BUILDER.choice("compass.corner", HudCorner.TOP_LEFT, Scope.CLIENT);

	public static final LyphConfig CONFIG = BUILDER.build();

	private BackpackConfig() {
	}
}
