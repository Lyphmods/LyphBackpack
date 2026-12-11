package io.github.lyphmods.backpack.attachment;

import java.util.function.Consumer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The specialized slots while a backpack screen is open, and whether the lantern is switched on
 * (SPEC.md §14). Whoever holds the backpack (worn stack, placed block) is told of every change
 * through {@code onChange}, so nothing lives only in the screen. Putting a lantern in lights it.
 */
public class AttachmentContainer extends SimpleContainer {
	private final Consumer<AttachmentContainer> onChange;
	private boolean loading;
	private boolean lanternLit = true;

	public AttachmentContainer(Consumer<AttachmentContainer> onChange) {
		super(BackpackAttachment.count());
		this.onChange = onChange;
	}

	/** Client side: the server sends the items. */
	public AttachmentContainer() {
		this(container -> {
		});
	}

	/** Replaces the items and the lantern's state from stored components, without reporting it as a change. */
	public void load(ItemContainerContents contents, boolean lanternLit) {
		this.lanternLit = lanternLit;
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

	public boolean isLanternLit() {
		return lanternLit;
	}

	public void setLanternLit(boolean lit) {
		if (lanternLit != lit) {
			lanternLit = lit;
			setChanged();
		}
	}

	/** The light the lantern gives off now: 0 without a lantern or when it is switched off. */
	public int lanternLight() {
		return lanternLit ? BackpackAttachments.lanternLight(getItem(BackpackAttachment.LANTERN.index())) : 0;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (!loading && slot == BackpackAttachment.LANTERN.index() && getItem(slot).isEmpty() && !stack.isEmpty()) {
			lanternLit = true;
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
