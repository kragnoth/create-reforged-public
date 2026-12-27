package com.simibubi.create.content.kinetics.crank;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;

public class HandCrankVisual extends KineticBlockEntityVisual<HandCrankBlockEntity> implements AnimatedVisual {

	private final boolean valve;
	private final Direction facing;
	private final TransformedInstance handle;

	public HandCrankVisual(VisualizationContext context, HandCrankBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		valve = blockEntity instanceof ValveHandleBlockEntity;
		facing = blockState.getValue(HandCrankBlock.FACING);
		if (blockEntity.shouldRenderShaft())
			spin(RotatingVisual.blockModel(blockState), Direction.UP, Direction.UP, pos, shaft -> shaft.setup(blockEntity));
		handle = valve ? add(InstanceTypes.TRANSFORMED, RotatingVisual.blockModel(blockState), pos)
			: part(AllPartialModels.HAND_CRANK_HANDLE);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = AngleHelper.rad(blockEntity.getIndependentAngle(partialTick));
		if (!changed(angle))
			return;
		place(handle).rotateCentered(angle, Direction.get(AxisDirection.POSITIVE, facing.getAxis()));
		if (!valve)
			face(handle, facing.getOpposite());
		handle.setChanged();
	}

}
