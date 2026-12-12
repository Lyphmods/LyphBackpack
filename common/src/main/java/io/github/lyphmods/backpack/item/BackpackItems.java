package io.github.lyphmods.backpack.item;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.component.ItemContainerContents;

/** The backpack, its upgrade template, and where they show in the creative menu. Filled by {@link #register} at startup. */
public final class BackpackItems {
	/** Next to the bundles, the other carried containers. */
	public static final ResourceKey<CreativeModeTab> CREATIVE_TAB =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

	private static BackpackItem backpack;
	private static SmithingTemplateItem upgradeTemplate;

	private BackpackItems() {
	}

	public static void register(Registrar<Item> registrar) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, LyphBackpack.id("backpack"));
		backpack = new BackpackItem(BackpackBlocks.block(), new Item.Properties()
				.setId(key)
				.stacksTo(1)
				.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY));
		registrar.register(key, backpack);
		ResourceKey<Item> templateKey = ResourceKey.create(Registries.ITEM, LyphBackpack.id("backpack_upgrade_template"));
		upgradeTemplate = createUpgradeTemplate(new Item.Properties().setId(templateKey).rarity(Rarity.UNCOMMON));
		registrar.register(templateKey, upgradeTemplate);
	}

	/**
	 * The leather template that upgrades a backpack at the smithing table (SPEC.md §10). A vanilla
	 * smithing template, so it gets the "Applies to" tooltip and the table's ghost icons.
	 */
	private static SmithingTemplateItem createUpgradeTemplate(Item.Properties properties) {
		return new SmithingTemplateItem(
				Component.translatable("item.lyph_backpack.backpack_upgrade_template.applies_to").withStyle(ChatFormatting.BLUE),
				Component.translatable("item.lyph_backpack.backpack_upgrade_template.ingredients").withStyle(ChatFormatting.BLUE),
				Component.translatable("item.lyph_backpack.backpack_upgrade_template.base_slot"),
				Component.translatable("item.lyph_backpack.backpack_upgrade_template.additions_slot"),
				List.of(LyphBackpack.id("container/slot/backpack")),
				List.of(),
				properties);
	}

	public static SmithingTemplateItem upgradeTemplate() {
		return upgradeTemplate;
	}

	public static BackpackItem backpack() {
		return backpack;
	}

	/** The item the backpack follows in its creative tab. Looked up by id, stabler than an {@code Items} field. */
	public static Item creativeTabAnchor() {
		return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("black_bundle"));
	}
}
