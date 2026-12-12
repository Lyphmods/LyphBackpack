package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Shows a player zooming with their backpack's spyglass as if they scoped with a vanilla one
 * (SPEC.md §13): main arm raised, spyglass held to the eye, in third person and to the players
 * around. Done by filling the render state the way vanilla does for a spyglass in use, so the
 * vanilla arm pose and hand layer draw it. The spyglass leaves the backpack meanwhile
 * ({@link BackpackLayer}).
 */
public final class SpyglassAtEye {
	private SpyglassAtEye() {
	}

	/** Called once the player's render state is extracted (Fabric: AvatarRendererMixin; NeoForge: a render state modifier). */
	public static void apply(Player player, AvatarRenderState state) {
		if (!WornBackpackRendering.isZooming(player)) {
			return;
		}
		ItemStack spyglass = BackpackAttachments.get(WornBackpacks.appearance(player), BackpackAttachment.SPYGLASS);
		if (spyglass.isEmpty()) {
			return;
		}
		ItemModelResolver resolver = Minecraft.getInstance().getItemModelResolver();
		state.isUsingItem = true;
		state.useItemHand = InteractionHand.MAIN_HAND;
		if (state.mainArm == HumanoidArm.RIGHT) {
			state.rightArmPose = HumanoidModel.ArmPose.SPYGLASS;
			state.rightHandItemStack = spyglass;
			resolver.updateForLiving(state.rightHandItemState, spyglass, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, player);
		} else {
			state.leftArmPose = HumanoidModel.ArmPose.SPYGLASS;
			state.leftHandItemStack = spyglass;
			resolver.updateForLiving(state.leftHandItemState, spyglass, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, player);
		}
		resolver.updateForLiving(state.heldOnHead, spyglass, ItemDisplayContext.HEAD, player);
	}
}
