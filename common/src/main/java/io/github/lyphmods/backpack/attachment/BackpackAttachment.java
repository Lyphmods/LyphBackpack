package io.github.lyphmods.backpack.attachment;

import io.github.lyphmods.backpack.LyphBackpack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The specialized slots of a backpack (SPEC.md §12 to §15): each takes one item of one kind, decided by
 * an item tag so modpacks can add other mods' items. The ordinal is the item's position in the
 * {@code lyph_backpack:attachments} component: append new kinds, never reorder. Some kinds can be
 * switched off without taking the item out (SPEC.md §14): the backpack then carries a marker
 * component, present only while off, named after the kind.
 */
public enum BackpackAttachment {
	SPYGLASS("spyglasses", "spyglass", null),
	LANTERN("lanterns", "lantern", "lantern_unlit"),
	COMPASS("compasses", "compass", "compass_off");

	private final TagKey<Item> accepted;
	private final Identifier emptyIcon;
	private final @Nullable String switchedOffName;

	BackpackAttachment(String tag, String icon, @Nullable String switchedOffName) {
		this.accepted = TagKey.create(Registries.ITEM, LyphBackpack.id(tag));
		this.emptyIcon = LyphBackpack.id("container/slot/" + icon);
		this.switchedOffName = switchedOffName;
	}

	/** Whether a right-click on its slot switches it off and on. */
	public boolean switchable() {
		return switchedOffName != null;
	}

	/** Name of the marker present while switched off (component and placed backpack data), or null if not switchable. */
	public @Nullable String switchedOffName() {
		return switchedOffName;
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
