package io.github.lyphmods.backpack.worn;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Plays the spyglass sounds of the backpack zoom to the other players, like the vanilla spyglass
 * (SPEC.md §13). The zooming player already heard them locally, so they are excluded. A start is
 * accepted only with a spyglass in the worn backpack, and only once until the matching stop, so a
 * client cannot make others hear sounds the vanilla spyglass could not.
 */
public final class ZoomSounds {
	private static final Set<ServerPlayer> ZOOMING = Collections.newSetFromMap(new WeakHashMap<>());

	private ZoomSounds() {
	}

	public static void onZoom(ServerPlayer player, boolean zooming) {
		if (zooming) {
			if (!BackpackAttachments.has(WornBackpacks.appearance(player), BackpackAttachment.SPYGLASS) || !ZOOMING.add(player)) {
				return;
			}
		} else if (!ZOOMING.remove(player)) {
			return;
		}
		player.level().playSound(player, player.getX(), player.getY(), player.getZ(),
				zooming ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
