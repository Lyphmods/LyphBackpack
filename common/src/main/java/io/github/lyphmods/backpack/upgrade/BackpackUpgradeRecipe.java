package io.github.lyphmods.backpack.upgrade;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.item.BackpackItems;
import io.github.lyphmods.backpack.platform.Registrar;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * A backpack upgrade at the smithing table (SPEC.md §10): template + backpack + material gives the
 * same backpack with the upgrade (one level more), everything else kept. Unlike vanilla's
 * {@code smithing_transform}, it refuses a backpack that already has the upgrade at its last level,
 * so no material is taken for nothing
 * (DECISIONS.md, 2026-12-12). JSON: {@code template}, {@code addition}, {@code upgrade}.
 */
public class BackpackUpgradeRecipe extends SimpleSmithingRecipe {
	public static final MapCodec<BackpackUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
			Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
			Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
			BackpackUpgrade.CODEC.fieldOf("upgrade").forGetter(recipe -> recipe.upgrade)
	).apply(instance, BackpackUpgradeRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, BackpackUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
			Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition,
			ByteBufCodecs.fromCodec(BackpackUpgrade.CODEC), recipe -> recipe.upgrade,
			BackpackUpgradeRecipe::new);
	public static final RecipeSerializer<BackpackUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient template;
	private final Ingredient addition;
	private final BackpackUpgrade upgrade;

	public BackpackUpgradeRecipe(Recipe.CommonInfo commonInfo, Ingredient template, Ingredient addition, BackpackUpgrade upgrade) {
		super(commonInfo);
		this.template = template;
		this.addition = addition;
		this.upgrade = upgrade;
	}

	public static void register(Registrar<RecipeSerializer<?>> registrar) {
		registrar.register(ResourceKey.create(Registries.RECIPE_SERIALIZER, LyphBackpack.id("backpack_upgrade")), SERIALIZER);
	}

	@Override
	public boolean matches(SmithingRecipeInput input, Level level) {
		return super.matches(input, level) && !BackpackUpgrades.isMaxed(input.base(), upgrade);
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput input) {
		ItemStack upgraded = input.base().copyWithCount(1);
		BackpackUpgrades.add(upgraded, upgrade);
		return upgraded;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return Optional.of(template);
	}

	@Override
	public Ingredient baseIngredient() {
		return Ingredient.of(BackpackItems.backpack());
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return Optional.of(addition);
	}

	@Override
	public RecipeSerializer<BackpackUpgradeRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	protected PlacementInfo createPlacementInfo() {
		return PlacementInfo.createFromOptionals(List.of(Optional.of(template), Optional.of(baseIngredient()), Optional.of(addition)));
	}
}
