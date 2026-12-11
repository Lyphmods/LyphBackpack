package io.github.lyphmods.backpack.core;

/**
 * The lantern hanging on a worn backpack, as a damped pendulum on each of two axes (SPEC.md §14):
 * it lags behind when its wearer speeds up, swings forward when they stop, and settles. Driven by
 * the change of the wearer's velocity, so any frame rate gives the same motion. Angles in radians:
 * {@link #backward()} towards the back of the wearer, {@link #left()} towards their left.
 */
public final class LanternSwing {
	/** Chain length, in blocks: sets how fast it swings (about 0.6 s per swing). */
	static final double LENGTH = 0.3;
	/** Minecraft's gravity, in blocks per second squared. */
	static final double GRAVITY = 32.0;
	/** How quickly a swing dies down, per second. */
	static final double DAMPING = 4.0;
	/** The lantern never swings further than this, whatever happens. */
	public static final double MAX_ANGLE = 0.6;
	/**
	 * Share of a velocity change passed on to the lantern. Players reach full speed within a few
	 * ticks, almost a jolt: a real pendulum would fly up; this keeps a sudden sprint to about 25°.
	 */
	static final double RESPONSE = 0.3;
	/** A velocity change larger than this (blocks per second) is a teleport, not a push. */
	static final double TELEPORT = 20.0;
	private static final double MAX_STEP = 1.0 / 120.0;

	private final Axis backward = new Axis();
	private final Axis left = new Axis();

	/**
	 * Advances by {@code seconds}, after the wearer's velocity changed by {@code forwardChange} and
	 * {@code leftChange} (blocks per second, in their own frame: forward, and towards their left).
	 */
	public void update(double seconds, double forwardChange, double leftChange) {
		if (Math.hypot(forwardChange, leftChange) < TELEPORT) {
			backward.push(forwardChange);
			left.push(-leftChange);
		}
		double remaining = Math.max(0.0, seconds);
		while (remaining > 0.0) {
			double step = Math.min(MAX_STEP, remaining);
			backward.step(step);
			left.step(step);
			remaining -= step;
		}
	}

	public double backward() {
		return backward.angle;
	}

	public double left() {
		return left.angle;
	}

	/** One axis: small-angle pendulum, its pivot moved by the wearer. */
	private static final class Axis {
		double angle;
		double speed;

		/** The pivot's velocity changed: the lantern keeps its own, so it swings the other way. */
		void push(double pivotVelocityChange) {
			speed += RESPONSE * pivotVelocityChange / LENGTH;
		}

		void step(double seconds) {
			speed += (-GRAVITY / LENGTH * angle - DAMPING * speed) * seconds;
			angle += speed * seconds;
			if (Math.abs(angle) > MAX_ANGLE) {
				angle = Math.copySign(MAX_ANGLE, angle);
				speed = 0.0;
			}
		}
	}
}
