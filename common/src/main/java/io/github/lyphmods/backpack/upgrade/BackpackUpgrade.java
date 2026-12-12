package io.github.lyphmods.backpack.upgrade;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/**
 * The upgrades a backpack can receive at the smithing table (SPEC.md §10). Each is permanent and
 * kept as a marker component named after it, so upgrades add up and a modpack's recipe names the
 * upgrade it gives by this name.
 */
public enum BackpackUpgrade implements StringRepresentable {
	CRAFTING_GRID("crafting_grid");

	public static final Codec<BackpackUpgrade> CODEC = StringRepresentable.fromEnum(BackpackUpgrade::values);

	private final String name;

	BackpackUpgrade(String name) {
		this.name = name;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	/** Its line in the backpack's tooltip, grey like an enchantment. */
	public Component tooltipLine() {
		return Component.translatable("upgrade.lyph_backpack." + name).withStyle(ChatFormatting.GRAY);
	}
}
