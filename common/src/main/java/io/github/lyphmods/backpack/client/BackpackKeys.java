package io.github.lyphmods.backpack.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.lyphmods.backpack.network.BackpackKeyPayload;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The backpack key (default B): open the worn backpack, or take it off while sneaking. Only acts
 * with no screen open. Each loader registers the key and calls {@link #tick} every client tick.
 */
public final class BackpackKeys {
	private static KeyMapping backpack;

	private BackpackKeys() {
	}

	/** Creates the key in the category the loader registered. */
	public static KeyMapping create(KeyMapping.Category category) {
		backpack = new KeyMapping("key.lyph_backpack.backpack", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, category);
		return backpack;
	}

	public static void tick(Minecraft minecraft, Consumer<CustomPacketPayload> sendToServer) {
		while (backpack.consumeClick()) {
			if (minecraft.gui.screen() == null && minecraft.player != null) {
				sendToServer.accept(BackpackKeyPayload.INSTANCE);
			}
		}
	}
}
