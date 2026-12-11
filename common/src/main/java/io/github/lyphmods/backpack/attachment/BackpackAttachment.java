package io.github.lyphmods.backpack.attachment;

import io.github.lyphmods.backpack.LyphBackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The specialized slots of a backpack (SPEC.md §12): each takes one item of one kind, decided by
 * an item tag so modpacks can add other mods' items. The ordinal is the item's position in the
 * {@code lyph_backpack:attachments} component: append new kinds, never reorder.
 */
public enum BackpackAttachment {
	SPYGLASS("spyglasses", "spyglass"),
	LANTERN("lanterns", "lantern");

	private final TagKey<Item> accepted;
	private final Identifier emptyIcon;

	BackpackAttachment(String tag, String icon) {
		this.accepted = TagKey.create(Registries.ITEM, LyphBackpack.id(tag));
		this.emptyIcon = LyphBackpack.id("container/slot/" + icon);
	}

	public boolean accepts(ItemStack stack) {
		return stack.is(accepted);
	}

	/** GUI sprite drawn in the empty slot. */
	public Identifier emptyIcon() {
		return emptyIcon;
	}

	public int index() {
		return ordinal();
	}

	public static int count() {
		return values().length;
	}
}
