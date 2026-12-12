package io.github.lyphmods.backpack.attachment;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The {@code lyph_backpack:attachments} component: what sits in a backpack's specialized slots,
 * one position per {@link BackpackAttachment}. Kept apart from {@code minecraft:container} so that
 * hoppers, comparators and future extra rows never touch it (DECISIONS.md, 2026-12-11). Synced to
 * clients: other players see the lantern, and the zoom checks the spyglass client-side. Each
 * switchable kind has a marker component, present while it is switched off ({@code
 * lyph_backpack:lantern_unlit}, SPEC.md §14); absent means on, so older backpacks need nothing.
 */
public final class BackpackAttachments {
	private static DataComponentType<ItemContainerContents> component;
	private static final Map<BackpackAttachment, DataComponentType<Unit>> SWITCHED_OFF = new EnumMap<>(BackpackAttachment.class);

	private BackpackAttachments() {
	}

	public static void register(Registrar<DataComponentType<?>> registrar) {
		component = DataComponentType.<ItemContainerContents>builder()
				.persistent(ItemContainerContents.CODEC)
				.networkSynchronized(ItemContainerContents.STREAM_CODEC)
				.cacheEncoding()
				.build();
		registrar.register(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, LyphBackpack.id("attachments")), component);
		for (BackpackAttachment kind : BackpackAttachment.values()) {
			if (kind.switchable()) {
				DataComponentType<Unit> off = DataComponentType.<Unit>builder()
						.persistent(Unit.CODEC)
						.networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
						.build();
				registrar.register(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, LyphBackpack.id(kind.switchedOffName())), off);
				SWITCHED_OFF.put(kind, off);
			}
		}
	}

	/** The marker present while this switchable kind is off. */
	public static DataComponentType<Unit> switchedOffComponent(BackpackAttachment kind) {
		return SWITCHED_OFF.get(kind);
	}

	/** Whether this slot of a backpack is switched on (true for a kind that cannot be switched off). */
	public static boolean isOn(ItemStack backpack, BackpackAttachment kind) {
		return !kind.switchable() || !backpack.has(SWITCHED_OFF.get(kind));
	}

	/** The light this backpack's lantern gives off: 0 without a lantern or when it is switched off. */
	public static int light(ItemStack backpack) {
		return isOn(backpack, BackpackAttachment.LANTERN) ? lanternLight(get(backpack, BackpackAttachment.LANTERN)) : 0;
	}

	/** Fills the slots of an open screen from a backpack stack. */
	public static void loadInto(AttachmentContainer slots, ItemStack backpack) {
		slots.load(backpack.getOrDefault(component, ItemContainerContents.EMPTY), switchedOff(backpack::has));
	}

	/** Fills the slots from components (a placed backpack taking its item's components). */
	public static void loadInto(AttachmentContainer slots, DataComponentGetter components) {
		slots.load(components.getOrDefault(component, ItemContainerContents.EMPTY), switchedOff(type -> components.get(type) != null));
	}

	private static Set<BackpackAttachment> switchedOff(Predicate<DataComponentType<Unit>> present) {
		Set<BackpackAttachment> off = EnumSet.noneOf(BackpackAttachment.class);
		SWITCHED_OFF.forEach((kind, type) -> {
			if (present.test(type)) {
				off.add(kind);
			}
		});
		return off;
	}

	/** Writes the slots back into a backpack stack. */
	public static void store(AttachmentContainer slots, ItemStack backpack) {
		backpack.set(component, toComponent(slots));
		SWITCHED_OFF.forEach((kind, type) -> {
			if (slots.isOn(kind)) {
				backpack.remove(type);
			} else {
				backpack.set(type, Unit.INSTANCE);
			}
		});
	}

	/** Writes the slots into components (a placed backpack becoming an item). */
	public static void store(AttachmentContainer slots, DataComponentMap.Builder components) {
		components.set(component, toComponent(slots));
		SWITCHED_OFF.forEach((kind, type) -> {
			if (!slots.isOn(kind)) {
				components.set(type, Unit.INSTANCE);
			}
		});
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
