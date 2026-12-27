package com.simibubi.create.compat.jei;

import java.util.List;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import com.simibubi.create.compat.jei.animation.Machines.Machine;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
public class MachineRecipeCategory extends AbstractRecipeCategory<MachineRecipe> {

	private static final int SLOT = 19;
	private static final int INPUT_COLUMNS = 3;

	private final int inputColumns;
	private final int outputColumns;
	private final Machine<MachineRecipe> machine;

	public MachineRecipeCategory(IRecipeType<MachineRecipe> type, Component title, IDrawable icon, int maxInputs,
		int outputColumns, int maxOutputs, Machine<MachineRecipe> machine) {
		super(type, title, icon, Math.max(110, (Math.min(maxInputs, INPUT_COLUMNS) + outputColumns) * SLOT + 48),
			Math.max(24, Math.max(rows(maxInputs, INPUT_COLUMNS), rows(maxOutputs, outputColumns)) * SLOT + 4) + (machine == null ? 0 : machine.height()));
		this.machine = machine;
		this.inputColumns = Math.min(maxInputs, INPUT_COLUMNS);
		this.outputColumns = outputColumns;
	}

	private static int rows(int slots, int columns) {
		return (Math.max(slots, 1) + columns - 1) / columns;
	}

	private int top(int slots, int columns) {
		return (getHeight() + machineHeight() - rows(slots, columns) * SLOT) / 2 + 1;
	}

	private int machineHeight() {
		return machine == null ? 0 : machine.height();
	}

	@Override
	public void draw(MachineRecipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX,
		double mouseY) {
		AllGuiTextures.JEI_ARROW.render(graphics, inputColumns * SLOT + 2, (getHeight() + machineHeight()) / 2 - 5);
		if (machine != null)
			machine.submit(graphics, getWidth() / 2, recipe);
	}

	@Override
	public Identifier getIdentifier(MachineRecipe recipe) {
		return recipe.id();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, MachineRecipe recipe, IFocusGroup focuses) {
		List<Ingredient> inputs = recipe.inputs();
		int inputTop = top(inputs.size(), inputColumns);
		for (int i = 0; i < inputs.size(); i++)
			builder.addInputSlot(1 + (i % inputColumns) * SLOT, inputTop + (i / inputColumns) * SLOT)
				.setStandardSlotBackground()
				.add(inputs.get(i));

		List<SlotDisplay> outputs = recipe.outputs();
		int outputLeft = inputColumns * SLOT + 46;
		int outputTop = top(outputs.size(), outputColumns);
		for (int i = 0; i < outputs.size(); i++)
			builder.addOutputSlot(outputLeft + (i % outputColumns) * SLOT, outputTop + (i / outputColumns) * SLOT)
				.setStandardSlotBackground()
				.add(outputs.get(i));
	}

}
