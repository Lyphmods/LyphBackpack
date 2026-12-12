package io.github.lyphmods.backpack.upgrade;

import com.mojang.serialization.Codec;
import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

/**
 * The upgrade components: one per {@link BackpackUpgrade} ({@code lyph_backpack:crafting_grid}),
 * holding its level, present once the backpack has it. Synced, so the client shows the tooltip.
 */
public final class BackpackUpgrades {
	private static final Map<BackpackUpgrade, DataComponentType<Integer>> LEVELS = new EnumMap<>(BackpackUpgrade.class);

	private BackpackUpgrades() {
	}

	public static void register(Registrar<DataComponentType<?>> registrar) {
		for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
			DataComponentType<Integer> level = DataComponentType.<Integer>builder()
					.persistent(Codec.intRange(1, upgrade.maxLevel()))
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build();
			registrar.register(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, LyphBackpack.id(upgrade.getSerializedName())), level);
			LEVELS.put(upgrade, level);
		}
	}

	/** The component holding this upgrade's level, for a placed backpack that keeps it itself. */
	public static DataComponentType<Integer> component(BackpackUpgrade upgrade) {
		return LEVELS.get(upgrade);
	}

	/** On a backpack item, or on a placed backpack's components; 0 without the upgrade. */
	public static int level(DataComponentGetter backpack, BackpackUpgrade upgrade) {
		Integer level = backpack.get(LEVELS.get(upgrade));
		return level == null ? 0 : level;
	}

	public static boolean has(DataComponentGetter backpack, BackpackUpgrade upgrade) {
		return level(backpack, upgrade) > 0;
	}

	public static boolean isMaxed(DataComponentGetter backpack, BackpackUpgrade upgrade) {
		return level(backpack, upgrade) >= upgrade.maxLevel();
	}

	/** One more level, up to the upgrade's last. */
	public static void add(ItemStack backpack, BackpackUpgrade upgrade) {
		backpack.set(LEVELS.get(upgrade), Math.min(level(backpack, upgrade) + 1, upgrade.maxLevel()));
	}

	/** Writes a level kept elsewhere (placed backpack) back into components. */
	public static void store(BackpackUpgrade upgrade, int level, DataComponentMap.Builder components) {
		if (level > 0) {
			components.set(LEVELS.get(upgrade), level);
		}
	}

	/** One grey line per upgrade the backpack has, in a fixed order. */
	public static void appendTooltip(ItemStack backpack, Consumer<Component> lines) {
		for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
			int level = level(backpack, upgrade);
			if (level > 0) {
				lines.accept(upgrade.tooltipLine(level));
			}
		}
	}
}
