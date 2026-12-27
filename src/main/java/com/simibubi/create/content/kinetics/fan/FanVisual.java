package com.simibubi.create.content.kinetics.fan;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class FanVisual extends KineticBlockEntityVisual<EncasedFanBlockEntity> {

	public FanVisual(VisualizationContext context, EncasedFanBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		Direction front = blockState.getValue(EncasedFanBlock.FACING);
		Direction back = front.getOpposite();
		spin(Models.partial(AllPartialModels.SHAFT_HALF.flywheel()), Direction.SOUTH, back, pos.relative(back),
			shaft -> shaft.setup(blockEntity));
		spin(Models.partial(AllPartialModels.ENCASED_FAN_INNER.flywheel()), Direction.SOUTH, back, pos.relative(front),
			fan -> fan.setup(blockEntity, getFanSpeed()));
	}

	private float getFanSpeed() {
		float speed = blockEntity.getSpeed() * 5;
		return speed == 0 ? 0 : Math.signum(speed) * Mth.clamp(Math.abs(speed), 80, 64 * 20);
	}

}
