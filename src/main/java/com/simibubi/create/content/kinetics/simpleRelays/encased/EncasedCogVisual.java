package com.simibubi.create.content.kinetics.simpleRelays.encased;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntityRenderer;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public class EncasedCogVisual extends KineticBlockEntityVisual<SimpleKineticBlockEntity> {

	public static EncasedCogVisual small(VisualizationContext context, SimpleKineticBlockEntity be, float partialTick) {
		return new EncasedCogVisual(context, be, partialTick, false);
	}

	public static EncasedCogVisual large(VisualizationContext context, SimpleKineticBlockEntity be, float partialTick) {
		return new EncasedCogVisual(context, be, partialTick, true);
	}

	private EncasedCogVisual(VisualizationContext context, SimpleKineticBlockEntity be, float partialTick,
		boolean large) {
		super(context, be, partialTick);
		Axis axis = rotationAxis();
		Direction along = Direction.get(AxisDirection.POSITIVE, axis);
		spin(Models.partial(large ? AllPartialModels.SHAFTLESS_LARGE_COGWHEEL.flywheel()
			: AllPartialModels.SHAFTLESS_COGWHEEL.flywheel()), Direction.UP, along, pos, cog -> cog.setup(be));

		if (!(blockState.getBlock() instanceof IRotate rotate))
			return;
		for (Direction side : Iterate.directionsInAxis(axis))
			if (rotate.hasShaftTowards(level, pos, blockState, side))
				spin(Models.partial(AllPartialModels.SHAFT_HALF.flywheel()), Direction.SOUTH, side, pos, shaft -> {
					shaft.setup(be);
					if (large)
						shaft.setRotationOffset(SimpleKineticBlockEntityRenderer.getShaftAngleOffset(axis, pos));
				});
	}

}
