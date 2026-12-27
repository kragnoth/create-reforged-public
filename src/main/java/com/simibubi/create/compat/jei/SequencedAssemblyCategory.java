package com.simibubi.create.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.animation.Machines;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class SequencedAssemblyCategory extends AbstractRecipeCategory<RecipeHolder<SequencedAssemblyRecipe>> {

	public static final int WIDTH = 180;
	public static final int HEIGHT = 115;
	private static final int STEP = 25;
	private static final int MARGIN = 3;
	private static final String[] ROMANS = { "I", "II", "III", "IV", "V", "VI", "-" };

	private static final IDrawable CHANCE_SLOT = new IDrawable() {
		@Override
		public int getWidth() {
			return AllGuiTextures.JEI_CHANCE_SLOT.getWidth();
		}

		@Override
		public int getHeight() {
			return AllGuiTextures.JEI_CHANCE_SLOT.getHeight();
		}

		@Override
		public void draw(GuiGraphicsExtractor graphics, int x, int y) {
			AllGuiTextures.JEI_CHANCE_SLOT.render(graphics, x, y);
		}
	};

	public SequencedAssemblyCategory(IRecipeHolderType<SequencedAssemblyRecipe> type, IDrawable icon) {
		super(type, Component.translatable("create.recipe.sequenced_assembly"), icon, WIDTH, HEIGHT);
	}

	private static float chance(SequencedAssemblyRecipe recipe) {
		float total = 0;
		for (ProcessingOutput output : recipe.resultPool)
			total += output.getChance();
		return total == 0 ? 1 : recipe.resultPool.getFirst()
			.getChance() / total;
	}

	private static int xOffset(SequencedAssemblyRecipe recipe) {
		return chance(recipe) == 1 ? 0 : -7;
	}

	private static int stepsLeft(SequencedAssemblyRecipe recipe) {
		int width = recipe.getSequence()
			.size() * (STEP + MARGIN) - MARGIN;
		return width / -2 + WIDTH / 2;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SequencedAssemblyRecipe> holder,
		IFocusGroup focuses) {
		SequencedAssemblyRecipe recipe = holder.value();
		int xOffset = xOffset(recipe);
		float chance = chance(recipe);

		builder.addInputSlot(27 + xOffset, 91)
			.setStandardSlotBackground()
			.add(recipe.getIngredient());
		IRecipeSlotBuilder result = builder.addOutputSlot(132 + xOffset, 91)
			.add(recipe.resultPool.getFirst()
				.getStack())
			.addRichTooltipCallback((view, tooltip) -> ProcessingCategory.addChance(tooltip, chance));
		if (chance == 1)
			result.setStandardSlotBackground();
		else
			result.setBackground(CHANCE_SLOT, -1, -1);

		int x = stepsLeft(recipe);
		for (SequencedRecipe<?> sequenced : recipe.getSequence()) {
			ProcessingRecipe<?, ?> step = sequenced.getRecipe();
			if (step instanceof DeployerApplicationRecipe deploying) {
				IRecipeSlotBuilder slot = builder.addInputSlot(x + 4, 15)
					.setStandardSlotBackground()
					.add(deploying.getRequiredHeldItem());
				if (deploying.shouldKeepHeldItem())
					slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(
						Component.translatable("create.recipe.deploying.not_consumed")
							.withStyle(ChatFormatting.GOLD)));
			} else if (step instanceof FillingRecipe) {
				SizedFluidIngredient fluid = step.getFluidIngredients()
					.getFirst();
				IRecipeSlotBuilder slot = builder.addInputSlot(x + 4, 15)
					.setStandardSlotBackground();
				ProcessingCategory.addFluids(slot, fluid);
			}
			x += STEP + MARGIN;
		}
	}

	@Override
	public void draw(RecipeHolder<SequencedAssemblyRecipe> holder, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
		double mouseX, double mouseY) {
		SequencedAssemblyRecipe recipe = holder.value();
		Font font = Minecraft.getInstance().font;
		int xOffset = xOffset(recipe);

		AllGuiTextures.JEI_LONG_ARROW.render(graphics, 52 + xOffset, 79);
		if (chance(recipe) != 1) {
			AllGuiTextures.JEI_CHANCE_SLOT.render(graphics, 150 + xOffset, 75);
			Component question = Component.literal("?")
				.withStyle(ChatFormatting.BOLD);
			graphics.text(font, question, font.width(question) / -2 + 8 + 150 + xOffset, 80, 0xFFEFEFEF);
		}
		if (recipe.getLoops() > 1) {
			AllIcons.I_SEQ_REPEAT.render(graphics, 65 + xOffset, 84);
			graphics.text(font, "x" + recipe.getLoops(), 81 + xOffset, 89, 0xFF888888, false);
		}

		int x = stepsLeft(recipe);
		List<SequencedRecipe<?>> sequence = recipe.getSequence();
		for (int i = 0; i < sequence.size(); i++) {
			String roman = ROMANS[Math.min(i, 6)];
			graphics.text(font, roman, x + STEP / 2 - font.width(roman) / 2, 2, 0xFF888888, false);
			ProcessingRecipe<?, ?> step = sequence.get(i)
				.getRecipe();
			if (step instanceof PressingRecipe)
				Machines.stepPress(graphics, x, i);
			else if (step instanceof DeployerApplicationRecipe)
				Machines.stepDeployer(graphics, x, i);
			else if (step instanceof CuttingRecipe)
				Machines.stepSaw(graphics, x);
			else if (step instanceof FillingRecipe)
				Machines.stepSpout(graphics, x, i, step.getFluidIngredients()
					.getFirst()
					.ingredient()
					.fluids()
					.stream()
					.findFirst()
					.map(f -> new FluidStack(f, 1000))
					.orElse(FluidStack.EMPTY));
			x += STEP + MARGIN;
		}
	}

	@Override
	public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<SequencedAssemblyRecipe> holder, IRecipeSlotsView slots,
		double mouseX, double mouseY) {
		SequencedAssemblyRecipe recipe = holder.value();
		int xOffset = xOffset(recipe);
		float chance = chance(recipe);

		if (chance != 1 && inside(mouseX, mouseY, 150 + xOffset, 75, 18, 18)) {
			tooltip.add(Component.translatable("create.recipe.assembly.junk"));
			ProcessingCategory.addChance(tooltip, 1 - chance);
			return;
		}
		if (recipe.getLoops() > 1 && inside(mouseX, mouseY, 55 + xOffset, 84, 65, 24)) {
			tooltip.add(Component.translatable("create.recipe.assembly.repeat", recipe.getLoops()));
			return;
		}
		int x = stepsLeft(recipe);
		List<SequencedRecipe<?>> sequence = recipe.getSequence();
		for (int i = 0; i < sequence.size(); i++, x += STEP + MARGIN) {
			if (!inside(mouseX, mouseY, x, 0, STEP, 84) || inside(mouseX, mouseY, x + 3, 14, 18, 18)
				&& (sequence.get(i).getRecipe() instanceof DeployerApplicationRecipe
					|| sequence.get(i).getRecipe() instanceof FillingRecipe))
				continue;
			tooltip.add(Component.translatable("create.recipe.assembly.step", i + 1));
			tooltip.add(sequence.get(i)
				.getAsAssemblyRecipe()
				.getDescriptionForAssembly()
				.plainCopy()
				.withStyle(ChatFormatting.DARK_GREEN));
		}
	}

	private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

}
