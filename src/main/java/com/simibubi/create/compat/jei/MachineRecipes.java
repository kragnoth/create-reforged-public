package com.simibubi.create.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipeParams;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.foundation.recipe.CreateRecipeAccess;
import com.simibubi.create.infrastructure.config.AllConfigs;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

class MachineRecipes {

	private static final int BLOCK_CUTTING_SLOTS = 15;


	static List<MachineRecipe> fanSmoking() {
		List<MachineRecipe> list = new ArrayList<>();
		for (RecipeHolder<? extends AbstractCookingRecipe> holder : CreateRecipeAccess.clientByType(RecipeType.SMOKING))
			if (automatable(holder))
				list.add(cooking(holder));
		return list;
	}

	static List<MachineRecipe> fanBlasting() {
		Collection<RecipeHolder<net.minecraft.world.item.crafting.BlastingRecipe>> blasting =
			CreateRecipeAccess.clientByType(RecipeType.BLASTING);
		Set<Conversion> smoked = conversions(CreateRecipeAccess.clientByType(RecipeType.SMOKING));
		Set<Conversion> blasted = conversions(blasting);
		List<MachineRecipe> list = new ArrayList<>();
		for (RecipeHolder<? extends AbstractCookingRecipe> holder : CreateRecipeAccess.clientByType(RecipeType.SMELTING))
			if (automatable(holder) && !contains(blasted, holder) && !contains(smoked, holder))
				list.add(cooking(holder));
		for (RecipeHolder<? extends AbstractCookingRecipe> holder : blasting)
			if (automatable(holder) && !contains(smoked, holder))
				list.add(cooking(holder));
		return list;
	}

	private record Conversion(Item from, Item to) {
	}

	private static Set<Conversion> conversions(Collection<? extends RecipeHolder<? extends AbstractCookingRecipe>> recipes) {
		Set<Conversion> set = new HashSet<>();
		for (RecipeHolder<? extends AbstractCookingRecipe> holder : recipes) {
			Item to = result(holder.value()).getItem();
			holder.value()
				.input()
				.items()
				.forEach(from -> set.add(new Conversion(from.value(), to)));
		}
		return set;
	}

	private static boolean contains(Set<Conversion> set, RecipeHolder<? extends AbstractCookingRecipe> holder) {
		Item to = result(holder.value()).getItem();
		return holder.value()
			.input()
			.items()
			.findFirst()
			.map(from -> set.contains(new Conversion(from.value(), to)))
			.orElse(false);
	}

