package io.github.lyphmods.backpack.attachment;

import java.util.function.Consumer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The specialized slots while a backpack screen is open. Whoever holds the backpack (worn stack,
 * placed block) is told of every change through {@code onChange}, so nothing lives only in the screen.
 */
public class AttachmentContainer extends SimpleContainer {
	private final Consumer<AttachmentContainer> onChange;
	private boolean loading;

	public AttachmentContainer(Consumer<AttachmentContainer> onChange) {
		super(BackpackAttachment.count());
		this.onChange = onChange;
	}

	/** Client side: the server sends the items. */
	public AttachmentContainer() {
		this(container -> {
		});
	}

	/** Replaces the items from a stored component, without reporting it as a change. */
	public void load(ItemContainerContents contents) {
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
