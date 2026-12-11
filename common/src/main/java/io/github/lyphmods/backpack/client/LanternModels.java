package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * The lantern hanging on the side of a backpack (SPEC.md §14), drawn with the lantern's own block
 * model (hanging variant when it has one), so another mod's lantern keeps its look. Shared by the
 * worn backpack layer and the placed backpack renderer, in the backpack block model's coordinates.
 */
public final class LanternModels {
	private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
	private static final float SCALE = 0.5F;
	/** Lantern centred 2 px out from the backpack's right side, chain top at 12 px, mid-depth. */
	private static final float X = 15.0F / 16.0F - 0.25F;
	private static final float Y = 12.0F / 16.0F - 0.5F;
	private static final float Z = 9.0F / 16.0F - 0.25F;

	private LanternModels() {
	}

	/** The lantern's block state to draw for this backpack, or null if it has none (or it is not a block). */
	public static @Nullable BlockState lanternOf(ItemStack backpack) {
		return stateFor(BackpackAttachments.get(backpack, BackpackAttachment.LANTERN));
	}

	/** The block state to draw for a lantern item, or null if it is empty or not a block. */
	public static @Nullable BlockState stateFor(ItemStack lantern) {
		if (!(lantern.getItem() instanceof BlockItem blockItem)) {
			return null;
		}
		BlockState state = blockItem.getBlock().defaultBlockState();
		return state.hasProperty(BlockStateProperties.HANGING) ? state.setValue(BlockStateProperties.HANGING, true) : state;
	}

	public static void resolve(BlockModelResolver resolver, BlockModelRenderState model, BlockState lantern) {
		resolver.update(model, lantern, DISPLAY_CONTEXT);
	}

	/** Draws a resolved lantern; the pose must be in the backpack block model's space. */
	public static void submit(BlockModelRenderState model, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int outlineColor) {
		poseStack.pushPose();
		poseStack.translate(X, Y, Z);
		poseStack.scale(SCALE, SCALE, SCALE);
		model.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
		poseStack.popPose();
	}
}
