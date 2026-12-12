package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.client.zoom.SpyglassZoom;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Client-side look-up of the backpack a rendered player wears, from the render state's entity id.
 * Reads the synced appearance only (no contents), so it works for every player in view.
 */
public final class WornBackpackRendering {
	private WornBackpackRendering() {
	}

	/** The worn backpack's look, or {@link ItemStack#EMPTY}. */
	public static ItemStack appearance(AvatarRenderState state) {
		Player player = wearer(state);
		return player == null ? ItemStack.EMPTY : WornBackpacks.appearance(player);
	}

	/** The player this render state draws, if it is still in the client's level. */
	public static @Nullable Player wearer(AvatarRenderState state) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null && minecraft.level.getEntity(state.id) instanceof Player player) {
			return player;
		}
		return null;
	}

	/**
	 * Whether this player looks through their backpack's spyglass: known at once for the local
	 * player, synced by the server for the others.
	 */
	public static boolean isZooming(Player player) {
		return player == Minecraft.getInstance().player ? SpyglassZoom.isZooming() : WornBackpacks.isZooming(player);
	}

	/** The cape would go through the backpack: hidden while one is worn (SPEC.md §3). */
	public static boolean hidesCape(AvatarRenderState state) {
		return !appearance(state).isEmpty();
	}
}
