package io.github.lyphmods.backpack.neoforge;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.worn.WornBackpackStorage;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Worn backpack in NeoForge data attachments: the full stack (saved, never synced) and its look
 * without contents (saved, synced to every tracking client). Both copied on death, which only
 * matters with keepInventory: otherwise the backpack was already dropped and cleared. Whether the
 * player zooms is synced too, but neither saved nor copied.
 */
final class NeoForgeWornBackpackStorage implements WornBackpackStorage {
	private static final AttachmentType<ItemStack> WORN = AttachmentType.builder(() -> ItemStack.EMPTY)
			.serialize(ItemStack.OPTIONAL_CODEC.fieldOf("stack"))
			.copyOnDeath()
			.build();
	private static final AttachmentType<ItemStack> APPEARANCE = AttachmentType.builder(() -> ItemStack.EMPTY)
			.serialize(ItemStack.OPTIONAL_CODEC.fieldOf("stack"))
			.copyOnDeath()
			.sync(ItemStack.OPTIONAL_STREAM_CODEC)
			.build();
	private static final AttachmentType<Boolean> ZOOMING = AttachmentType.builder(() -> false)
			.sync(ByteBufCodecs.BOOL)
			.build();

	static void register(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, helper -> {
			helper.register(ResourceKey.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LyphBackpack.id("worn_backpack")), WORN);
			helper.register(ResourceKey.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LyphBackpack.id("worn_backpack_appearance")), APPEARANCE);
			helper.register(ResourceKey.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, LyphBackpack.id("zooming")), ZOOMING);
		});
	}

	@Override
	public ItemStack get(Player player) {
		return player.getData(WORN);
	}

	@Override
	public void set(Player player, ItemStack backpack) {
		if (backpack.isEmpty()) {
			player.removeData(WORN);
			player.removeData(APPEARANCE);
		} else {
			player.setData(WORN, backpack);
			player.setData(APPEARANCE, WornBackpacks.appearanceOf(backpack));
		}
	}

	@Override
	public ItemStack appearance(Player player) {
		return player.getData(APPEARANCE);
	}

	@Override
	public boolean isZooming(Player player) {
		return player.getData(ZOOMING);
	}

	@Override
	public void setZooming(Player player, boolean zooming) {
		player.setData(ZOOMING, zooming);
	}
}
