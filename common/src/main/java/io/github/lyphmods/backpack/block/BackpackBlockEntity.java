package io.github.lyphmods.backpack.block;

import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The contents of a backpack set on the ground. Moving between item and block goes through the
 * vanilla {@code minecraft:container} component, which {@link BaseContainerBlockEntity} reads when
 * placed and writes when collected. Hoppers obey the same storage rule as the screen.
 */
public class BackpackBlockEntity extends BaseContainerBlockEntity {
	private NonNullList<ItemStack> items = NonNullList.withSize(BackpackStorage.SIZE, ItemStack.EMPTY);

	public BackpackBlockEntity(BlockPos pos, BlockState state) {
		super(BackpackBlocks.blockEntityType(), pos, state);
	}

	/** This backpack as one item, contents and name included. */
	public ItemStack toItemStack() {
		ItemStack stack = BackpackBlock.emptyItem();
		stack.applyComponents(collectComponents());
		return stack;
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
		return BackpackStorage.SIZE;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return BackpackStorage.canStore(stack);
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new BackpackMenu(BackpackMenus.backpack(), containerId, inventory, this);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items, false);
	}

	/** The contents leave with the item (loot table, pick-up), never spilled on removal. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
	}
}
