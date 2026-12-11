package io.github.lyphmods.backpack.block;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The backpack block and its block entity type. Blocks register before block entity types and items on both loaders. */
public final class BackpackBlocks {
	private static BackpackBlock block;
	private static BlockEntityType<BackpackBlockEntity> blockEntityType;

	private BackpackBlocks() {
	}

	public static void registerBlocks(Registrar<Block> registrar) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, LyphBackpack.id("backpack"));
		block = new BackpackBlock(BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(MapColor.COLOR_BROWN)
				.sound(SoundType.WOOL)
				.strength(0.8F)
				.noOcclusion()
				.pushReaction(PushReaction.POPPED)
				.lightLevel(state -> state.getValue(BackpackBlock.LANTERN_LIGHT)));
		registrar.register(key, block);
	}

	public static void registerBlockEntityTypes(Registrar<BlockEntityType<?>> registrar) {
		blockEntityType = new BlockEntityType<>(BackpackBlockEntity::new, Set.of(block));
		registrar.register(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, LyphBackpack.id("backpack")), blockEntityType);
	}

	public static BackpackBlock block() {
		return block;
	}

	public static BlockEntityType<BackpackBlockEntity> blockEntityType() {
		return blockEntityType;
	}
}
