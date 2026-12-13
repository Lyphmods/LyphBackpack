package io.github.lyphmods.backpack.gametest;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import io.github.lyphmods.backpack.client.BackpackKeys;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import io.github.lyphmods.backpack.worn.WornBackpackActions;
import java.util.Arrays;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Screenshots of the backpack worn and placed, to check the provisional rendering from a cloud
 * session (no window there): .github/workflows/screenshots.yml runs it under a virtual display and
 * publishes the images on the {@code screenshots} branch (docs/IN_GAME_TESTING.md).
 */
public class BackpackScreenshotClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			server.runCommand("gamemode creative @a");
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			context.waitTicks(40);
			server.runOnServer(minecraftServer -> WornBackpacks.set(minecraftServer.getPlayerList().getPlayers().getFirst(),
					backpackWith(Items.SPYGLASS, Items.LANTERN)));
			server.runCommand("setblock 2 -60 3 lyph_backpack:backpack[facing=north]");
			server.runCommand("setblock -2 -60 3 lyph_backpack:backpack[facing=east]");
			server.runOnServer(minecraftServer -> {
				ServerLevel level = minecraftServer.overworld();
				((BackpackBlockEntity) level.getBlockEntity(new BlockPos(2, -60, 3))).attachments()
						.setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.LANTERN));
				((BackpackBlockEntity) level.getBlockEntity(new BlockPos(-2, -60, 3))).attachments()
						.setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.SOUL_LANTERN));
			});

			screenshot(context, CameraType.THIRD_PERSON_BACK, "worn_from_behind");
			screenshot(context, CameraType.THIRD_PERSON_FRONT, "worn_from_the_front");
			server.runCommand("tp @a 0.5 -60 0.5 90 0");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "worn_from_the_side");
			server.runCommand("item replace entity @a armor.chest with minecraft:iron_chestplate");
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "worn_over_a_chestplate");
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			context.runOnClient(minecraft -> minecraft.options.keyShift.setDown(true));
			screenshot(context, CameraType.THIRD_PERSON_BACK, "worn_while_crouching");
			context.runOnClient(minecraft -> minecraft.options.keyShift.setDown(false));
			server.runCommand("tp @a 0.5 -59 6.5 180 30");
			screenshot(context, CameraType.FIRST_PERSON, "placed_facing_north_and_east");

			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			server.runCommand("setblock 0 -60 24 minecraft:oak_log");
			screenshot(context, CameraType.FIRST_PERSON, "zoom_off");
			context.runOnClient(minecraft -> BackpackKeys.zoom().setDown(true));
			screenshot(context, CameraType.FIRST_PERSON, "zoom_on");
			context.runOnClient(minecraft -> BackpackKeys.zoom().setDown(false));
			screenshot(context, CameraType.FIRST_PERSON, "zoom_released");

			server.runCommand("time set midnight");
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "lantern_at_night");
			server.runOnServer(minecraftServer -> {
				ServerPlayer player = minecraftServer.getPlayerList().getPlayers().getFirst();
				ItemStack switchedOff = backpackWith(Items.SPYGLASS, Items.LANTERN);
				switchedOff.set(BackpackAttachments.switchedOffComponent(BackpackAttachment.LANTERN), Unit.INSTANCE);
				WornBackpacks.set(player, switchedOff);
			});
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "lantern_off_at_night");
			server.runCommand("time set noon");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "lantern_off_by_day");
			context.runOnClient(minecraft -> minecraft.options.keyUp.setDown(true));
			context.waitTicks(4);
			context.takeScreenshot("lantern_swinging_while_walking");
			context.runOnClient(minecraft -> minecraft.options.keyUp.setDown(false));

			server.runOnServer(minecraftServer -> {
				WornBackpacks.set(minecraftServer.getPlayerList().getPlayers().getFirst(), backpackWith(Items.SPYGLASS, Items.LANTERN, Items.COMPASS));
				ServerLevel level = minecraftServer.overworld();
				((BackpackBlockEntity) level.getBlockEntity(new BlockPos(2, -60, 3))).attachments()
						.setItem(BackpackAttachment.COMPASS.index(), new ItemStack(Items.COMPASS));
				((BackpackBlockEntity) level.getBlockEntity(new BlockPos(-2, -60, 3))).attachments()
						.setItem(BackpackAttachment.SPYGLASS.index(), new ItemStack(Items.SPYGLASS));
			});
			server.runCommand("tp @a 0.5 -60 0.5 0 0");
			screenshot(context, CameraType.THIRD_PERSON_BACK, "compass_and_spyglass_on_the_back");
			screenshot(context, CameraType.FIRST_PERSON, "compass_in_the_corner");
			context.runOnClient(minecraft -> BackpackKeys.zoom().setDown(true));
			screenshot(context, CameraType.THIRD_PERSON_FRONT, "spyglass_at_the_eye");
			context.runOnClient(minecraft -> BackpackKeys.zoom().setDown(false));
			server.runCommand("tp @a 0.5 -59 6.5 180 30");
			screenshot(context, CameraType.FIRST_PERSON, "compass_and_spyglass_on_placed_backpacks");

			server.runOnServer(minecraftServer -> {
				ServerPlayer player = minecraftServer.getPlayerList().getPlayers().getFirst();
				ItemStack upgraded = backpackWith(Items.SPYGLASS, Items.LANTERN, Items.COMPASS);
				BackpackUpgrades.add(upgraded, BackpackUpgrade.CRAFTING_GRID);
				WornBackpacks.set(player, upgraded);
				WornBackpackActions.onKey(player);
				player.containerMenu.getSlot(BackpackStorage.BASE_SIZE + BackpackAttachment.count() + 36).set(new ItemStack(Items.OAK_LOG, 3));
			});
			context.waitTicks(20);
			context.takeScreenshot("crafting_grid_in_the_backpack_screen");
			context.runOnClient(minecraft -> minecraft.player.closeContainer());
			context.waitTicks(10);

			server.runOnServer(minecraftServer -> {
				ServerPlayer player = minecraftServer.getPlayerList().getPlayers().getFirst();
				ItemStack upgraded = backpackWith(Items.SPYGLASS, Items.LANTERN, Items.COMPASS);
				for (BackpackUpgrade upgrade : BackpackUpgrade.values()) {
					for (int level = 0; level < upgrade.maxLevel(); level++) {
						BackpackUpgrades.add(upgraded, upgrade);
					}
				}
				WornBackpacks.set(player, upgraded);
				WornBackpackActions.onKey(player);
				player.containerMenu.getSlot(62).set(new ItemStack(Items.EMERALD, 5));
			});
			context.waitTicks(20);
			context.takeScreenshot("all_upgrades_seven_rows");
			click(context, -15, 120 + 28 + 13);
			context.takeScreenshot("ender_tab");
			click(context, -15, 120 + 13);
			click(context, -82, 35);
			context.takeScreenshot("crafting_grid_hidden");
			click(context, -15, 35);
			server.runOnServer(minecraftServer -> {
				ServerPlayer player = minecraftServer.getPlayerList().getPlayers().getFirst();
				player.getInventory().setItem(0, WornBackpacks.get(player).copy());
			});
			context.waitTicks(10);
			moveTo(context, 16, 18 + 7 * 18 + 13 + 58 + 8);
			context.takeScreenshot("upgrade_tooltip");
			context.getInput().holdKey(com.mojang.blaze3d.platform.InputConstants.KEY_LSHIFT);
			context.waitTicks(5);
			context.takeScreenshot("upgrade_tooltip_details");
			context.getInput().releaseKey(com.mojang.blaze3d.platform.InputConstants.KEY_LSHIFT);
			context.runOnClient(minecraft -> minecraft.player.closeContainer());
		}
	}

	/** A backpack with these items in its specialized slots, in slot order (spyglass, lantern, compass). */
	private static ItemStack backpackWith(Item... attachments) {
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		backpack.set(BackpackAttachments.component(), ItemContainerContents.fromItems(Arrays.stream(attachments).map(ItemStack::new).toList()));
		return backpack;
	}

	/** Moves the mouse to a point of the seven-row backpack screen, in GUI pixels from its top left corner. */
	private static void moveTo(ClientGameTestContext context, int x, int y) {
		double[] at = context.computeOnClient(minecraft -> {
			var window = minecraft.getWindow();
			int left = (window.getGuiScaledWidth() - 176) / 2;
			int top = (window.getGuiScaledHeight() - (114 + 7 * 18)) / 2;
			double scale = window.getGuiScale();
			return new double[] {(left + x) * scale, (top + y) * scale};
		});
		context.getInput().setCursorPos(at[0], at[1]);
		context.waitTicks(5);
	}

	private static void click(ClientGameTestContext context, int x, int y) {
		moveTo(context, x, y);
		context.getInput().pressMouse(0);
		context.waitTicks(10);
	}

	private static void screenshot(ClientGameTestContext context, CameraType camera, String name) {
		context.runOnClient(minecraft -> minecraft.options.setCameraType(camera));
		context.waitTicks(20);
		context.takeScreenshot(name);
	}
}
