package io.github.lyphmods.backpack.worn;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Where a worn backpack is kept on a player. Each loader stores it in its own data attachment
 * system (saved with the player, kept on death only with keepInventory); slot mods come later
 * (ROADMAP.md, step 6).
 */
public interface WornBackpackStorage {
	/** The worn backpack, or {@link ItemStack#EMPTY}. The returned stack is the stored one, not a copy. */
	ItemStack get(Player player);

	/** Wears this backpack ({@link ItemStack#EMPTY} to take it off). Server side only. */
	void set(Player player, ItemStack backpack);

	/**
	 * What other players see: the worn backpack without its contents, synced to every client
	 * tracking the player (SPEC.md §3). {@link ItemStack#EMPTY} when nothing is worn.
	 */
	ItemStack appearance(Player player);

	/**
	 * Whether the player is looking through the worn backpack's spyglass (SPEC.md §13): synced to
	 * every client tracking the player, never saved.
	 */
	boolean isZooming(Player player);

	/** Server side only, through {@link WornZoom}. */
	void setZooming(Player player, boolean zooming);
}
