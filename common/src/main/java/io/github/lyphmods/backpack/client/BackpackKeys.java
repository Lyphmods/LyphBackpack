package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.lyphmods.backpack.network.BackpackKeyPayload;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * LyphBackpack's keys, all rebindable in Options › Controls, category "LyphBackpack" (handbook,
 * ENGINEERING.md): B opens the worn backpack (takes it off while sneaking), C held zooms with the
 * spyglass in its slot. Each loader registers {@link #all()} and calls {@link #tick} every client tick.
 */
public final class BackpackKeys {
	private static KeyMapping backpack;
	private static KeyMapping zoom;

	private BackpackKeys() {
	}

	/** Creates the keys in the category the loader registered. */
	public static List<KeyMapping> create(KeyMapping.Category category) {
		backpack = new KeyMapping("key.lyph_backpack.backpack", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, category);
		zoom = new KeyMapping("key.lyph_backpack.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category);
		return List.of(backpack, zoom);
	}

	/** Held to zoom (read every frame by the zoom). */
	public static KeyMapping zoom() {
		return zoom;
	}

	public static void tick(Minecraft minecraft, Consumer<CustomPacketPayload> sendToServer) {
		while (backpack.consumeClick()) {
			if (minecraft.gui.screen() == null && minecraft.player != null) {
				sendToServer.accept(BackpackKeyPayload.INSTANCE);
			}
		}
	}
}
