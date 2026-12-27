package com.simibubi.create.foundation.recipe.trie;

import java.util.concurrent.ExecutionException;
import java.util.function.Predicate;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.foundation.recipe.RecipeFinder;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

public class RecipeTrieFinder {
	private static final Cache<Object, RecipeTrie<?>> CACHED_TRIES = CacheBuilder.newBuilder().build();

	public static RecipeTrie<?> get(Object cacheKey, Level level, Predicate<RecipeHolder<? extends Recipe<?>>> conditions) throws ExecutionException {
		return CACHED_TRIES.get(cacheKey, () -> {
			RecipeTrie.Builder<Recipe<?>> builder = RecipeTrie.builder();
			for (RecipeHolder<? extends Recipe<?>> recipe : RecipeFinder.get(cacheKey, level, conditions))
				builder.insert(recipe.value());
			return builder.build();
		});
	}

	public static void invalidate() {
		CACHED_TRIES.invalidateAll();
	}
}
