package io.github.lyphmods.backpack.gametest;

import static io.github.lyphmods.backpack.gametest.PlacedBackpackGameTest.backpackWith;
import static io.github.lyphmods.backpack.gametest.PlacedBackpackGameTest.firstStored;
import static io.github.lyphmods.backpack.gametest.PlacedBackpackGameTest.survivalPlayer;

import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.worn.WornBackpackActions;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The backpack on the back (SPEC.md §3, §6, §8). */
public class WornBackpackGameTest {
	@GameTest
	public void rightClickWearsTheBackpackAndSwapsWithTheWornOne(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, backpackWith(new ItemStack(Items.APPLE)));
		player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
		helper.assertTrue(firstStored(WornBackpacks.get(player)).is(Items.APPLE), "the backpack should be worn");
		helper.assertTrue(player.getMainHandItem().isEmpty(), "the hand should be empty");
		helper.assertTrue(WornBackpacks.appearance(player).has(DataComponents.CONTAINER) == false
				&& WornBackpacks.appearance(player).is(BackpackItems.backpack()), "the synced look should have no contents");

		player.setItemInHand(InteractionHand.MAIN_HAND, backpackWith(new ItemStack(Items.BREAD)));
		player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
		helper.assertTrue(firstStored(WornBackpacks.get(player)).is(Items.BREAD), "the new backpack should be worn");
		helper.assertTrue(firstStored(player.getMainHandItem()).is(Items.APPLE), "the old one should be in the hand");
		helper.succeed();
	}

	@GameTest
	public void keyOpensTheWornBackpackAndChangesAreSavedInIt(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		WornBackpacks.set(player, new ItemStack(BackpackItems.backpack()));
		WornBackpackActions.onKey(player);
		helper.assertTrue(player.containerMenu instanceof BackpackMenu, "the key should open the backpack");
		player.containerMenu.getSlot(0).set(new ItemStack(Items.IRON_INGOT, 7));
		player.containerMenu.getSlot(0).setChanged();
		helper.assertTrue(firstStored(WornBackpacks.get(player)).getCount() == 7, "the worn backpack should hold what was put in the screen");
		helper.succeed();
	}

	@GameTest
	public void sneakKeyTakesItOffAndClosesItsScreen(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		WornBackpacks.set(player, backpackWith(new ItemStack(Items.COAL)));
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		player.setShiftKeyDown(true);
		WornBackpackActions.onKey(player);
		helper.assertFalse(WornBackpacks.isWearing(player), "the backpack should be taken off");
		helper.assertTrue(firstStored(player.getMainHandItem()).is(Items.COAL), "it should go to the empty hand, contents included");
		helper.assertFalse(menu.stillValid(player), "its screen must close, or its contents could be duplicated");
		helper.succeed();
	}

	@GameTest
	public void deathWithoutKeepInventoryDropsItWithItsContents(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		WornBackpacks.set(player, backpackWith(new ItemStack(Items.GOLD_INGOT)));
		ItemEntity drop = WornBackpackActions.takeDeathDrop(player);
		helper.assertTrue(drop != null && firstStored(drop.getItem()).is(Items.GOLD_INGOT), "the backpack should drop with its contents");
		helper.assertFalse(WornBackpacks.isWearing(player), "it should no longer be worn");
		helper.succeed();
	}
}
