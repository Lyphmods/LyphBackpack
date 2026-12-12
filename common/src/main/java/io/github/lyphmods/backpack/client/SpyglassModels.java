package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * The spyglass strapped upright against a backpack's left side, the lantern hanging on the right
 * (SPEC.md §13). Drawn with the stored item's own model in its in-hand look (display context
 * {@code NONE}, the 3D tube for the vanilla spyglass), so another mod's spyglass keeps its look.
 * Shared by the worn backpack layer and the placed backpack renderer, in the backpack block
 * model's coordinates.
 */
public final class SpyglassModels {
	/** Item models are centred on their middle: 1 px out from the body's left side (x = 3 px), mid-depth, mid-height. */
	private static final float X = 1.9F / 16.0F;
	private static final float Y = 6.5F / 16.0F;
	private static final float Z = 9.0F / 16.0F;

	private SpyglassModels() {
	}

	public static void resolve(ItemStackRenderState model, ItemStack spyglass, @Nullable Level level) {
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(model, spyglass, ItemDisplayContext.NONE, level, null, 0);
	}

	/** Draws a resolved spyglass; the pose must be in the backpack block model's space. */
	public static void submit(ItemStackRenderState model, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int outlineColor) {
		poseStack.pushPose();
		poseStack.translate(X, Y, Z);
		model.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
		poseStack.popPose();
	}
}
