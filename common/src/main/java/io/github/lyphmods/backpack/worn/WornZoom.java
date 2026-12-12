package io.github.lyphmods.backpack.worn;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Server side of the backpack zoom (SPEC.md §13): records who is zooming, synced to the players
 * around so they see the spyglass at the zoomer's eye, and plays them the spyglass sounds, like
 * the vanilla spyglass. The zooming player already heard them locally, so they are excluded. A
 * start is accepted only with a spyglass in the worn backpack, and only once until the matching
 * stop, so a client cannot make others hear sounds the vanilla spyglass could not.
 */
public final class WornZoom {
	private WornZoom() {
	}

	public static void onZoom(ServerPlayer player, boolean zooming) {
		if (zooming == WornBackpacks.isZooming(player)
				|| zooming && !BackpackAttachments.has(WornBackpacks.appearance(player), BackpackAttachment.SPYGLASS)) {
			return;
		}
		WornBackpacks.setZooming(player, zooming);
		player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
				zooming ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
