package com.simibubi.create.content.kinetics.speedController;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction.Axis;

public class SpeedControllerVisual extends KineticBlockEntityVisual<SpeedControllerBlockEntity> {

	private final TransformedInstance bracket;

	public SpeedControllerVisual(VisualizationContext context, SpeedControllerBlockEntity blockEntity,
		float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		bracket = add(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.SPEED_CONTROLLER_BRACKET.flywheel()),
			pos.above());
		update(partialTick);
	}

	@Override
	public void update(float partialTick) {
		super.update(partialTick);
		if (blockEntity.hasBracket)
			place(bracket).translate(0, 1, 0)
				.rotateYCenteredDegrees(blockState.getValue(SpeedControllerBlock.HORIZONTAL_AXIS) == Axis.X ? 180 : 90);
		else
			bracket.setZeroTransform();
		bracket.setChanged();
	}

}
