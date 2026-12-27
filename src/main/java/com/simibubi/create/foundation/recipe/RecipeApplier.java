package com.simibubi.create.foundation.recipe;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public class RecipeApplier {

	public static void applyRecipeOn(ItemEntity entity, ProcessingRecipe<?, ?> recipe, boolean returnProcessingRemainder) {
		List<ItemStack> stacks = applyRecipeOn(entity.level(), entity.getItem(), recipe, returnProcessingRemainder);
		if (stacks.isEmpty()) {
			entity.discard();
			return;
		}
		entity.setItem(stacks.removeFirst());
		for (ItemStack additional : stacks) {
			ItemEntity entityIn = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), additional);
			entityIn.setDeltaMovement(entity.getDeltaMovement());
			entity.level()
				.addFreshEntity(entityIn);
		}
	}

	public static List<ItemStack> applyRecipeOn(Level level, ItemStack stackIn, ProcessingRecipe<?, ?> recipe,
		boolean returnProcessingRemainder) {
		List<ItemStack> stacks = new ArrayList<>();
		for (int i = 0; i < stackIn.getCount(); i++) {
			for (ItemStack stack : recipe.rollResults(recipe.getRollableResults(), level.getRandom()))
				addToList(stack, stacks);
			if (returnProcessingRemainder) {
				ItemStackTemplate remainder = stackIn.getCraftingRemainder();
				if (remainder != null)
					addToList(remainder.create(), stacks);
			}
		}
		return stacks;
	}

	public static List<ItemStack> applyRecipeOn(Level level, ItemStack stackIn, AbstractCookingRecipe recipe) {
		List<ItemStack> stacks = new ArrayList<>();
		SingleRecipeInput input = new SingleRecipeInput(stackIn.copyWithCount(1));
		for (int i = 0; i < stackIn.getCount(); i++)
			addToList(recipe.assemble(input), stacks);
		return stacks;
	}

	public static void addToList(ItemStack stack, List<ItemStack> stacks) {
		ItemHelper.addToList(stack, stacks);
	}

}
