package io.github.lyphmods.backpack.gametest;

import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.world.item.ItemStack;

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
					new ItemStack(BackpackItems.backpack())));
			server.runCommand("setblock 2 -60 3 lyph_backpack:backpack[facing=north]");
			server.runCommand("setblock -2 -60 3 lyph_backpack:backpack[facing=east]");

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
		}
	}

	private static void screenshot(ClientGameTestContext context, CameraType camera, String name) {
		context.runOnClient(minecraft -> minecraft.options.setCameraType(camera));
		context.waitTicks(20);
		context.takeScreenshot(name);
	}
}
