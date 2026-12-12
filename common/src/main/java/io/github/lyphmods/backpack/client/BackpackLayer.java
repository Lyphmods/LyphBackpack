package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.core.LanternSwing;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the worn backpack on the player's back (SPEC.md §3), using the placed backpack's block
 * model so both always look alike. Follows the body (crouching, swimming), sits a little further
 * out over a chestplate, and is not drawn on invisible players. A lantern in its specialized slot
 * hangs on the side and swings as its wearer moves (SPEC.md §14); a spyglass is strapped on the other
 * side, except while its wearer zooms with it (SPEC.md §13, SpyglassAtEye), and a compass sits on the
 * front pocket (SPEC.md §15).
 */
public class BackpackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();
	/** Model units are blocks once inside the body part; the body's back is 2 px behind its centre. */
	private static final float PIXEL = 1.0F / 16.0F;
	/** Block model: strap side at z = 12 px, height 13 px, centred on x (models/block/backpack.json). */
	private static final float STRAP_SIDE_Z = 12 * PIXEL;
	private static final float BACK_Z = 2 * PIXEL;
	private static final float TOP_GAP = 0.5F * PIXEL;
	private static final float HEIGHT = 13 * PIXEL;
	private static final float CHESTPLATE_OFFSET = PIXEL;
	/** The lantern also sways with each step, like the arms (same frequency as vanilla's arm swing). */
	private static final float WALK_SWAY = 0.3F;
	private static final float WALK_FREQUENCY = 0.6662F;

	private final BlockModelResolver blockModelResolver;

	public BackpackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, BlockModelResolver blockModelResolver) {
		super(parent);
		this.blockModelResolver = blockModelResolver;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
		Player wearer = WornBackpackRendering.wearer(state);
		ItemStack appearance = wearer == null ? ItemStack.EMPTY : WornBackpacks.appearance(wearer);
		if (state.isInvisible || appearance.isEmpty()) {
			return;
		}
		BlockModelRenderState model = new BlockModelRenderState();
		blockModelResolver.update(model, BackpackBlocks.block().defaultBlockState(), DISPLAY_CONTEXT);

		poseStack.pushPose();
		getParentModel().body.translateAndRotate(poseStack);
		float outward = state.chestEquipment.isEmpty() ? 0.0F : CHESTPLATE_OFFSET;
		// Entity model space points y down and the player faces -z: flip y (upright) and z (pocket outward).
		poseStack.translate(-0.5F, TOP_GAP + HEIGHT, BACK_Z + STRAP_SIDE_Z + outward);
		poseStack.scale(1.0F, -1.0F, -1.0F);
		model.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		BlockState lantern = LanternModels.lanternOf(appearance);
		if (lantern != null) {
			BlockModelRenderState lanternModel = new BlockModelRenderState();
			LanternModels.resolve(blockModelResolver, lanternModel, lantern);
			LanternSwing swing = LanternSwings.of(wearer, state.x, state.z, state.bodyRot);
			float walk = state.walkAnimationSpeed * WALK_SWAY;
			float step = state.walkAnimationPos * WALK_FREQUENCY;
			LanternModels.submit(lanternModel, poseStack, collector, lightCoords, BackpackAttachments.isOn(appearance, BackpackAttachment.LANTERN),
					(float) swing.backward() + walk * Mth.cos(step), (float) swing.left() + walk * 0.5F * Mth.sin(step),
					state.outlineColor);
		}
		ItemStack spyglass = BackpackAttachments.get(appearance, BackpackAttachment.SPYGLASS);
		if (!spyglass.isEmpty() && !WornBackpackRendering.isZooming(wearer)) {
			ItemStackRenderState spyglassModel = new ItemStackRenderState();
			SpyglassModels.resolve(spyglassModel, spyglass, wearer.level());
			SpyglassModels.submit(spyglassModel, poseStack, collector, lightCoords, state.outlineColor);
		}
		ItemStack compass = BackpackAttachments.get(appearance, BackpackAttachment.COMPASS);
		if (!compass.isEmpty()) {
			ItemStackRenderState compassModel = new ItemStackRenderState();
			// The pocket faces away from where its wearer's body faces.
			CompassModels.resolve(compassModel, compass, wearer.level(), new Vec3(state.x, state.y, state.z), state.bodyRot + 180.0F, wearer);
			CompassModels.submit(compassModel, poseStack, collector, lightCoords, state.outlineColor);
		}
		poseStack.popPose();
	}
}
