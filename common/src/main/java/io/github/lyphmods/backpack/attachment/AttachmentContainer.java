package io.github.lyphmods.backpack.attachment;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The specialized slots while a backpack screen is open, and which of them are switched off
 * (SPEC.md §14). Whoever holds the backpack (worn stack, placed block) is told of every change
 * through {@code onChange}, so nothing lives only in the screen. Putting an item into an empty
 * switchable slot switches it on.
 */
public class AttachmentContainer extends SimpleContainer {
	private final Consumer<AttachmentContainer> onChange;
	private boolean loading;
	private final EnumSet<BackpackAttachment> switchedOff = EnumSet.noneOf(BackpackAttachment.class);

	public AttachmentContainer(Consumer<AttachmentContainer> onChange) {
		super(BackpackAttachment.count());
		this.onChange = onChange;
	}

	/** Client side: the server sends the items. */
	public AttachmentContainer() {
		this(container -> {
		});
	}

	/** Replaces the items and what is switched off from stored data, without reporting it as a change. */
	public void load(ItemContainerContents contents, Set<BackpackAttachment> off) {
		switchedOff.clear();
		switchedOff.addAll(off);
		NonNullList<ItemStack> items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		contents.copyInto(items);
		loading = true;
		try {
			for (int slot = 0; slot < items.size(); slot++) {
				setItem(slot, items.get(slot));
			}
		} finally {
			loading = false;
		}
	}

	/** Whether this slot is switched on (always true for a kind that cannot be switched off). */
	public boolean isOn(BackpackAttachment kind) {
		return !switchedOff.contains(kind);
	}

	public void setOn(BackpackAttachment kind, boolean on) {
		if (kind.switchable() && isOn(kind) != on) {
			if (on) {
				switchedOff.remove(kind);
			} else {
				switchedOff.add(kind);
			}
			setChanged();
		}
	}

	/** The switchable kinds currently off. A copy. */
	public Set<BackpackAttachment> switchedOff() {
		return EnumSet.copyOf(switchedOff);
	}

	/** The light the lantern gives off now: 0 without a lantern or when it is switched off. */
	public int lanternLight() {
		return isOn(BackpackAttachment.LANTERN) ? BackpackAttachments.lanternLight(getItem(BackpackAttachment.LANTERN.index())) : 0;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (!loading && getItem(slot).isEmpty() && !stack.isEmpty()) {
			switchedOff.remove(BackpackAttachment.values()[slot]);
		}
		super.setItem(slot, stack);
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (!loading) {
			onChange.accept(this);
		}
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return BackpackAttachment.values()[slot].accepts(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}
}
