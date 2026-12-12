package io.github.lyphmods.backpack.inventory;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

/**
 * The backpack menu types, one per size (three to seven rows), like vanilla's chest menus: the
 * client builds a screen of the right size from the type alone, with no extra data to send on any
 * loader. Their constructor is private in vanilla and opened by each loader, so the loader builds
 * them from a {@link ClientFactory} (common code cannot call it).
 */
public final class BackpackMenus {
	private static final Map<Integer, MenuType<BackpackMenu>> BY_ROWS = new TreeMap<>();

	private BackpackMenus() {
	}

	/** Creates the client-side menu when the server opens a backpack screen. */
	@FunctionalInterface
	public interface ClientFactory {
		BackpackMenu create(int containerId, Inventory inventory);
	}

	public static void register(Registrar<MenuType<?>> registrar, Function<ClientFactory, MenuType<BackpackMenu>> menuTypeMaker) {
		for (int rows = BackpackStorage.BASE_ROWS; rows <= BackpackStorage.MAX_ROWS; rows++) {
			int size = rows;
			MenuType<BackpackMenu>[] type = new MenuType[1];
			type[0] = menuTypeMaker.apply((containerId, inventory) -> new BackpackMenu(type[0], containerId, inventory, size));
			String name = rows == BackpackStorage.BASE_ROWS ? "backpack" : "backpack_" + rows + "_rows";
			registrar.register(ResourceKey.create(Registries.MENU, LyphBackpack.id(name)), type[0]);
			BY_ROWS.put(rows, type[0]);
		}
	}

	public static MenuType<BackpackMenu> forRows(int rows) {
		return BY_ROWS.get(rows);
	}

	/** Every size, for the loaders to give each one the backpack screen. */
	public static Collection<MenuType<BackpackMenu>> all() {
		return BY_ROWS.values();
	}
}
