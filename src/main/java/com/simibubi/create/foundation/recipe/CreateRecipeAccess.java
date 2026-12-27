package com.simibubi.create.foundation.recipe;

import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class CreateRecipeAccess {

	private static RecipeMap clientRecipes = RecipeMap.EMPTY;

	public static void setClientRecipes(RecipeMap recipes) {
		clientRecipes = recipes;
	}

	public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(Level level,
		RecipeType<T> type) {
		if (level instanceof ServerLevel serverLevel)
			return serverLevel.recipeAccess()
				.recipeMap()
				.byType(type);
		if (level.isClientSide())
			return clientRecipes.byType(type);
		return List.of();
	}

	public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> clientByType(RecipeType<T> type) {
		return clientRecipes.byType(type);
	}

	public static @Nullable RecipeHolder<?> clientByKey(Identifier id) {
		return clientRecipes.byKey(ResourceKey.create(Registries.RECIPE, id));
	}

}
