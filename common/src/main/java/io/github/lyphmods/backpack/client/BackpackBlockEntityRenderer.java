package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.block.BackpackBlock;
import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the lantern hanging on a placed backpack, its strapped spyglass and its compass (SPEC.md §13 to §15).
 * The backpack itself is a plain block model; only what depends on the stored items needs a
 * renderer.
 */
public class BackpackBlockEntityRenderer implements BlockEntityRenderer<BackpackBlockEntity, BackpackBlockEntityRenderer.State> {
	private final BlockModelResolver blockModelResolver;

	public BackpackBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BackpackBlockEntity backpack, State state, float partialTick, Vec3 cameraPosition,
			ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(backpack, state, partialTick, cameraPosition, crumbling);
		BlockState lantern = LanternModels.stateFor(backpack.attachments().getItem(BackpackAttachment.LANTERN.index()));
		state.hasLantern = lantern != null;
		state.lanternLit = backpack.attachments().isOn(BackpackAttachment.LANTERN);
		if (lantern != null) {
			LanternModels.resolve(blockModelResolver, state.lantern, lantern);
		}
		SpyglassModels.resolve(state.spyglass, backpack.attachments().getItem(BackpackAttachment.SPYGLASS.index()), backpack.getLevel());
		BlockState block = backpack.getBlockState();
		state.facing = block.hasProperty(BackpackBlock.FACING) ? block.getValue(BackpackBlock.FACING) : Direction.NORTH;
		ItemStack compass = backpack.attachments().getItem(BackpackAttachment.COMPASS.index());
		if (backpack.getLevel() != null && !compass.isEmpty()) {
			CompassModels.resolve(state.compass, compass, backpack.getLevel(), Vec3.atCenterOf(backpack.getBlockPos()), state.facing.toYRot(), null);
		} else {
			state.compass.clear();
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.hasLantern && state.spyglass.isEmpty() && state.compass.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		// Same turn as the blockstate's "y" rotation: clockwise seen from above, north = 0.
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot() + 180.0F);
		poseStack.translate(-0.5F, 0.0F, -0.5F);
		if (state.hasLantern) {
			LanternModels.submit(state.lantern, poseStack, collector, state.lightCoords, state.lanternLit, 0);
		}
		if (!state.spyglass.isEmpty()) {
			SpyglassModels.submit(state.spyglass, poseStack, collector, state.lightCoords, 0);
		}
		if (!state.compass.isEmpty()) {
			CompassModels.submit(state.compass, poseStack, collector, state.lightCoords, 0);
		}
		poseStack.popPose();
	}

	/** What the renderer needs from a placed backpack: its lantern, spyglass and compass, if any, and which way it faces. */
	public static class State extends BlockEntityRenderState {
		final BlockModelRenderState lantern = new BlockModelRenderState();
		final ItemStackRenderState spyglass = new ItemStackRenderState();
		final ItemStackRenderState compass = new ItemStackRenderState();
		boolean hasLantern;
		boolean lanternLit = true;
		Direction facing = Direction.NORTH;
	}
}
