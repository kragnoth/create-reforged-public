package com.simibubi.create.content.kinetics.transmission;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;

public class SplitShaftVisual extends KineticBlockEntityVisual<SplitShaftBlockEntity> {

	public SplitShaftVisual(VisualizationContext context, SplitShaftBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		for (Direction side : Iterate.directionsInAxis(rotationAxis()))
			spin(Models.partial(AllPartialModels.SHAFT_HALF.flywheel()), Direction.SOUTH, side, pos,
				shaft -> shaft.setup(blockEntity, blockEntity.getSpeed() * blockEntity.getRotationSpeedModifier(side)));
	}

}
