package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.core.LanternSwing;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;

/**
 * The swinging lantern of each player in view (SPEC.md §14), fed every frame with where they are
 * drawn. Purely visual and client-side; forgotten with the entity.
 */
public final class LanternSwings {
	private static final Map<Entity, Tracker> TRACKERS = new WeakHashMap<>();
	/** Two calls closer than this are the same frame (another pass drawing the player again). */
	private static final double SAME_FRAME = 1.0e-4;

	private LanternSwings() {
	}

	/** Updates and returns the swing of this wearer, drawn at x, z facing {@code bodyYaw} degrees. */
	public static LanternSwing of(Entity wearer, double x, double z, float bodyYaw) {
		return TRACKERS.computeIfAbsent(wearer, entity -> new Tracker()).update(x, z, bodyYaw, System.nanoTime());
	}

	private static final class Tracker {
		private final LanternSwing swing = new LanternSwing();
		private long lastNanos;
		private double lastX;
		private double lastZ;
		private double lastForward;
		private double lastLeft;

		LanternSwing update(double x, double z, float bodyYaw, long nanos) {
			if (lastNanos == 0L) {
				lastNanos = nanos;
				lastX = x;
				lastZ = z;
				return swing;
			}
			double seconds = (nanos - lastNanos) / 1.0e9;
			if (seconds < SAME_FRAME) {
				return swing;
			}
			double velocityX = (x - lastX) / seconds;
			double velocityZ = (z - lastZ) / seconds;
			double yaw = Math.toRadians(bodyYaw);
			// Minecraft's facing: forward = (-sin, 0, cos), left = (-cos, 0, -sin) of the body yaw.
			double forward = -Math.sin(yaw) * velocityX + Math.cos(yaw) * velocityZ;
			double left = -Math.cos(yaw) * velocityX - Math.sin(yaw) * velocityZ;
			swing.update(seconds, forward - lastForward, left - lastLeft);
			lastNanos = nanos;
			lastX = x;
			lastZ = z;
			lastForward = forward;
			lastLeft = left;
			return swing;
		}
	}
}
