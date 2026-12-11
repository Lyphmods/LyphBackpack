package io.github.lyphmods.backpack.mixin;

import io.github.lyphmods.backpack.client.zoom.SpyglassZoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the spyglass zoom to the world's field of view (SPEC.md §13). A mixin on both loaders:
 * Fabric has no field-of-view event, and NeoForge's {@code ViewportEvent.ComputeFov} also fires for
 * the hand's field of view, which must not zoom (COMPATIBILITY.md).
 */
@Mixin(Camera.class)
abstract class CameraMixin {
	@Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
	private void lyph_backpack$applySpyglassZoom(float partialTicks, CallbackInfoReturnable<Float> result) {
		result.setReturnValue(SpyglassZoom.modifyFov(result.getReturnValueF()));
	}
}
