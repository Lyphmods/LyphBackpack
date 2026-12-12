package io.github.lyphmods.backpack.gametest;

import static io.github.lyphmods.backpack.gametest.PlacedBackpackGameTest.survivalPlayer;

import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.attachment.BackpackAttachments;
import io.github.lyphmods.backpack.block.BackpackBlock;
import io.github.lyphmods.backpack.block.BackpackBlockEntity;
import io.github.lyphmods.backpack.block.BackpackBlocks;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.worn.WornBackpackActions;
import io.github.lyphmods.backpack.worn.WornBackpacks;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/** The specialized slots (SPEC.md §12 to §15). */
public class AttachmentGameTest {
	private static final BlockPos POS = new BlockPos(1, 2, 1);

	@GameTest
	public void eachSlotTakesOnlyItsKind(GameTestHelper helper) {
		helper.setBlock(POS, BackpackBlocks.block());
		ServerPlayer player = survivalPlayer(helper);
		player.openMenu(helper.getBlockEntity(POS, BackpackBlockEntity.class));
		Slot spyglass = attachmentSlot(player, BackpackAttachment.SPYGLASS);
		Slot lantern = attachmentSlot(player, BackpackAttachment.LANTERN);
		helper.assertTrue(spyglass.mayPlace(new ItemStack(Items.SPYGLASS)), "the spyglass slot takes a spyglass");
		helper.assertFalse(spyglass.mayPlace(new ItemStack(Items.LANTERN)), "the spyglass slot refuses a lantern");
		helper.assertTrue(lantern.mayPlace(new ItemStack(Items.SOUL_LANTERN)), "the lantern slot takes a soul lantern");
		helper.assertTrue(lantern.mayPlace(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("waxed_oxidized_copper_lantern")))), "the lantern slot takes copper lanterns");
		helper.assertFalse(lantern.mayPlace(new ItemStack(Items.TORCH)), "the lantern slot refuses a torch");
		helper.assertTrue(lantern.getMaxStackSize() == 1, "one lantern per slot");
		Slot compass = attachmentSlot(player, BackpackAttachment.COMPASS);
		helper.assertTrue(compass.mayPlace(new ItemStack(Items.COMPASS)), "the compass slot takes a compass");
		helper.assertTrue(compass.mayPlace(new ItemStack(Items.RECOVERY_COMPASS)), "the compass slot takes a recovery compass");
		helper.assertFalse(compass.mayPlace(new ItemStack(Items.CLOCK)), "the compass slot refuses a clock");
		helper.succeed();
	}

	@GameTest
	public void aLanternLightsThePlacedBackpackAndHoppersCannotReachIt(GameTestHelper helper) {
		helper.setBlock(POS, BackpackBlocks.block());
		BackpackBlockEntity backpack = helper.getBlockEntity(POS, BackpackBlockEntity.class);
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.SOUL_LANTERN));
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 10);
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.LANTERN));
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 15);
		helper.assertTrue(backpack.getContainerSize() == BackpackStorage.BASE_SIZE, "hoppers only see the 27-slot grid");
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), ItemStack.EMPTY);
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 0);
		helper.succeed();
	}

	@GameTest
	public void attachmentsTravelWithTheBlockAndTheItem(GameTestHelper helper) {
		helper.setBlock(POS, BackpackBlocks.block());
		helper.getBlockEntity(POS, BackpackBlockEntity.class).attachments()
				.setItem(BackpackAttachment.SPYGLASS.index(), new ItemStack(Items.SPYGLASS));
		helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
		ItemStack dropped = helper.getEntities(net.minecraft.world.entity.EntityTypes.ITEM).getFirst().getItem();
		helper.assertTrue(BackpackAttachments.has(dropped, BackpackAttachment.SPYGLASS), "the dropped backpack keeps its spyglass");
		helper.succeed();
	}

	@GameTest
	public void aLanternPutInTheWornBackpackShowsInItsAppearance(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		WornBackpacks.set(player, new ItemStack(BackpackItems.backpack()));
		WornBackpackActions.onKey(player);
		Slot lantern = attachmentSlot(player, BackpackAttachment.LANTERN);
		lantern.set(new ItemStack(Items.LANTERN));
		lantern.setChanged();
		helper.assertTrue(BackpackAttachments.has(WornBackpacks.get(player), BackpackAttachment.LANTERN), "the worn backpack holds the lantern");
		helper.assertTrue(BackpackAttachments.has(WornBackpacks.appearance(player), BackpackAttachment.LANTERN), "other players see the lantern");
		helper.succeed();
	}

	@GameTest
	public void aDestroyedBackpackSpillsItsAttachments(GameTestHelper helper) {
		ItemStack backpack = new ItemStack(BackpackItems.backpack());
		backpack.set(BackpackAttachments.component(), ItemContainerContents.fromItems(List.of(new ItemStack(Items.SPYGLASS))));
		BlockPos at = helper.absolutePos(POS);
		ItemEntity entity = new ItemEntity(helper.getLevel(), at.getX() + 0.5, at.getY(), at.getZ() + 0.5, backpack);
		helper.getLevel().addFreshEntity(entity);
		entity.hurtServer(helper.getLevel(), helper.getLevel().damageSources().lava(), 100.0F);
		helper.assertItemEntityPresent(Items.SPYGLASS);
		helper.succeed();
	}

	@GameTest
	public void rightClickingTheLanternSwitchesItOffAndPuttingOneInLightsIt(GameTestHelper helper) {
		helper.setBlock(POS, BackpackBlocks.block());
		BackpackBlockEntity backpack = helper.getBlockEntity(POS, BackpackBlockEntity.class);
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.LANTERN));
		ServerPlayer player = survivalPlayer(helper);
		player.openMenu(backpack);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		int lanternSlot = BackpackStorage.BASE_SIZE + BackpackAttachment.LANTERN.index();

		menu.clicked(lanternSlot, 1, ContainerInput.PICKUP, player);
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 0);
		helper.assertTrue(menu.getSlot(lanternSlot).hasItem() && menu.getCarried().isEmpty(), "the lantern stays in its slot");
		helper.assertFalse(BackpackAttachments.isOn(backpack.toItemStack(), BackpackAttachment.LANTERN), "the item keeps it switched off");

		menu.clicked(lanternSlot, 1, ContainerInput.PICKUP, player);
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 15);

		menu.clicked(lanternSlot, 1, ContainerInput.PICKUP, player);
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), ItemStack.EMPTY);
		backpack.attachments().setItem(BackpackAttachment.LANTERN.index(), new ItemStack(Items.SOUL_LANTERN));
		helper.assertBlockProperty(POS, BackpackBlock.LANTERN_LIGHT, 10);
		helper.succeed();
	}

	@GameTest
	public void rightClickingTheCompassSwitchesItsDisplayOffAndPuttingOneSwitchesItOn(GameTestHelper helper) {
		ServerPlayer player = survivalPlayer(helper);
		WornBackpacks.set(player, new ItemStack(BackpackItems.backpack()));
		WornBackpackActions.onKey(player);
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		int compassSlot = BackpackStorage.BASE_SIZE + BackpackAttachment.COMPASS.index();
		Slot compass = menu.getSlot(compassSlot);
		compass.set(new ItemStack(Items.COMPASS));
		compass.setChanged();
		helper.assertTrue(BackpackAttachments.isOn(WornBackpacks.appearance(player), BackpackAttachment.COMPASS), "a compass comes in switched on");

		menu.clicked(compassSlot, 1, ContainerInput.PICKUP, player);
		helper.assertTrue(compass.hasItem() && menu.getCarried().isEmpty(), "the compass stays in its slot");
		helper.assertFalse(BackpackAttachments.isOn(WornBackpacks.appearance(player), BackpackAttachment.COMPASS), "the wearer's client sees it switched off");
		helper.assertTrue(BackpackAttachments.isOn(WornBackpacks.get(player), BackpackAttachment.LANTERN), "the lantern's state is its own");

		compass.set(ItemStack.EMPTY);
		compass.set(new ItemStack(Items.RECOVERY_COMPASS));
		compass.setChanged();
		helper.assertTrue(BackpackAttachments.isOn(WornBackpacks.get(player), BackpackAttachment.COMPASS), "putting a compass in switches it on");
		helper.succeed();
	}

	@GameTest
	public void aSwitchedOffCompassStaysOffOnThePlacedBackpack(GameTestHelper helper) {
		ItemStack item = new ItemStack(BackpackItems.backpack());
		item.set(BackpackAttachments.component(), ItemContainerContents.fromItems(List.of(ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.COMPASS))));
		item.set(BackpackAttachments.switchedOffComponent(BackpackAttachment.COMPASS), Unit.INSTANCE);
		helper.setBlock(POS, BackpackBlocks.block());
		BackpackBlockEntity backpack = helper.getBlockEntity(POS, BackpackBlockEntity.class);
		backpack.applyComponentsFromItemStack(item);
		helper.assertFalse(backpack.attachments().isOn(BackpackAttachment.COMPASS), "placing keeps it switched off");
		helper.assertTrue(backpack.attachments().isOn(BackpackAttachment.LANTERN), "and leaves the lantern alone");
		helper.assertFalse(BackpackAttachments.isOn(backpack.toItemStack(), BackpackAttachment.COMPASS), "picking up keeps it switched off");
		helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
		ItemStack dropped = helper.getEntities(net.minecraft.world.entity.EntityTypes.ITEM).getFirst().getItem();
		helper.assertFalse(BackpackAttachments.isOn(dropped, BackpackAttachment.COMPASS), "breaking it keeps it switched off");
		helper.succeed();
	}

	private static Slot attachmentSlot(ServerPlayer player, BackpackAttachment kind) {
		BackpackMenu menu = (BackpackMenu) player.containerMenu;
		return menu.getSlot(BackpackStorage.BASE_SIZE + kind.index());
	}
}
