package io.github.lyphmods.backpack.gametest;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import io.github.lyphmods.backpack.worn.WornBackpackActions;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

/** Backpack upgrades at the smithing table (SPEC.md §10 and §16). */
public class UpgradeGameTest {
	private static final BlockPos POS = new BlockPos(1, 2, 1);
	/** For a three-row backpack: after the chest grid, the specialized slots and the player's 36 slots. */
	private static final int FIRST_CRAFTING_SLOT = BackpackStorage.BASE_SIZE + BackpackAttachment.count() + 36;
	private static final int RESULT_SLOT = FIRST_CRAFTING_SLOT + 9;

	@GameTest
	public void theCraftingGridCraftsAndGivesBackWhatIsLeftWhenClosed(GameTestHelper helper) {
		ServerPlayer player = PlacedBackpackGameTest.survivalPlayer(helper);
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		BackpackUpgrades.add(backpack, BackpackUpgrade.CRAFTING_GRID);
		WornBackpacks.set(player, backpack);
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		helper.assertTrue(menu.hasCraftingGrid() && menu.getSlot(FIRST_CRAFTING_SLOT).isActive(), "the grid is there");

		Slot corner = menu.getSlot(FIRST_CRAFTING_SLOT);
		corner.set(new ItemStack(Items.OAK_LOG, 3));
		helper.assertTrue(menu.getSlot(RESULT_SLOT).getItem().is(Items.OAK_PLANKS), "a log in the grid gives planks");

		menu.quickMoveStack(player, RESULT_SLOT);
		helper.assertTrue(player.getInventory().countItem(Items.OAK_PLANKS) == 4, "shift-click crafts once per call, into the inventory");
		helper.assertTrue(corner.getItem().getCount() == 2, "the log is used up");

		player.closeContainer();
		helper.assertTrue(player.getInventory().countItem(Items.OAK_LOG) == 2, "closing gives back what was left in the grid");
		helper.assertTrue(WornBackpacks.get(player).get(DataComponents.CONTAINER).nonEmptyItemCopyStream().findAny().isEmpty(),
				"nothing went into the backpack");
		helper.succeed();
	}

