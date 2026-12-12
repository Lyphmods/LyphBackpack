package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The compass drawn flat on a backpack's front pocket (SPEC.md §15), with the stored item's own
 * model, so its needle points like an item frame's compass and another mod's compass keeps its
 * look. Shared by the worn backpack layer and the placed backpack renderer, in the backpack block
 * model's coordinates (pocket on the north side, z = 4 px).
 */
public final class CompassModels {
	private static final float SCALE = 0.4F;
	/** Centre of the pocket's face (x 4 to 12 px, y 1 to 8 px), just in front of it. */
	private static final float X = 8.0F / 16.0F;
	private static final float Y = 4.5F / 16.0F;
	private static final float Z = 4.0F / 16.0F - 0.5F / 16.0F * SCALE - 0.001F;

	private CompassModels() {
	}

	/**
	 * Resolves the compass as seen from where it hangs: {@code facingYRot} is the direction its face
	 * looks towards, in the game's yaw convention (0 = south), like an item frame.
	 */
	public static void resolve(ItemStackRenderState model, ItemStack compass, Level level, Vec3 position, float facingYRot,
			@Nullable LivingEntity wearer) {
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(model, compass, ItemDisplayContext.NONE, level,
				new Holder(level, position, facingYRot, wearer), 0);
	}

	/** Draws a resolved compass; the pose must be in the backpack block model's space. */
	public static void submit(ItemStackRenderState model, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int outlineColor) {
		poseStack.pushPose();
		poseStack.translate(X, Y, Z);
		// Item models face south (+z); the pocket faces north (-z).
		poseStack.rotateDegrees(Axis.YP, 180.0F);
		poseStack.scale(SCALE, SCALE, SCALE);
		model.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
		poseStack.popPose();
	}

	/**
	 * Who holds the compass, for its needle. The wearer is only given to targets that need it (the
	 * recovery compass's last death point) when it is not the local player: for the local player,
	 * the game would apply the wobble it keeps for the compass in hand, shared with this one.
	 */
	private record Holder(Level level, Vec3 position, float facingYRot, @Nullable LivingEntity wearer) implements ItemOwner {
		@Override
		public float getVisualRotationYInDegrees() {
			return facingYRot;
		}

		@Override
		public @Nullable LivingEntity asLivingEntity() {
			return wearer == null || wearer == Minecraft.getInstance().player ? null : wearer;
		}
	}
}
