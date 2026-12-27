package com.simibubi.create.content.fluids.pipes;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

public interface IAxisPipe {

	static @Nullable Axis getAxisOf(BlockState state) {
		if (state.getBlock() instanceof IAxisPipe axisPipe)
			return axisPipe.getAxis(state);
		return null;
	}

	Axis getAxis(BlockState state);

}
