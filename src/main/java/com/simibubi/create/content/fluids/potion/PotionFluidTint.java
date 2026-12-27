package com.simibubi.create.content.fluids.potion;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

public class PotionFluidTint implements FluidTintSource {

	@Override
	public int color(FluidState state) {
		return -1;
	}

	@Override
	public int colorAsStack(FluidStack stack) {
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
			.getColor() | 0xFF000000;
	}

}
