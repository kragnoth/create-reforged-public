package com.simibubi.create.foundation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public interface ProperWaterloggedBlock extends SimpleWaterloggedBlock {

	BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	default FluidState fluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
	}

	default void updateWater(LevelReader level, ScheduledTickAccess ticks, BlockState state, BlockPos pos) {
		if (state.getValue(WATERLOGGED))
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}

	default BlockState withWater(BlockState placementState, BlockPlaceContext ctx) {
		return withWater(ctx.getLevel(), placementState, ctx.getClickedPos());
	}

	static BlockState withWater(BlockGetter level, BlockState placementState, BlockPos pos) {
		if (placementState == null)
			return null;
		if (!placementState.hasProperty(WATERLOGGED))
			return placementState;
		FluidState ifluidstate = level.getFluidState(pos);
		return placementState.setValue(WATERLOGGED, ifluidstate.getType() == Fluids.WATER);
	}

}
