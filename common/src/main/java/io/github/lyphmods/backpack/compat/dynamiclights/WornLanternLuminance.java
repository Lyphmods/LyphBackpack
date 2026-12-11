package io.github.lyphmods.backpack.compat.dynamiclights;

import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Luminance type {@code lyph_backpack:worn_lantern}: the light of the lantern in the worn
 * backpack's slot, read from the synced appearance, so every player in view glows, not only the
 * local one. Same level as the lantern block (BackpackAttachments#lanternLight).
 */
public final class WornLanternLuminance implements EntityLuminance {
	public static final WornLanternLuminance INSTANCE = new WornLanternLuminance();
	private static Type type;

	private WornLanternLuminance() {
	}

	static void register() {
		type = Type.registerSimple(LyphBackpack.id("worn_lantern"), INSTANCE);
	}

	@Override
	public Type type() {
		return type;
	}

	@Override
	public int getLuminance(ItemLightSourceManager items, Entity entity) {
		if (!(entity instanceof Player player)) {
			return 0;
		}
		return BackpackAttachments.lanternLight(BackpackAttachments.get(WornBackpacks.appearance(player), BackpackAttachment.LANTERN));
	}
}
