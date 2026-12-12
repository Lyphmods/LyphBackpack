package io.github.lyphmods.backpack.client.zoom;

import io.github.lyphmods.backpack.BackpackConfig;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.client.BackpackKeys;
import io.github.lyphmods.backpack.core.ZoomMath;
import io.github.lyphmods.backpack.network.ZoomPayload;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import java.util.function.Consumer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * The zoom given by a spyglass stored in the worn backpack (SPEC.md §13), client-side. Updated
 * once per frame from the field-of-view hook; the mouse and wheel hooks read its state. Suspended
 * while the vanilla spyglass is in use, so the two never stack. Its start and stop are sent to the
 * server so the players around hear the spyglass sounds and see it at the eye (WornZoom).
 */
public final class SpyglassZoom {
	private static double target = 1.0;
	private static double current = 1.0;
	private static long lastFrameNanos;
	private static boolean zooming;
	private static Consumer<CustomPacketPayload> sendToServer = payload -> {
	};

	private SpyglassZoom() {
	}

	/** Set by the loader: how to send a payload to the server. */
	public static void install(Consumer<CustomPacketPayload> sender) {
		sendToServer = sender;
	}

	/** Called by the field-of-view hook every frame: returns the zoomed field of view. */
	public static float modifyFov(float fov) {
		boolean wanted = isWanted(Minecraft.getInstance());
		if (wanted != zooming) {
			target = wanted ? ZoomMath.clamp(BackpackConfig.ZOOM_START.get()) : 1.0;
			play(wanted ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING);
			sendToServer.accept(new ZoomPayload(wanted));
			zooming = wanted;
		}
		long now = System.nanoTime();
		double elapsed = lastFrameNanos == 0L ? 0.0 : (now - lastFrameNanos) / 1.0e9;
		lastFrameNanos = now;
		current = BackpackConfig.ZOOM_SMOOTH.get() ? ZoomMath.approach(current, target, elapsed) : target;
		return (float) (fov / current);
	}

	/** Whether the local player is zooming right now (for the others, the server syncs it: WornZoom). */
	public static boolean isZooming() {
		return zooming;
	}

	/** Mouse wheel while zooming: adjusts the zoom and returns true so the hotbar does not scroll. */
	public static boolean onScroll(double verticalOffset) {
		if (!zooming || verticalOffset == 0.0) {
			return false;
		}
		target = ZoomMath.scroll(target, Math.signum(verticalOffset));
		return true;
	}

	/** Factor for mouse movement: lower while zoomed (SPEC.md §13). */
	public static double sensitivityScale() {
		return ZoomMath.sensitivityScale(current, BackpackConfig.ZOOM_SENSITIVITY.get());
	}

	private static boolean isWanted(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		return player != null
				&& BackpackKeys.zoom().isDown()
				&& minecraft.gui.screen() == null
				&& player.isAlive()
				&& !player.isSpectator()
				&& !player.isScoping()
				&& BackpackAttachments.has(WornBackpacks.appearance(player), BackpackAttachment.SPYGLASS);
	}

	private static void play(SoundEvent sound) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
	}
}
