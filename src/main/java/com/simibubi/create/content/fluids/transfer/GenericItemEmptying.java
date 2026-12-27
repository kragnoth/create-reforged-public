package com.simibubi.create.content.fluids.transfer;

import java.util.List;
import java.util.Optional;

import com.mojang.datafixers.util.Pair;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;
import com.simibubi.create.foundation.recipe.CreateRecipeAccess;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class GenericItemEmptying {

	public static boolean canItemBeEmptied(Level world, ItemStack stack) {
		if (findRecipe(world, stack).isPresent())
			return true;
		return !emptyItem(world, stack, true).getFirst()
			.isEmpty();
	}

	public static Optional<EmptyingRecipe> findRecipe(Level world, ItemStack stack) {
		if (stack.isEmpty())
			return Optional.empty();
		SingleRecipeInput input = new SingleRecipeInput(stack);
		return CreateRecipeAccess.byType(world, AllRecipeTypes.EMPTYING.<EmptyingRecipe>type())
			.stream()
			.map(RecipeHolder::value)
			.filter(r -> r.matches(input, world))
			.findFirst();
	}

	public static Pair<FluidStack, ItemStack> emptyItem(Level world, ItemStack stack, boolean simulate) {
		Pair<FluidStack, ItemStack> none = Pair.of(FluidStack.EMPTY, ItemStack.EMPTY);
		if (stack.isEmpty())
			return none;

		Optional<EmptyingRecipe> recipe = findRecipe(world, stack);
		if (recipe.isPresent()) {
			EmptyingRecipe emptyingRecipe = recipe.get();
			List<ItemStack> results = emptyingRecipe.rollResults(world.getRandom());
			if (!simulate)
				stack.shrink(1);
			return Pair.of(emptyingRecipe.getResultingFluid()
				.copy(), results.isEmpty() ? ItemStack.EMPTY : results.getFirst());
		}

		if (PotionFluidHandler.isPotionItem(stack))
			return PotionFluidHandler.emptyPotion(stack, simulate);

		ItemStack single = stack.copyWithCount(1);
		ItemStacksResourceHandler scratch = new ItemStacksResourceHandler(1);
		scratch.set(0, ItemResource.of(single), 1);
		ResourceHandler<FluidResource> fluids =
			single.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forHandlerIndex(scratch, 0));
		if (fluids == null)
			return none;

		try (Transaction transaction = Transaction.openRoot()) {
			for (int i = 0; i < fluids.size(); i++) {
				FluidResource resource = fluids.getResource(i);
				if (resource.isEmpty())
					continue;
				int drained = fluids.extract(i, resource, Integer.MAX_VALUE, transaction);
				if (drained <= 0)
					continue;
				FluidStack fluid = resource.toStack(drained);
				ItemStack container = scratch.getResource(0)
					.toStack(scratch.getAmountAsInt(0));
				if (!simulate) {
					transaction.commit();
					stack.shrink(1);
				}
				return Pair.of(fluid, container);
			}
		}
		return none;
	}

}
