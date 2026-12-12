package io.github.lyphmods.backpack.fabric.mixin;

import io.github.lyphmods.backpack.client.SpyglassAtEye;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises the arm and puts the spyglass at the eye of a player zooming with their backpack
 * (SPEC.md §13, SpyglassAtEye). The arm pose is read from the render state before any layer runs,
 * and Fabric has no event once a player's render state is extracted (NeoForge: a render state
 * modifier, COMPATIBILITY.md).
 */
@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL"))
	private void lyph_backpack$holdBackpackSpyglassToEye(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo info) {
		if (entity instanceof Player player) {
			SpyglassAtEye.apply(player, state);
		}
	}
}
