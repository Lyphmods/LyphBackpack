package io.github.lyphmods.backpack.attachment;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** One specialized slot of the backpack screen: a single item of its kind, with a ghost icon when empty. */
public class AttachmentSlot extends Slot {
	private final BackpackAttachment kind;

	public AttachmentSlot(Container container, BackpackAttachment kind, int x, int y) {
		super(container, kind.index(), x, y);
		this.kind = kind;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return kind.accepts(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public Identifier getNoItemIcon() {
		return kind.emptyIcon();
	}
}
