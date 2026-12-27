package com.simibubi.create.content.fluids.potion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class PotionMixingRecipes {

	public static final List<Item> SUPPORTED_CONTAINERS =
		List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

	private record Sorted(PotionBrewing brewing, Map<Item, List<MixingRecipe>> byItem) {
	}

	private static volatile @Nullable Sorted sorted;

	public static Map<Item, List<MixingRecipe>> sortRecipesByItem(Level level) {
		PotionBrewing brewing = level.potionBrewing();
		Sorted current = sorted;
		if (current == null || current.brewing != brewing)
			sorted = current = new Sorted(brewing, createByItem(level));
		return current.byItem;
	}

	public static List<RecipeHolder<MixingRecipe>> createRecipes(Level level) {
		List<RecipeHolder<MixingRecipe>> recipes = new ArrayList<>();
		for (List<MixingRecipe> list : createByItem(level).values())
			for (MixingRecipe recipe : list)
				recipes.add(new RecipeHolder<>(
					ResourceKey.create(Registries.RECIPE, Create.asResource("potion_mixing_" + recipes.size())), recipe));
		return recipes;
	}

	private static Map<Item, List<MixingRecipe>> createByItem(Level level) {
		PotionBrewing brewing = level.potionBrewing();
		List<Holder.Reference<Potion>> potions = level.registryAccess()
			.lookupOrThrow(Registries.POTION)
			.listElements()
			.toList();

		Map<Item, List<MixingRecipe>> byItem = new HashMap<>();
		for (Item item : BuiltInRegistries.ITEM) {
			if (item == Items.AIR)
				continue;
			ItemStack ingredient = new ItemStack(item);
			if (!brewing.isIngredient(ingredient))
				continue;
			List<MixingRecipe> recipes = new ArrayList<>();
			for (Item container : SUPPORTED_CONTAINERS)
				for (Holder<Potion> potion : potions) {
					ItemStack from = PotionContents.createItemStack(container, potion);
					if (!brewing.hasMix(from, ingredient))
						continue;
					ItemStack to = brewing.mix(ingredient, from.copy());
					if (to.isEmpty() || !SUPPORTED_CONTAINERS.contains(to.getItem())
						|| ItemStack.isSameItemSameComponents(from, to))
						continue;
					recipes.add(createRecipe(item, PotionFluidHandler.getFluidFromPotionItem(from),
						PotionFluidHandler.getFluidFromPotionItem(to)));
				}
			if (!recipes.isEmpty())
				byItem.put(item, recipes);
		}
		return byItem;
	}

	private static MixingRecipe createRecipe(Item item, FluidStack from, FluidStack to) {
		FluidIngredient fluid = from.getComponentsPatch()
			.isEmpty() ? FluidIngredient.of(from.getFluid()) : DataComponentFluidIngredient.of(false, from);
		return new MixingRecipe(new ProcessingRecipeParams() {
			{
				ingredients.add(Ingredient.of(item));
				fluidIngredients.add(new SizedFluidIngredient(fluid, 1000));
				fluidResults.add(FluidStackTemplate.fromNonEmptyStack(to.copyWithAmount(1000)));
				requiredHeat = HeatCondition.HEATED;
			}
		});
	}

}
