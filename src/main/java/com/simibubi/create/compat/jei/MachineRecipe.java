package com.simibubi.create.compat.jei;

import java.util.List;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public record MachineRecipe(Identifier id, List<Ingredient> inputs, List<SlotDisplay> outputs) {
}
