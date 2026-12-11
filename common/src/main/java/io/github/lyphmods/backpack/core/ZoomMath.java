package io.github.lyphmods.backpack.core;

/**
 * The spyglass zoom's arithmetic (SPEC.md §13), kept free of Minecraft so it can be unit-tested:
 * limits, mouse-wheel steps, the smooth transition and the mouse sensitivity drop.
 */
public final class ZoomMath {
	public static final double MIN_ZOOM = 1.5;
	public static final double MAX_ZOOM = 20.0;
	/** Zoom factor gained (or lost) per mouse-wheel notch. */
	public static final double SCROLL_STEP = 1.15;
	/** Time constant of the smooth transition: about 63 % of the way after this many seconds. */
	public static final double SMOOTHING_SECONDS = 0.1;
	private static final double SNAP = 0.001;

	private ZoomMath() {
	}

	public static double clamp(double zoom) {
		return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
	}

	/** Positive notches zoom in, negative zoom out. */
	public static double scroll(double zoom, double notches) {
		return clamp(zoom * Math.pow(SCROLL_STEP, notches));
	}

	/** One frame of the smooth transition from {@code current} towards {@code target}, frame-rate independent. */
	public static double approach(double current, double target, double elapsedSeconds) {
		if (elapsedSeconds <= 0.0) {
			return current;
		}
		double next = current + (target - current) * (1.0 - Math.exp(-elapsedSeconds / SMOOTHING_SECONDS));
		return Math.abs(next - target) < SNAP ? target : next;
	}

	/**
	 * Factor applied to mouse movement at this zoom: divided by the zoom so aiming stays as fine as
	 * at normal view, times the player's option, never faster than without zoom.
	 */
	public static double sensitivityScale(double zoom, double option) {
		if (zoom <= 1.0) {
			return 1.0;
		}
		return Math.min(1.0, option / zoom);
	}

	/**
	 * The vanilla mouse-sensitivity setting that moves the view {@code scale} times as fast as
	 * {@code sensitivity}. Vanilla turns the setting s into a speed of (0.6 s + 0.2)³, so the inverse
	 * goes through a cube root; the result never goes below 0, the slowest the setting allows.
	 */
	public static double vanillaSensitivityFor(double sensitivity, double scale) {
		double speedRoot = (0.6 * sensitivity + 0.2) * Math.cbrt(scale);
		return Math.max(0.0, (speedRoot - 0.2) / 0.6);
	}
}
