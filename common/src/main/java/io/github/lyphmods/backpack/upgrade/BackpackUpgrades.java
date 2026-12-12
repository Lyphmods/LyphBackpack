package io.github.lyphmods.backpack.upgrade;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

/**
 * The upgrade markers: one component per {@link BackpackUpgrade} ({@code lyph_backpack:crafting_grid}),
 * present once the backpack has it. Synced, so the client shows the tooltip and the screen knows
 * what to show.
 */
public final class BackpackUpgrades {
	private static final Map<BackpackUpgrade, DataComponentType<Unit>> MARKERS = new EnumMap<>(BackpackUpgrade.class);

	private BackpackUpgrades() {
	}

	public static void register(Registrar<DataComponentType<?>> registrar) {
		for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
			DataComponentType<Unit> marker = DataComponentType.<Unit>builder()
					.persistent(Unit.CODEC)
					.networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
					.build();
			registrar.register(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, LyphBackpack.id(upgrade.getSerializedName())), marker);
			MARKERS.put(upgrade, marker);
		}
	}

	/** On a backpack item, or on a placed backpack's components (the block entity keeps the marker as is). */
	public static boolean has(DataComponentGetter backpack, BackpackUpgrade upgrade) {
		return backpack.get(MARKERS.get(upgrade)) != null;
	}

	public static void add(ItemStack backpack, BackpackUpgrade upgrade) {
		backpack.set(MARKERS.get(upgrade), Unit.INSTANCE);
	}

	/** One grey line per upgrade the backpack has, in a fixed order. */
	public static void appendTooltip(ItemStack backpack, Consumer<Component> lines) {
		for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
			if (has(backpack, upgrade)) {
				lines.accept(upgrade.tooltipLine());
			}
		}
	}
}
