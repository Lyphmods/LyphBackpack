package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

/**
 * The backpack menu type. Its constructor is private in vanilla and opened by each loader, so the
 * loader builds it from a {@link ClientFactory} (common code cannot call it).
 */
public final class BackpackMenus {
	private static MenuType<BackpackMenu> backpack;

	private BackpackMenus() {
	}

	/** Creates the client-side menu when the server opens a backpack screen. */
	@FunctionalInterface
	public interface ClientFactory {
		BackpackMenu create(int containerId, Inventory inventory);
	}

	public static void register(Registrar<MenuType<?>> registrar, Function<ClientFactory, MenuType<BackpackMenu>> menuTypeMaker) {
		backpack = menuTypeMaker.apply((containerId, inventory) -> new BackpackMenu(backpack, containerId, inventory));
		registrar.register(ResourceKey.create(Registries.MENU, LyphBackpack.id("backpack")), backpack);
	}

	public static MenuType<BackpackMenu> backpack() {
		return backpack;
	}
}
