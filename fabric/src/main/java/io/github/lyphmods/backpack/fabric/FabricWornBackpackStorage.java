package io.github.lyphmods.backpack.fabric;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.worn.WornBackpackStorage;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Worn backpack in Fabric data attachments: the full stack (saved, never synced) and its look
 * without contents (saved, synced to every tracking client). Both copied on death, which only
 * matters with keepInventory: otherwise the backpack was already dropped and cleared.
 */
final class FabricWornBackpackStorage implements WornBackpackStorage {
	private static final AttachmentType<ItemStack> WORN = AttachmentRegistry.create(LyphBackpack.id("worn_backpack"),
			builder -> builder.persistent(ItemStack.OPTIONAL_CODEC).copyOnDeath());
	private static final AttachmentType<ItemStack> APPEARANCE = AttachmentRegistry.create(LyphBackpack.id("worn_backpack_appearance"),
			builder -> builder.persistent(ItemStack.OPTIONAL_CODEC).copyOnDeath()
					.syncWith(ItemStack.OPTIONAL_STREAM_CODEC, AttachmentSyncPredicate.all()));

	@Override
	public ItemStack get(Player player) {
		return player.getAttachedOrElse(WORN, ItemStack.EMPTY);
	}

	@Override
	public void set(Player player, ItemStack backpack) {
		if (backpack.isEmpty()) {
			player.removeAttached(WORN);
			player.removeAttached(APPEARANCE);
		} else {
			player.setAttached(WORN, backpack);
			player.setAttached(APPEARANCE, WornBackpacks.appearanceOf(backpack));
		}
	}

	@Override
	public ItemStack appearance(Player player) {
		return player.getAttachedOrElse(APPEARANCE, ItemStack.EMPTY);
	}
}
