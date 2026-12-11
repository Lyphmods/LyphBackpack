package io.github.lyphmods.backpack.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LanternSwingTest {
	@Test
	void startingToRunSwingsTheLanternBack() {
		LanternSwing swing = new LanternSwing();
		swing.update(0.05, 5.6, 0.0);
		assertTrue(swing.backward() > 0.0, "it lags behind the wearer");
		assertEquals(0.0, swing.left(), 1e-12);
	}

	@Test
	void steppingLeftSwingsItRight() {
		LanternSwing swing = new LanternSwing();
		swing.update(0.05, 0.0, 4.0);
		assertTrue(swing.left() < 0.0);
	}

	@Test
	void stoppingSwingsItForwardThenItSettles() {
		LanternSwing swing = new LanternSwing();
		swing.update(0.0, 0.0, 0.0);
		swing.update(0.05, -5.6, 0.0);
		assertTrue(swing.backward() < 0.0, "it keeps going when the wearer stops");
		for (int i = 0; i < 300; i++) {
			swing.update(0.016, 0.0, 0.0);
		}
		assertEquals(0.0, swing.backward(), 1e-3, "settles within a few seconds");
	}

	@Test
	void sameMotionWhateverTheFrameRate() {
		LanternSwing slow = new LanternSwing();
		LanternSwing fast = new LanternSwing();
		slow.update(0.0, 5.0, 0.0);
		fast.update(0.0, 5.0, 0.0);
		slow.update(0.1, 0.0, 0.0);
		for (int i = 0; i < 10; i++) {
			fast.update(0.01, 0.0, 0.0);
		}
		assertEquals(slow.backward(), fast.backward(), 0.02);
	}

	@Test
	void neverSwingsTooFarAndIgnoresTeleports() {
		LanternSwing swing = new LanternSwing();
		swing.update(0.05, 19.0, 0.0);
		assertTrue(swing.backward() <= LanternSwing.MAX_ANGLE);
		LanternSwing teleported = new LanternSwing();
		teleported.update(0.05, 500.0, 0.0);
		assertEquals(0.0, teleported.backward(), 1e-12);
	}
}
