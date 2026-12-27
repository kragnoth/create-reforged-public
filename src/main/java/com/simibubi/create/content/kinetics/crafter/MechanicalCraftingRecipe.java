package com.simibubi.create.content.kinetics.crafter;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllRecipeTypes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

public record MechanicalCraftingRecipe(ShapedRecipePattern pattern, ItemStackTemplate result, boolean acceptMirrored)
	implements Recipe<CraftingInput> {

	public static final MapCodec<MechanicalCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
		.group(ShapedRecipePattern.MAP_CODEC.forGetter(MechanicalCraftingRecipe::pattern),
			ItemStackTemplate.CODEC.fieldOf("result")
				.forGetter(MechanicalCraftingRecipe::result),
			Codec.BOOL.optionalFieldOf("accept_mirrored", false)
				.forGetter(MechanicalCraftingRecipe::acceptMirrored))
		.apply(instance, MechanicalCraftingRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, MechanicalCraftingRecipe> STREAM_CODEC =
		StreamCodec.composite(ShapedRecipePattern.STREAM_CODEC, MechanicalCraftingRecipe::pattern,
			ItemStackTemplate.STREAM_CODEC, MechanicalCraftingRecipe::result, ByteBufCodecs.BOOL,
			MechanicalCraftingRecipe::acceptMirrored, MechanicalCraftingRecipe::new);

	public static final RecipeSerializer<MechanicalCraftingRecipe> SERIALIZER =
		new RecipeSerializer<>(CODEC, STREAM_CODEC);

	@Override
	public boolean matches(CraftingInput input, Level level) {
		if (acceptMirrored)
			return pattern.matches(input);

		if (input.width() != pattern.width() || input.height() != pattern.height())
			return false;
		List<Optional<Ingredient>> ingredients = pattern.ingredients();
		for (int i = 0; i < ingredients.size(); i++)
			if (!Ingredient.testOptionalIngredient(ingredients.get(i), input.getItem(i)))
				return false;
		return true;
	}

	@Override
	public ItemStack assemble(CraftingInput input) {
		return result.create();
	}

	@Override
	public RecipeType<MechanicalCraftingRecipe> getType() {
		return AllRecipeTypes.MECHANICAL_CRAFTING.type();
	}

	@Override
	public RecipeSerializer<MechanicalCraftingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}

}
