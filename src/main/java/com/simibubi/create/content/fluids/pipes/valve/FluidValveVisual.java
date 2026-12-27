package com.simibubi.create.content.fluids.pipes.valve;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class FluidValveVisual extends KineticBlockEntityVisual<FluidValveBlockEntity> implements AnimatedVisual {

	private final TransformedInstance pointer;

	public FluidValveVisual(VisualizationContext context, FluidValveBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		pointer = part(AllPartialModels.FLUID_VALVE_POINTER);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float open = blockEntity.pointer.getValue(partialTick);
		if (!changed(open))
			return;
		Direction facing = blockState.getValue(FluidValveBlock.FACING);
		Axis pipeAxis = FluidValveBlock.getPipeAxis(blockState);
		int offset = pipeAxis.isHorizontal() && rotationAxis() == Axis.X || pipeAxis.isVertical() ? 90 : 0;
		place(pointer).center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.rotateYDegrees(offset + Mth.lerp(open, 0, -90))
			.uncenter()
			.setChanged();
	}

}
