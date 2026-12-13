package io.github.lyphmods.backpack.upgrade;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringRepresentable;

/**
 * The upgrades a backpack can receive at the smithing table (SPEC.md §10). Each is permanent and
 * kept in a component named after it, so upgrades add up and a modpack's recipe names the upgrade
 * it gives by this name. An upgrade with a {@link #maxLevel()} above 1 is applied once per level
 * (extra rows: one row each time).
 */
public enum BackpackUpgrade implements StringRepresentable {
	CRAFTING_GRID("crafting_grid", 1, 0xD9A55B),
	EXTRA_ROWS("extra_rows", 4, 0x8FBFCC),
	ENDER_POCKET("ender_pocket", 1, 0xB48CD6);

	public static final Codec<BackpackUpgrade> CODEC = StringRepresentable.fromEnum(BackpackUpgrade::values);

	private final String name;
	private final int maxLevel;
	private final TextColor color;

	BackpackUpgrade(String name, int maxLevel, int color) {
		this.name = name;
		this.maxLevel = maxLevel;
		this.color = TextColor.fromRgb(color);
	}

	/** Its tooltip colour: muted, leather gold, sky blue and ender purple. */
	public TextColor color() {
		return color;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	public int maxLevel() {
		return maxLevel;
	}

	/** Its name in the backpack's tooltip, with its level when it has several (UpgradeTooltip adds the colours). */
	public Component tooltipLine(int level) {
		Component line = Component.translatable("upgrade.lyph_backpack." + name);
		if (maxLevel > 1) {
			line = Component.empty().append(line).append(" ").append(Component.translatable("enchantment.level." + level));
		}
		return line;
	}
}
