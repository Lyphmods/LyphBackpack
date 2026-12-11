package io.github.lyphmods.backpack.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.lyphmods.backpack.client.zoom.SpyglassZoom;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric only (NeoForge has CalculatePlayerTurnEvent and InputEvent.MouseScrollingEvent): slower
 * mouse and wheel-controlled zoom while zooming with the backpack's spyglass (SPEC.md §13).
 * Fabric API has no event for either (COMPATIBILITY.md).
 */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	/** The wheel adjusts the zoom instead of changing the selected hotbar slot. */
	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void lyph_backpack$scrollZoom(long handle, double xOffset, double yOffset, CallbackInfo callback) {
		if (SpyglassZoom.onScroll(yOffset)) {
			callback.cancel();
		}
	}

	/** Scales the final turn, whatever path (smooth camera or not) computed it. */
	@WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void lyph_backpack$slowTurnWhileZooming(LocalPlayer player, double xRot, double yRot, Operation<Void> original) {
		double scale = SpyglassZoom.sensitivityScale();
		original.call(player, xRot * scale, yRot * scale);
	}
}
