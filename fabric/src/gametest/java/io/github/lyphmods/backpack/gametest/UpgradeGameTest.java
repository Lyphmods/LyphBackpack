package io.github.lyphmods.backpack.gametest;

import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrade;
import io.github.lyphmods.backpack.upgrade.BackpackUpgrades;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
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
		helper.assertTrue(upgradeRecipe(helper, backpack, Items.CHEST).isEmpty(), "another material gives nothing");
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
