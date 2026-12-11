package io.github.lyphmods.backpack.attachment;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The {@code lyph_backpack:attachments} component: what sits in a backpack's specialized slots,
 * one position per {@link BackpackAttachment}. Kept apart from {@code minecraft:container} so that
 * hoppers, comparators and future extra rows never touch it (DECISIONS.md, 2026-12-11). Synced to
 * clients: other players see the lantern, and the zoom checks the spyglass client-side.
 */
public final class BackpackAttachments {
	private static DataComponentType<ItemContainerContents> component;

	private BackpackAttachments() {
	}

	public static void register(Registrar<DataComponentType<?>> registrar) {
		component = DataComponentType.<ItemContainerContents>builder()
				.persistent(ItemContainerContents.CODEC)
				.networkSynchronized(ItemContainerContents.STREAM_CODEC)
				.cacheEncoding()
				.build();
		registrar.register(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, LyphBackpack.id("attachments")), component);
	}

	public static DataComponentType<ItemContainerContents> component() {
		return component;
	}

	/** The item in this slot of a backpack stack, or {@link ItemStack#EMPTY}. A copy. */
	public static ItemStack get(ItemStack backpack, BackpackAttachment slot) {
		NonNullList<ItemStack> items = read(backpack);
		return items.get(slot.index());
	}

	public static boolean has(ItemStack backpack, BackpackAttachment slot) {
		return !get(backpack, slot).isEmpty();
	}

	/** All slots, copied out of the component, sized to {@link BackpackAttachment#count()}. */
	public static NonNullList<ItemStack> read(ItemStack backpack) {
		NonNullList<ItemStack> items = NonNullList.withSize(BackpackAttachment.count(), ItemStack.EMPTY);
		backpack.getOrDefault(component, ItemContainerContents.EMPTY).copyInto(items);
		return items;
	}

	public static ItemContainerContents toComponent(Container slots) {
		List<ItemStack> items = new ArrayList<>(slots.getContainerSize());
		for (int i = 0; i < slots.getContainerSize(); i++) {
			items.add(slots.getItem(i));
		}
		return ItemContainerContents.fromItems(items);
	}

	/**
	 * The light a lantern gives off: that of its block, so a soul lantern or another mod's lantern
	 * keeps its own level. 15 for an item in the lantern tag that is not a block.
	 */
	public static int lanternLight(ItemStack lantern) {
		if (lantern.isEmpty()) {
			return 0;
		}
		if (lantern.getItem() instanceof BlockItem blockItem) {
			return blockItem.getBlock().defaultBlockState().getLightEmission();
		}
		return 15;
	}
}
