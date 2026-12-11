package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * The lantern hanging on the side of a backpack (SPEC.md §14), drawn with the lantern's own block
 * model (hanging variant when it has one), so another mod's lantern keeps its look. Shared by the
 * worn backpack layer and the placed backpack renderer, in the backpack block model's coordinates.
 * Lit, it is drawn at full block light, glowing like a held lantern; switched off, it is drawn
 * darker than its surroundings, which works for every lantern without an extra texture
 * (DECISIONS.md, 2026-12-11).
 */
public final class LanternModels {
	private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
	private static final float SCALE = 0.5F;
	/** Lantern centred 2 px out from the backpack's right side, chain top at 12 px, mid-depth. */
	private static final float X = 15.0F / 16.0F - 0.25F;
	private static final float Y = 12.0F / 16.0F - 0.5F;
	private static final float Z = 9.0F / 16.0F - 0.25F;
	/** Where the chain is hooked, for swinging: top centre of the scaled lantern. */
	private static final float PIVOT_X = X + 0.5F * SCALE;
	private static final float PIVOT_Y = Y + SCALE;
	private static final float PIVOT_Z = Z + 0.5F * SCALE;
	/** An unlit lantern keeps a third of the light around it. */
	private static final int UNLIT_DIVISOR = 3;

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

	/** Draws a resolved, still lantern; the pose must be in the backpack block model's space. */
	public static void submit(BlockModelRenderState model, PoseStack poseStack, SubmitNodeCollector collector,
			int lightCoords, boolean lit, int outlineColor) {
		submit(model, poseStack, collector, lightCoords, lit, 0.0F, 0.0F, outlineColor);
	}

	/**
	 * Draws a resolved lantern swung around its hook: {@code backward} radians towards the back of
	 * the backpack's wearer (around the model's x axis), {@code left} radians towards their left
	 * (around its z axis).
	 */
	public static void submit(BlockModelRenderState model, PoseStack poseStack, SubmitNodeCollector collector,
			int lightCoords, boolean lit, float backward, float left, int outlineColor) {
		poseStack.pushPose();
		poseStack.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
		poseStack.rotateDegrees(Axis.XP, (float) Math.toDegrees(backward));
		poseStack.rotateDegrees(Axis.ZP, (float) Math.toDegrees(left));
		poseStack.translate(X - PIVOT_X, Y - PIVOT_Y, Z - PIVOT_Z);
		poseStack.scale(SCALE, SCALE, SCALE);
		if (!lit) {
			// The resolver gives a lantern its own block light, which would keep it bright.
			model.blockLightCoords = 0;
		}
		model.submit(poseStack, collector, lit ? glowing(lightCoords) : dimmed(lightCoords), OverlayTexture.NO_OVERLAY, outlineColor);
		poseStack.popPose();
	}

	private static int glowing(int lightCoords) {
		return LightCoordsUtil.pack(15, LightCoordsUtil.sky(lightCoords));
	}

	private static int dimmed(int lightCoords) {
		return LightCoordsUtil.pack(LightCoordsUtil.block(lightCoords) / UNLIT_DIVISOR, LightCoordsUtil.sky(lightCoords) / UNLIT_DIVISOR);
	}
}
