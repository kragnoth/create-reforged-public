package com.simibubi.create.content.kinetics.simpleRelays;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public class LargeCogVisual extends KineticBlockEntityVisual<SimpleKineticBlockEntity> {

	public LargeCogVisual(VisualizationContext context, SimpleKineticBlockEntity be, float partialTick) {
		super(context, be, partialTick);
		Axis axis = rotationAxis();
		Direction to = Direction.get(AxisDirection.POSITIVE, axis);
		spin(Models.partial(AllPartialModels.SHAFTLESS_LARGE_COGWHEEL.flywheel()), Direction.UP, to, pos,
			cog -> cog.setup(be));
		spin(Models.partial(AllPartialModels.COGWHEEL_SHAFT.flywheel()), Direction.UP, to, pos,
			shaft -> shaft.setup(be)
				.setRotationOffset(SimpleKineticBlockEntityRenderer.getShaftAngleOffset(axis, pos)));
	}

}
