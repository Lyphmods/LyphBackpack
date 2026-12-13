package io.github.lyphmods.backpack.upgrade;

import io.github.lyphmods.backpack.inventory.BackpackStorage;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The backpack's tooltip (SPEC.md §10): how full it is, then its upgrades, each in its own muted
 * colour after a small mark, like enchantments in other mods; holding Shift adds a short italic
 * line under each. Texts in {@code en_us}, then {@code fr_fr}, picked by the game's language.
 */
public final class UpgradeTooltip {
	/** Whether the details key (Shift) is held: set by each loader's client entry point; never on a server. */
	public static BooleanSupplier detailsKeyDown = () -> false;

	private static final TextColor MARK = TextColor.fromRgb(0x6B5A48);

	private UpgradeTooltip() {
	}

	public static void append(ItemStack backpack, Consumer<Component> lines) {
		int used = (int) backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().count();
		lines.accept(Component.translatable("tooltip.lyph_backpack.slots", used, BackpackStorage.rows(backpack) * 9)
				.withStyle(ChatFormatting.GRAY));
		boolean any = false;
		boolean details = detailsKeyDown.getAsBoolean();
		for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
			int level = BackpackUpgrades.level(backpack, upgrade);
			if (level == 0) {
				continue;
			}
			any = true;
			MutableComponent line = Component.literal("◆ ").withStyle(style -> style.withColor(MARK))
					.append(upgrade.tooltipLine(level).copy().withStyle(style -> style.withColor(upgrade.color())));
			lines.accept(line);
			if (details) {
				lines.accept(Component.literal("   ").append(Component.translatable("upgrade.lyph_backpack." + upgrade.getSerializedName() + ".description"))
						.withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
			}
		}
		if (any && !details) {
			lines.accept(Component.translatable("tooltip.lyph_backpack.hold_shift").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		}
	}
}
