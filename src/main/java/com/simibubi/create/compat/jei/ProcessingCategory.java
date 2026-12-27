package com.simibubi.create.compat.jei;

import java.util.List;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import com.simibubi.create.compat.jei.animation.Machines.Machine;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
public class ProcessingCategory<R extends ProcessingRecipe<?, ?>> extends AbstractRecipeCategory<RecipeHolder<R>> {

	private static final int SLOT = 19;
	private static final int INPUT_COLUMNS = 3;
	private static final int OUTPUT_COLUMNS = 2;
	private static final int WIDTH = 120;

	private final int inputColumns;
	private final Machine<RecipeHolder<R>> machine;

	public ProcessingCategory(IRecipeHolderType<R> type, Component title, IDrawable icon, int maxInputs,
		int maxOutputs) {
		this(type, title, icon, maxInputs, maxOutputs, null);
	}

	public ProcessingCategory(IRecipeHolderType<R> type, Component title, IDrawable icon, int maxInputs,
		int maxOutputs, Machine<RecipeHolder<R>> machine) {
		super(type, title, icon, width(maxInputs),
			height(maxInputs, maxOutputs) + (machine == null ? 0 : machine.height()));
		this.machine = machine;
		this.inputColumns = Math.min(Math.max(maxInputs, 1), INPUT_COLUMNS);
	}

	public ProcessingCategory(IRecipeHolderType<R> type, Component title, IDrawable icon, int maxInputs) {
		this(type, title, icon, maxInputs, 4);
	}

	private static int width(int maxInputs) {
		int columns = Math.min(Math.max(maxInputs, 1), INPUT_COLUMNS);
		return Math.max(WIDTH, columns * SLOT + 46 + OUTPUT_COLUMNS * SLOT + 2);
	}

	private static int height(int maxInputs, int maxOutputs) {
		int inputRows = (Math.max(maxInputs, 1) + INPUT_COLUMNS - 1) / INPUT_COLUMNS;
		int outputRows = (Math.max(maxOutputs, 1) + OUTPUT_COLUMNS - 1) / OUTPUT_COLUMNS;
		return Math.max(40, Math.max(inputRows, outputRows) * SLOT + 4);
	}

	private int arrowX() {
		return inputColumns * SLOT + 6;
	}

	private int arrowY() {
		return (getHeight() + machineHeight()) / 2 - 8;
	}

	private int machineHeight() {
		return machine == null ? 0 : machine.height();
	}

	@Override
	public void draw(RecipeHolder<R> holder, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX,
		double mouseY) {
		AllGuiTextures.JEI_ARROW.render(graphics, inputColumns * SLOT + 2, arrowY() + 3);
		if (machine != null)
			machine.submit(graphics, getWidth() / 2, holder);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<R> holder, IFocusGroup focuses) {
		R recipe = holder.value();

		List<Ingredient> ingredients = recipe.getIngredients();
		List<SizedFluidIngredient> fluidIngredients = recipe.getFluidIngredients();
		int inputs = ingredients.size() + fluidIngredients.size();
		int inputRows = (Math.max(inputs, 1) + inputColumns - 1) / inputColumns;
		int inputTop = (getHeight() + machineHeight() - inputRows * SLOT) / 2 + 1;
		int slot = 0;
		for (int i = 0; i < ingredients.size(); i++, slot++) {
			IRecipeSlotBuilder input = builder.addInputSlot(1 + (slot % inputColumns) * SLOT,
					inputTop + (slot / inputColumns) * SLOT)
				.setStandardSlotBackground()
				.add(ingredients.get(i));
			decorateInput(i, input, recipe);
		}
		for (SizedFluidIngredient fluidIngredient : fluidIngredients) {
			IRecipeSlotBuilder input = builder.addInputSlot(1 + (slot % inputColumns) * SLOT,
					inputTop + (slot / inputColumns) * SLOT)
				.setStandardSlotBackground();
			addFluids(input, fluidIngredient);
			slot++;
		}

		List<ProcessingOutput> results = recipe.getRollableResults();
		List<FluidStack> fluidResults = recipe.getFluidResults();
		int outputs = results.size() + fluidResults.size();
		int outputRows = (Math.max(outputs, 1) + OUTPUT_COLUMNS - 1) / OUTPUT_COLUMNS;
		int outputTop = (getHeight() + machineHeight() - outputRows * SLOT) / 2 + 1;
		int outputX = inputColumns * SLOT + 46;
		slot = 0;
		for (ProcessingOutput output : results) {
			builder.addOutputSlot(outputX + (slot % OUTPUT_COLUMNS) * SLOT, outputTop + (slot / OUTPUT_COLUMNS) * SLOT)
				.setStandardSlotBackground()
				.add(output.getStack())
				.addRichTooltipCallback((view, tooltip) -> addChance(tooltip, output.getChance()));
			slot++;
		}
		for (FluidStack fluid : fluidResults) {
			builder.addOutputSlot(outputX + (slot % OUTPUT_COLUMNS) * SLOT, outputTop + (slot / OUTPUT_COLUMNS) * SLOT)
				.setStandardSlotBackground()
				.setFluidRenderer(fluid.getAmount(), false, 16, 16)
				.add(NeoForgeTypes.FLUID_STACK, fluid);
			slot++;
		}
	}

	static void addFluids(IRecipeSlotBuilder slot, SizedFluidIngredient fluidIngredient) {
		int amount = fluidIngredient.amount();
		slot.setFluidRenderer(amount, false, 16, 16);
		for (Holder<Fluid> fluid : fluidIngredient.ingredient()
			.fluids())
			slot.add(NeoForgeTypes.FLUID_STACK, fluidIngredient.ingredient() instanceof DataComponentFluidIngredient potion
				? new FluidStack(fluid, amount, potion.components()
					.asPatch()) : new FluidStack(fluid, amount));
	}

	protected void decorateInput(int index, IRecipeSlotBuilder slot, R recipe) {}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<R> holder, IFocusGroup focuses) {
		HeatCondition heat = holder.value()
			.getRequiredHeat();
		if (heat != HeatCondition.NONE)
			builder.addText(Component.translatable("create.recipe.heat_requirement." + heat.getSerializedName()), 56,
					10)
				.setPosition(arrowX() - 12, arrowY() + 18)
				.setColor(0xFF000000 | heat.getColor());
	}

	static void addChance(ITooltipBuilder tooltip, float chance) {
		if (chance >= 1)
			return;
		String percent = chance < 0.01f ? "<1" : String.valueOf(Math.round(chance * 100));
		tooltip.add(Component.translatable("create.recipe.processing.chance", percent)
			.withStyle(ChatFormatting.GOLD));
	}

}
