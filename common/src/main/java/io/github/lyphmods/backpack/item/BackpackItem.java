package io.github.lyphmods.backpack.item;

import io.github.lyphmods.backpack.worn.WornBackpackActions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * The backpack as an item. Its contents live in the vanilla {@code minecraft:container} component,
 * like a shulker box, so they follow the item everywhere (DECISIONS.md, "Contenu dans l'objet");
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
