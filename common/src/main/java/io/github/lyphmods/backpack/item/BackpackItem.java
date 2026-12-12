package io.github.lyphmods.backpack.item;

import io.github.lyphmods.backpack.worn.WornBackpackActions;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * The backpack as an item. Its contents live in the vanilla {@code minecraft:container} component,
 * like a shulker box, so they follow the item everywhere (DECISIONS.md, "Contents in the item");
 * {@link BlockItem} also empties them on the ground when the item is destroyed (SPEC.md §7).
 */
public class BackpackItem extends BlockItem {
	public BackpackItem(Block block, Properties properties) {
		super(block, properties);
	}

	/**
	 * No backpack inside another container item: the vanilla rule shulker boxes use, so bundles,
	 * shulker boxes and backpacks all refuse it (SPEC.md §2).
	 */
	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	/** Its upgrades, one grey line each, like enchantments (SPEC.md §10). */
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		BackpackUpgrades.appendTooltip(stack, lines);
	}

	/** Destroyed on the ground: the specialized slots spill too, not only the grid (SPEC.md §12). */
	@Override
	public void onDestroyed(ItemEntity entity) {
		super.onDestroyed(entity);
		ItemContainerContents attachments = entity.getItem().set(BackpackAttachments.component(), ItemContainerContents.EMPTY);
		if (attachments != null) {
			ItemUtils.onContainerDestroyed(entity, attachments.nonEmptyItemCopyStream());
		}
	}

	/** Placed only while sneaking (SPEC.md §4); a plain right-click is for wearing it. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() != null && !context.getPlayer().isSecondaryUseActive()) {
			return InteractionResult.PASS;
		}
		return super.useOn(context);
	}

	/** Right-click in the air (or on a block, not sneaking): wear it (SPEC.md §3). */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			WornBackpackActions.equipFromHand(serverPlayer, hand);
		}
		return InteractionResult.SUCCESS;
	}
}
