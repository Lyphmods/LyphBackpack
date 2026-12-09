package io.github.lyphmods.backpack.gametest;

import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.item.BackpackItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The backpack set on the ground (SPEC.md §4, §7): its contents always travel as one item. */
public class PlacedBackpackGameTest {
	private static final BlockPos FLOOR = new BlockPos(1, 1, 1);
	private static final BlockPos ABOVE = FLOOR.above();

	@GameTest
	public void sneakPlacingThenPickingUpKeepsTheContents(GameTestHelper helper) {
		helper.setBlock(FLOOR, Blocks.STONE);
		ServerPlayer player = survivalPlayer(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, backpackWith(new ItemStack(Items.DIAMOND, 3)));

		player.setShiftKeyDown(true);
		click(helper, player, FLOOR, Direction.UP);
		helper.assertBlockPresent(BackpackBlocks.block(), ABOVE);
		helper.assertTrue(player.getMainHandItem().isEmpty(), "the backpack should leave the hand");
		BackpackBlockEntity placed = helper.getBlockEntity(ABOVE, BackpackBlockEntity.class);
		helper.assertTrue(placed.getItem(0).is(Items.DIAMOND) && placed.getItem(0).getCount() == 3, "the contents should be in the placed backpack");

		click(helper, player, ABOVE, Direction.UP);
		helper.assertBlockPresent(Blocks.AIR, ABOVE);
		ItemStack picked = player.getInventory().getNonEquipmentItems().stream()
				.filter(stack -> stack.is(BackpackItems.backpack())).findFirst().orElse(ItemStack.EMPTY);
		helper.assertTrue(firstStored(picked).is(Items.DIAMOND), "the picked-up backpack should be in the inventory with its contents");
		helper.succeed();
	}

	@GameTest
	public void plainRightClickDoesNotPlace(GameTestHelper helper) {
		helper.setBlock(FLOOR, Blocks.STONE);
		ServerPlayer player = survivalPlayer(helper);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BackpackItems.backpack()));
		click(helper, player, FLOOR, Direction.UP);
		helper.assertBlockPresent(Blocks.AIR, ABOVE);
		helper.succeed();
	}

	@GameTest
	public void breakingDropsOneBackpackWithItsContents(GameTestHelper helper) {
		helper.setBlock(ABOVE, BackpackBlocks.block());
		helper.getBlockEntity(ABOVE, BackpackBlockEntity.class).setItem(4, new ItemStack(Items.EMERALD, 5));

		helper.getLevel().destroyBlock(helper.absolutePos(ABOVE), true);
		List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM);
		helper.assertTrue(drops.size() == 1, "exactly one item should drop, got " + drops.size());
		ItemStack dropped = drops.getFirst().getItem();
		helper.assertTrue(dropped.is(BackpackItems.backpack()), "the drop should be the backpack");
		helper.assertTrue(firstStored(dropped).is(Items.EMERALD), "the dropped backpack should hold the emeralds");
		helper.succeed();
	}

	@GameTest
	public void hoppersCannotPutABackpackOrAShulkerBoxInside(GameTestHelper helper) {
		helper.setBlock(ABOVE, BackpackBlocks.block());
		BackpackBlockEntity backpack = helper.getBlockEntity(ABOVE, BackpackBlockEntity.class);
		helper.assertFalse(backpack.canPlaceItem(0, new ItemStack(BackpackItems.backpack())), "no backpack inside a backpack");
		helper.assertFalse(backpack.canPlaceItem(0, new ItemStack(Items.SHULKER_BOX)), "no shulker box inside a backpack");
		helper.assertTrue(backpack.canPlaceItem(0, new ItemStack(Items.BUNDLE)), "a bundle is allowed");
		helper.succeed();
	}

	@GameTest
	public void destroyedItemSpillsItsContents(GameTestHelper helper) {
		ItemEntity entity = new ItemEntity(helper.getLevel(), helper.absolutePos(ABOVE).getX() + 0.5, helper.absolutePos(ABOVE).getY(),
				helper.absolutePos(ABOVE).getZ() + 0.5, backpackWith(new ItemStack(Items.GOLD_INGOT, 2)));
		helper.getLevel().addFreshEntity(entity);
		entity.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lava(), 100.0F);
		helper.assertItemEntityPresent(Items.GOLD_INGOT);
		helper.succeed();
	}

	private static ServerPlayer survivalPlayer(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		return player;
	}

	private static ItemStack backpackWith(ItemStack content) {
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(content)));
		return backpack;
	}

	private static ItemStack firstStored(ItemStack backpack) {
		return backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
				.nonEmptyItemCopyStream().findFirst().orElse(ItemStack.EMPTY);
	}

	/** A real right-click through the server's interaction code (sneaking, empty-hand rules included). */
	private static void click(GameTestHelper helper, ServerPlayer player, BlockPos relative, Direction face) {
		BlockPos pos = helper.absolutePos(relative);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false);
		player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
	}
}
