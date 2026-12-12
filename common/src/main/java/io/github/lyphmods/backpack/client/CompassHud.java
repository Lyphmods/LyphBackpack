package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.BackpackConfig;
import io.github.lyphmods.backpack.HudCorner;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The small compass in a corner of the screen, given by a switched-on compass in the worn
 * backpack (SPEC.md §15). It is the compass item drawn as in the hotbar, with its wearer as
 * holder, so its needle, its target and other mods' compasses behave exactly as in hand without
 * code of ours. Registered as a HUD element by each loader.
 */
public final class CompassHud {
	private static final int SIZE = 16;
	private static final int MARGIN = 4;

	private CompassHud() {
	}

	public static void extract(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || player.isSpectator() || minecraft.gui.hud.isHidden()
				|| minecraft.gui.hud.getDebugOverlay().showDebugScreen()) {
			return;
		}
		ItemStack backpack = WornBackpacks.appearance(player);
		ItemStack compass = BackpackAttachments.get(backpack, BackpackAttachment.COMPASS);
		if (compass.isEmpty() || !BackpackAttachments.isOn(backpack, BackpackAttachment.COMPASS)) {
			return;
		}
		HudCorner corner = BackpackConfig.COMPASS_CORNER.get();
		graphics.item(player, compass, corner.x(graphics.guiWidth(), SIZE, MARGIN), corner.y(graphics.guiHeight(), SIZE, MARGIN), 0);
	}
}
