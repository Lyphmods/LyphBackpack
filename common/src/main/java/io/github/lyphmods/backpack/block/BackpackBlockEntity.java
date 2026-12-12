package io.github.lyphmods.backpack.block;

import io.github.lyphmods.backpack.attachment.AttachmentContainer;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The contents of a backpack set on the ground. Moving between item and block goes through the
 * vanilla {@code minecraft:container} component, which {@link BaseContainerBlockEntity} reads when
 * placed and writes when collected. Hoppers obey the same storage rule as the screen and never
 * see the specialized slots, kept apart in {@link #attachments()} (SPEC.md §12); a lantern there
 * lights the block through its {@code lantern_light} state. Its size follows the extra rows upgrade,
 * read from the item when placed and written back when collected (SPEC.md §17).
 */
public class BackpackBlockEntity extends BaseContainerBlockEntity {
	private static final String ATTACHMENTS_KEY = "attachments";
	private static final String EXTRA_ROWS_KEY = "extra_rows";

	private int extraRows;
	private NonNullList<ItemStack> items = NonNullList.withSize(BackpackStorage.BASE_SIZE, ItemStack.EMPTY);
	private final AttachmentContainer attachments = new AttachmentContainer(container -> attachmentsChanged());

	public BackpackBlockEntity(BlockPos pos, BlockState state) {
		super(BackpackBlocks.blockEntityType(), pos, state);
	}

	/** This backpack as one item, contents and name included. */
	public ItemStack toItemStack() {
		ItemStack stack = BackpackBlock.emptyItem();
		stack.applyComponents(collectComponents());
		return stack;
	}

	/** The specialized slots, apart from the grid. */
	public AttachmentContainer attachments() {
		return attachments;
	}

	private void attachmentsChanged() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			int light = attachments.lanternLight();
			BlockState state = getBlockState();
			if (state.hasProperty(BackpackBlock.LANTERN_LIGHT) && state.getValue(BackpackBlock.LANTERN_LIGHT) != light) {
				level.setBlock(worldPosition, state.setValue(BackpackBlock.LANTERN_LIGHT, light), Block.UPDATE_ALL);
			}
			level.sendBlockUpdated(worldPosition, state, getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.lyph_backpack.backpack");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return (BackpackStorage.BASE_ROWS + extraRows) * 9;
	}

	/** Takes the size of the extra rows level; the grid is emptied, its contents come right after. */
	private void setExtraRows(int extraRows) {
		this.extraRows = Math.clamp(extraRows, 0, BackpackUpgrade.EXTRA_ROWS.maxLevel());
		items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return BackpackStorage.canStore(stack);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return BackpackMenu.open(containerId, inventory, this, attachments, components());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		setExtraRows(input.getIntOr(EXTRA_ROWS_KEY, 0));
		ContainerHelper.loadAllItems(input, items);
		Set<BackpackAttachment> off = EnumSet.noneOf(BackpackAttachment.class);
		for (BackpackAttachment kind : BackpackAttachment.values()) {
			if (kind.switchable() && input.getBooleanOr(kind.switchedOffName(), false)) {
				off.add(kind);
			}
		}
		attachments.load(input.read(ATTACHMENTS_KEY, ItemContainerContents.CODEC).orElse(ItemContainerContents.EMPTY), off);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items, false);
		if (extraRows > 0) {
			output.putInt(EXTRA_ROWS_KEY, extraRows);
		}
		output.store(ATTACHMENTS_KEY, ItemContainerContents.CODEC, BackpackAttachments.toComponent(attachments));
		for (BackpackAttachment kind : attachments.switchedOff()) {
			output.putBoolean(kind.switchedOffName(), true);
		}
	}

	/** Specialized slots, what is switched off and the extra rows come from and go back to the item's components. */
	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		setExtraRows(BackpackUpgrades.level(components, BackpackUpgrade.EXTRA_ROWS));
		super.applyImplicitComponents(components);
		BackpackAttachments.loadInto(attachments, components);
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		BackpackAttachments.store(attachments, components);
		BackpackUpgrades.store(BackpackUpgrade.EXTRA_ROWS, extraRows, components);
	}

	/** Clients draw the hanging lantern, so they get the block entity's data. */
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveCustomOnly(registries);
	}

	/** The contents leave with the item (loot table, pick-up), never spilled on removal. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
	}
}
