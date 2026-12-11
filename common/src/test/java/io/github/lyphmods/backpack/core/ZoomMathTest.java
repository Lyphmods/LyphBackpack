package io.github.lyphmods.backpack.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ZoomMathTest {
	@Test
	void scrollingZoomsByStepsWithinLimits() {
		assertEquals(4.0 * ZoomMath.SCROLL_STEP, ZoomMath.scroll(4.0, 1), 1e-9);
		assertEquals(4.0 / ZoomMath.SCROLL_STEP, ZoomMath.scroll(4.0, -1), 1e-9);
		assertEquals(ZoomMath.MAX_ZOOM, ZoomMath.scroll(19.9, 5), 1e-9);
		assertEquals(ZoomMath.MIN_ZOOM, ZoomMath.scroll(1.6, -5), 1e-9);
	}

	@Test
	void approachMovesTowardsTheTargetWhateverTheFrameRate() {
		double oneStep = ZoomMath.approach(1.0, 4.0, 0.1);
		double tenSteps = 1.0;
		for (int i = 0; i < 10; i++) {
			tenSteps = ZoomMath.approach(tenSteps, 4.0, 0.01);
		}
		assertEquals(oneStep, tenSteps, 1e-9);
		assertTrue(oneStep > 1.0 && oneStep < 4.0);
		assertEquals(4.0, ZoomMath.approach(3.9999, 4.0, 0.016), 1e-12, "close enough snaps to the target");
		assertEquals(2.0, ZoomMath.approach(2.0, 4.0, 0.0), 1e-12, "no time, no move");
	}

	@Test
	void sensitivityDropsWithTheZoomButNeverRises() {
		assertEquals(0.25, ZoomMath.sensitivityScale(4.0, 1.0), 1e-9);
		assertEquals(0.5, ZoomMath.sensitivityScale(4.0, 2.0), 1e-9);
		assertEquals(1.0, ZoomMath.sensitivityScale(1.2, 2.0), 1e-9);
		assertEquals(1.0, ZoomMath.sensitivityScale(1.0, 0.25), 1e-9);
	}

	@Test
	void vanillaSensitivityInverseMatchesTheRequestedSpeed() {
		double sensitivity = 0.5;
		double scaled = ZoomMath.vanillaSensitivityFor(sensitivity, 0.25);
		assertEquals(0.25 * Math.pow(0.6 * sensitivity + 0.2, 3), Math.pow(0.6 * scaled + 0.2, 3), 1e-9);
		assertEquals(0.0, ZoomMath.vanillaSensitivityFor(0.0, 0.01), 1e-12, "never below the slowest setting");
	}
}
