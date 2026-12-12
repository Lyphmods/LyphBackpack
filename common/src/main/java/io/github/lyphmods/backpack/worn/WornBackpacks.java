package io.github.lyphmods.backpack.worn;

import java.util.Objects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Single entry point to the backpack a player wears, whatever stores it. The loader installs its
 * {@link WornBackpackStorage} at startup.
 */
public final class WornBackpacks {
	private static WornBackpackStorage storage;

	private WornBackpacks() {
	}

	public static void install(WornBackpackStorage loaderStorage) {
		storage = Objects.requireNonNull(loaderStorage);
	}

	public static ItemStack get(Player player) {
		return storage.get(player);
	}

	public static boolean isWearing(Player player) {
		return !get(player).isEmpty();
	}

	public static void set(Player player, ItemStack backpack) {
		storage.set(player, backpack);
	}

	public static ItemStack appearance(Player player) {
		return storage.appearance(player);
	}

	public static boolean isZooming(Player player) {
		return storage.isZooming(player);
	}

	public static void setZooming(Player player, boolean zooming) {
		storage.setZooming(player, zooming);
	}

	/** The look of a backpack without its contents: what is synced to other players. */
	public static ItemStack appearanceOf(ItemStack backpack) {
		if (backpack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack look = backpack.copy();
		look.remove(DataComponents.CONTAINER);
		return look;
	}
}