	private static ItemStack result(AbstractCookingRecipe recipe) {
		return recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY));
	}

	private static MachineRecipe cooking(RecipeHolder<? extends AbstractCookingRecipe> holder) {
		return new MachineRecipe(holder.id()
			.identifier(),
			List.of(holder.value()
				.input()),
			outputs(holder.value()));
	}


	static List<MachineRecipe> blockCutting() {
		if (!AllConfigs.allowStonecuttingOnSaw())
			return List.of();
		Map<Ingredient, List<SlotDisplay>> results = new LinkedHashMap<>();
		Map<Ingredient, Identifier> ids = new LinkedHashMap<>();
		for (RecipeHolder<StonecutterRecipe> holder : CreateRecipeAccess.clientByType(RecipeType.STONECUTTING)) {
			if (!automatable(holder))
				continue;
			Ingredient input = holder.value()
				.input();
			results.computeIfAbsent(input, $ -> new ArrayList<>())
				.add(holder.value()
					.resultDisplay());
			ids.putIfAbsent(input, holder.id()
				.identifier());
		}
		List<MachineRecipe> list = new ArrayList<>();
		results.forEach((input, all) -> {
			List<SlotDisplay> slots = new ArrayList<>();
			for (int i = 0; i < Math.min(all.size(), BLOCK_CUTTING_SLOTS); i++) {
				List<SlotDisplay> cycling = new ArrayList<>();
				for (int j = i; j < all.size(); j += BLOCK_CUTTING_SLOTS)
					cycling.add(all.get(j));
				slots.add(cycling.size() == 1 ? cycling.getFirst() : new SlotDisplay.Composite(cycling));
			}
			list.add(new MachineRecipe(ids.get(input), List.of(input), slots));
		});
		return list;
	}


	static List<MachineRecipe> automaticShapeless() {
		if (!AllConfigs.ALLOW_SHAPELESS_IN_MIXER.get())
			return List.of();
		return crafting(r -> !(r instanceof ShapedRecipe) && BasinRecipe.ingredientsOf(r)
			.size() > 1 && !MechanicalMixerBlockEntity.canCompress(r));
	}

	static List<MachineRecipe> automaticPacking() {
		return crafting(MechanicalMixerBlockEntity::canCompress);
	}

	private static List<MachineRecipe> crafting(Predicate<Recipe<?>> filter) {
		List<MachineRecipe> list = new ArrayList<>();
		for (RecipeHolder<CraftingRecipe> holder : CreateRecipeAccess.clientByType(RecipeType.CRAFTING)) {
			if (!automatable(holder) || !filter.test(holder.value()))
				continue;
			List<SlotDisplay> outputs = outputs(holder.value());
			if (!outputs.isEmpty())
				list.add(new MachineRecipe(holder.id()
					.identifier(), BasinRecipe.ingredientsOf(holder.value()), outputs));
		}
		return list;
	}


	static RecipeHolder<DeployerApplicationRecipe> asDeploying(RecipeHolder<ManualApplicationRecipe> holder) {
		return new RecipeHolder<>(key(holder.id()
			.identifier()
			.withSuffix("_using_deployer")), new DeployerApplicationRecipe(
				holder.value()
					.getParams()));
	}

	static List<RecipeHolder<ManualApplicationRecipe>> logStripping() {
		List<RecipeHolder<ManualApplicationRecipe>> list = new ArrayList<>();
		if (!AllConfigs.DISPLAY_LOG_STRIPPING_RECIPES.get())
			return list;
		Ingredient axes = Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(ItemTags.AXES));
		for (Holder<Item> log : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.LOGS)) {
			if (!(log.value() instanceof BlockItem blockItem))
				continue;
			BlockState stripped = AxeItem.getAxeStrippingState(blockItem.getBlock()
				.defaultBlockState());
			if (stripped == null)
				continue;
			Item result = stripped.getBlock()
				.asItem();
			list.add(new RecipeHolder<>(key(BuiltInRegistries.ITEM.getKey(result)
				.withSuffix("_via_vanilla_stripping")),
				new ManualApplicationRecipe(ItemApplicationRecipeParams.of(Ingredient.of(log.value()), axes,
					List.of(new ProcessingOutput(new ItemStack(result), 1))))));
		}
		return list;
	}


	static List<RecipeHolder<FillingRecipe>> filling(IIngredientManager ingredients) {
		List<RecipeHolder<FillingRecipe>> list = new ArrayList<>();
		Level level = Minecraft.getInstance().level;
		List<FluidStack> fluids = ingredients.getAllIngredients(NeoForgeTypes.FLUID_STACK)
			.stream()
			.filter(FluidStack::isComponentsPatchEmpty)
			.map(fluid -> fluid.copyWithAmount(1000))
			.toList();
		for (ItemStack stack : ingredients.getAllIngredients(VanillaTypes.ITEM_STACK)) {
			if (!stack.isComponentsPatchEmpty() || !GenericItemFilling.canItemBeFilled(level, stack))
				continue;
			for (FluidStack fluid : fluids) {
				int amount = GenericItemFilling.getRequiredAmountForItem(level, stack, fluid);
				if (amount <= 0 || amount > fluid.getAmount())
					continue;
				ItemStack filled =
					GenericItemFilling.fillItem(level, amount, stack.copyWithCount(1), fluid.copyWithAmount(amount));
				if (filled.isEmpty() || ItemStack.isSameItemSameComponents(filled, stack))
					continue;
				list.add(new RecipeHolder<>(fluidKey("fill_", stack, "_with_", fluid),
					new FillingRecipe(ProcessingRecipeParams.of(List.of(Ingredient.of(stack.getItem())),
						List.of(SizedFluidIngredient.of(fluid.getFluid(), amount)), List.of(filled), List.of()))));
			}
		}
		return list;
	}

	static List<RecipeHolder<EmptyingRecipe>> emptying(IIngredientManager ingredients) {
		List<RecipeHolder<EmptyingRecipe>> list = new ArrayList<>();
		Level level = Minecraft.getInstance().level;
		for (ItemStack stack : ingredients.getAllIngredients(VanillaTypes.ITEM_STACK)) {
			if (!stack.isComponentsPatchEmpty() || GenericItemEmptying.findRecipe(level, stack)
				.isPresent())
				continue;
			var emptied = GenericItemEmptying.emptyItem(level, stack.copyWithCount(1), true);
			FluidStack fluid = emptied.getFirst();
			ItemStack container = emptied.getSecond();
			if (fluid.isEmpty() || container.isEmpty())
				continue;
			list.add(new RecipeHolder<>(fluidKey("empty_", stack, "_of_", fluid),
				new EmptyingRecipe(ProcessingRecipeParams.of(List.of(Ingredient.of(stack.getItem())), List.of(),
					List.of(container), List.of(fluid)))));
		}
		return list;
	}


	static List<MachineRecipe> mysteryConversions() {
		return List.of(new MachineRecipe(Create.asResource("conversion_0"),
			List.of(Ingredient.of(AllItems.EMPTY_BLAZE_BURNER.get())), List.of(new SlotDisplay.ItemSlotDisplay(
				AllItems.BLAZE_BURNER.get()))),
			new MachineRecipe(Create.asResource("conversion_1"), List.of(Ingredient.of(AllItems.PECULIAR_BELL.get())),
				List.of(new SlotDisplay.ItemSlotDisplay(AllItems.HAUNTED_BELL.get()))));
	}


	private static boolean automatable(RecipeHolder<?> holder) {
		return !MechanicalMixerBlockEntity.shouldIgnoreInAutomation(holder);
	}

	private static List<SlotDisplay> outputs(Recipe<?> recipe) {
		List<RecipeDisplay> displays = recipe.display();
		return displays.isEmpty() ? List.of()
			: List.of(displays.getFirst()
				.result());
	}

	private static ResourceKey<Recipe<?>> fluidKey(String prefix, ItemStack stack, String infix, FluidStack fluid) {
		Identifier item = BuiltInRegistries.ITEM.getKey(stack.getItem());
		Identifier fluidName = BuiltInRegistries.FLUID.getKey(fluid.getFluid());
		return key(Create.asResource(prefix + item.getNamespace() + "_" + item.getPath() + infix + fluidName.getNamespace()
			+ "_" + fluidName.getPath()));
	}

	private static ResourceKey<Recipe<?>> key(Identifier id) {
		return ResourceKey.create(Registries.RECIPE, id);
	}

	private MachineRecipes() {}

}