	@GameTest
	public void chestsAddRowsUpToSevenAndKeepTheContents(GameTestHelper helper) {
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 3))));
		for (int level = 1; level <= BackpackUpgrade.EXTRA_ROWS.maxLevel(); level++) {
			Optional<RecipeHolder<SmithingRecipe>> recipe = upgradeRecipe(helper, backpack, Items.CHEST);
			helper.assertTrue(recipe.isPresent(), "a chest adds row " + level);
			backpack = recipe.get().value().assemble(input(backpack, Items.CHEST));
		}
		helper.assertTrue(BackpackStorage.rows(backpack) == BackpackStorage.MAX_ROWS, "seven rows at the end");
		helper.assertTrue(upgradeRecipe(helper, backpack, Items.CHEST).isEmpty(), "no eighth row: nothing taken for nothing");

		ServerPlayer player = PlacedBackpackGameTest.survivalPlayer(helper);
		WornBackpacks.set(player, backpack);
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		helper.assertTrue(menu.rows() == 7, "the worn backpack opens with seven rows");
		helper.assertTrue(menu.getSlot(0).getItem().is(Items.DIAMOND), "its contents are kept");
		menu.getSlot(62).set(new ItemStack(Items.EMERALD));
		player.closeContainer();

		ItemStack worn = WornBackpacks.get(player);
		helper.setBlock(POS, BackpackBlocks.block());
		BackpackBlockEntity placed = helper.getBlockEntity(POS, BackpackBlockEntity.class);
		placed.applyComponentsFromItemStack(worn);
		helper.assertTrue(placed.getContainerSize() == 63 && placed.getItem(62).is(Items.EMERALD), "placed, it has its 63 slots");
		helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
		ItemStack dropped = helper.getEntities(EntityTypes.ITEM).getFirst().getItem();
		helper.assertTrue(BackpackStorage.rows(dropped) == 7, "broken, it keeps its rows");
		helper.assertTrue(dropped.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(stack -> stack.is(Items.EMERALD)),
				"and the last row's contents");
		helper.succeed();
	}

	@GameTest
	public void theEnderPocketShowsTheEnderChestInATab(GameTestHelper helper) {
		ServerPlayer player = PlacedBackpackGameTest.survivalPlayer(helper);
		player.getEnderChestInventory().setItem(0, new ItemStack(Items.ENDER_PEARL));
		WornBackpacks.set(player, new ItemStack(BackpackItems.backpack()));
		WornBackpackActions.onKey(player);
		helper.assertFalse(player.containerMenu.clickMenuButton(player, BackpackMenu.ENDER_TAB), "no ender tab without the upgrade");

		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		helper.assertTrue(upgradeRecipe(helper, backpack, Items.ENDER_CHEST).isPresent(), "an ender chest gives the ender pocket");
		BackpackUpgrades.add(backpack, BackpackUpgrade.ENDER_POCKET);
		player.closeContainer();
		WornBackpacks.set(player, backpack);
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		helper.assertTrue(menu.hasEnderPocket(), "the ender tab is there");
		helper.assertTrue(menu.clickMenuButton(player, BackpackMenu.ENDER_TAB), "the tab switches");
		helper.assertTrue(player.containerMenu == menu && menu.isShowingEnder(), "in the same window");
		Slot first = menu.getSlot(menu.firstEnderSlot());
		helper.assertTrue(first.isActive() && first.getItem().is(Items.ENDER_PEARL), "the player's ender chest is shown");
		helper.assertFalse(menu.getSlot(0).isActive(), "the backpack grid is hidden meanwhile");

		player.getInventory().setItem(9, new ItemStack(Items.DIAMOND));
		int inventorySlot = menu.rows() * 9 + BackpackAttachment.count();
		menu.quickMoveStack(player, inventorySlot);
		helper.assertTrue(player.getEnderChestInventory().countItem(Items.DIAMOND) == 1, "shift-click goes into the ender chest");
		helper.assertTrue(menu.clickMenuButton(player, BackpackMenu.BACKPACK_TAB) && !menu.isShowingEnder(), "and back to the backpack");
		helper.succeed();
	}

	@GameTest
	public void withoutTheUpgradeTheGridIsNotThere(GameTestHelper helper) {
		ServerPlayer player = PlacedBackpackGameTest.survivalPlayer(helper);
		WornBackpacks.set(player, new ItemStack(BackpackItems.backpack()));
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		helper.assertFalse(menu.hasCraftingGrid(), "no grid without the upgrade");
		helper.assertFalse(menu.getSlot(FIRST_CRAFTING_SLOT).isActive(), "its slots are hidden");
		helper.assertFalse(menu.getSlot(FIRST_CRAFTING_SLOT).mayPlace(new ItemStack(Items.OAK_LOG)), "and take nothing");
		helper.succeed();
	}

	@GameTest
	public void aPlacedUpgradedBackpackOpensWithItsGrid(GameTestHelper helper) {
		ItemStack upgraded = new ItemStack(BackpackItems.backpack());
		BackpackUpgrades.add(upgraded, BackpackUpgrade.CRAFTING_GRID);
		helper.setBlock(POS, BackpackBlocks.block());
		BackpackBlockEntity backpack = helper.getBlockEntity(POS, BackpackBlockEntity.class);
		backpack.applyComponentsFromItemStack(upgraded);
		ServerPlayer player = PlacedBackpackGameTest.survivalPlayer(helper);
		player.openMenu(backpack);
		helper.assertTrue(((BackpackMenu) player.containerMenu).hasCraftingGrid(), "the placed backpack has its grid");
		helper.succeed();
	}

	@GameTest
	public void aCraftingTableUpgradesTheBackpackAndKeepsItsContents(GameTestHelper helper) {
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 3))));
		Optional<RecipeHolder<SmithingRecipe>> recipe = upgradeRecipe(helper, backpack, Items.CRAFTING_TABLE);
		helper.assertTrue(recipe.isPresent(), "template + backpack + crafting table is a smithing recipe");

		ItemStack upgraded = recipe.get().value().assemble(input(backpack, Items.CRAFTING_TABLE));
		helper.assertTrue(BackpackUpgrades.has(upgraded, BackpackUpgrade.CRAFTING_GRID), "the backpack has the crafting grid");
		helper.assertTrue(upgraded.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().anyMatch(stack -> stack.is(Items.DIAMOND) && stack.getCount() == 3),
				"the backpack keeps its contents");
		helper.assertTrue(upgradeRecipe(helper, upgraded, Items.CRAFTING_TABLE).isEmpty(), "an upgraded backpack is refused: nothing is taken for nothing");
		helper.assertTrue(upgradeRecipe(helper, backpack, Items.DIAMOND).isEmpty(), "another material gives nothing");
		helper.succeed();
	}

	@GameTest
	public void aPlacedBackpackKeepsItsUpgradeWhenBroken(GameTestHelper helper) {
		ItemStack upgraded = new ItemStack(BackpackItems.backpack());
		BackpackUpgrades.add(upgraded, BackpackUpgrade.CRAFTING_GRID);
		helper.setBlock(POS, BackpackBlocks.block());
		helper.getBlockEntity(POS, BackpackBlockEntity.class).applyComponentsFromItemStack(upgraded);
		helper.assertTrue(BackpackUpgrades.has(helper.getBlockEntity(POS, BackpackBlockEntity.class).toItemStack(), BackpackUpgrade.CRAFTING_GRID),
				"picking it up keeps the upgrade");
		helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
		ItemStack dropped = helper.getEntities(EntityTypes.ITEM).getFirst().getItem();
		helper.assertTrue(BackpackUpgrades.has(dropped, BackpackUpgrade.CRAFTING_GRID), "breaking it keeps the upgrade");
		helper.succeed();
	}

	private static Optional<RecipeHolder<SmithingRecipe>> upgradeRecipe(GameTestHelper helper, ItemStack backpack, Item material) {
		return helper.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input(backpack, material), helper.getLevel());
	}

	private static SmithingRecipeInput input(ItemStack backpack, Item material) {
		return new SmithingRecipeInput(new ItemStack(BackpackItems.upgradeTemplate()), backpack, new ItemStack(material));
	}
}
