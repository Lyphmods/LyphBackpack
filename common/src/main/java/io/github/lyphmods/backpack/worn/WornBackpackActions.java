package io.github.lyphmods.backpack.worn;

import io.github.lyphmods.backpack.attachment.AttachmentContainer;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackMenus;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import io.github.lyphmods.backpack.item.BackpackItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;

/**
 * What a player does with the backpack on their back (SPEC.md §3, §6), applied on the server:
 * the client only reports "right-click with a backpack" or "backpack key pressed".
 */
public final class WornBackpackActions {
	private WornBackpackActions() {
	}

	/** Right-click with a backpack in hand: wear it, swapping with the one already worn if any. */
	public static void equipFromHand(ServerPlayer player, InteractionHand hand) {
		ItemStack inHand = player.getItemInHand(hand);
		if (!(inHand.getItem() instanceof BackpackItem)) {
			return;
		}
		ItemStack previous = WornBackpacks.get(player);
		WornBackpacks.set(player, inHand.copy());
		player.setItemInHand(hand, previous);
		playEquipSound(player);
	}

	/** The backpack key: opens the worn backpack, or takes it off when sneaking. */
	public static void onKey(ServerPlayer player) {
		if (!player.isAlive() || player.isSleeping() || player.isSpectator() || !WornBackpacks.isWearing(player)) {
			return;
		}
		if (player.isShiftKeyDown()) {
			takeOff(player);
		} else {
			open(player);
		}
	}

	private static void open(ServerPlayer player) {
		ItemStack backpack = WornBackpacks.get(player);
		Component title = backpack.has(DataComponents.CUSTOM_NAME)
				? backpack.getHoverName()
				: Component.translatable("container.lyph_backpack.backpack");
		player.openMenu(new SimpleMenuProvider((containerId, inventory, opener) ->
				new BackpackMenu(BackpackMenus.backpack(), containerId, inventory,
						new WornBackpackContainer(player, backpack), wornAttachments(player, backpack),
						BackpackUpgrades.has(backpack, BackpackUpgrade.CRAFTING_GRID)), title));
	}

	/**
	 * The worn backpack's specialized slots: each change is written into the worn stack and
	 * re-synced as its appearance, since other players see the lantern and the zoom needs the spyglass.
	 */
	private static AttachmentContainer wornAttachments(ServerPlayer player, ItemStack backpack) {
		AttachmentContainer attachments = new AttachmentContainer(changed -> {
			if (WornBackpacks.get(player) == backpack) {
				BackpackAttachments.store(changed, backpack);
				WornBackpacks.set(player, backpack);
			}
		});
		BackpackAttachments.loadInto(attachments, backpack);
		return attachments;
	}

	/** Into the empty main hand, else the inventory, else on the ground at the player's feet. */
	private static void takeOff(ServerPlayer player) {
		ItemStack backpack = WornBackpacks.get(player);
		WornBackpacks.set(player, ItemStack.EMPTY);
		if (player.getMainHandItem().isEmpty()) {
			player.setItemInHand(InteractionHand.MAIN_HAND, backpack);
		} else if (!player.addItem(backpack)) {
			player.spawnAtLocation(player.level(), backpack);
		}
		playEquipSound(player);
	}

	/**
	 * On death without keepInventory, the worn backpack falls like the rest of the inventory, with
	 * its contents (SPEC.md §6). Returns the item entity to add to the death drops, or null; the
	 * caller adds it to the world or to its loader's drop list (so grave mods see it).
	 */
	public static @Nullable ItemEntity takeDeathDrop(ServerPlayer player) {
		ServerLevel level = player.level();
		ItemStack backpack = WornBackpacks.get(player);
		if (backpack.isEmpty() || level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return null;
		}
		WornBackpacks.set(player, ItemStack.EMPTY);
		ItemEntity drop = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3, player.getZ(), backpack);
		float speed = player.getRandom().nextFloat() * 0.5F;
		float angle = player.getRandom().nextFloat() * Mth.TWO_PI;
		drop.setDeltaMovement(-Mth.sin(angle) * speed, 0.2F, Mth.cos(angle) * speed);
		drop.setDefaultPickUpDelay();
		return drop;
	}

	private static void playEquipSound(ServerPlayer player) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
