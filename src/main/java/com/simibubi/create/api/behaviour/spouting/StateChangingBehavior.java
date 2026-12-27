package com.simibubi.create.api.behaviour.spouting;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;

import net.neoforged.neoforge.fluids.FluidStack;

public record StateChangingBehavior(int amount, Predicate<Fluid> fluidTest, Predicate<BlockState> canFill,
									UnaryOperator<BlockState> fillFunction) implements BlockSpoutingBehaviour {
	@Override
	public int fillBlock(Level level, BlockPos pos, SpoutBlockEntity spout, FluidStack availableFluid, boolean simulate) {
		if (availableFluid.getAmount() < this.amount || !this.fluidTest.test(availableFluid.getFluid()))
			return 0;

		BlockState state = level.getBlockState(pos);
		if (!this.canFill.test(state))
			return 0;

		if (!simulate) {
			BlockState newState = this.fillFunction.apply(state);
			level.setBlockAndUpdate(pos, newState);
		}

		return this.amount;
	}

	public static BlockSpoutingBehaviour setTo(int amount, Predicate<Fluid> fluidTest, Block block) {
		return setTo(amount, fluidTest, block.defaultBlockState());
	}

	public static BlockSpoutingBehaviour setTo(int amount, Predicate<Fluid> fluidTest, BlockState newState) {
		return new StateChangingBehavior(amount, fluidTest, state -> true, state -> newState);
	}

	public static BlockSpoutingBehaviour incrementingState(int amount, Predicate<Fluid> fluidTest, IntegerProperty property) {
		int max = property.getPossibleValues().stream().max(Integer::compareTo).orElseThrow();

		Predicate<BlockState> canFill = state -> state.hasProperty(property) && state.getValue(property) < max;
		UnaryOperator<BlockState> fillFunction = state -> state.setValue(property, state.getValue(property) + 1);

		return new StateChangingBehavior(amount, fluidTest, canFill, fillFunction);
	}
}
