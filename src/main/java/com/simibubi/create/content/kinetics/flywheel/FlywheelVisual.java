package com.simibubi.create.content.kinetics.flywheel;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;

public class FlywheelVisual extends KineticBlockEntityVisual<FlywheelBlockEntity> implements AnimatedVisual {

	private final TransformedInstance wheel;

	public FlywheelVisual(VisualizationContext context, FlywheelBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		wheel = add(InstanceTypes.TRANSFORMED, RotatingVisual.blockModel(blockState), pos);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = blockEntity.angle + blockEntity.visualSpeed.getValue(partialTick) * 3 / 10f * partialTick;
		if (!changed(angle))
			return;
		place(wheel).rotateCentered(AngleHelper.rad(angle), Direction.get(AxisDirection.POSITIVE, rotationAxis()))
			.setChanged();
	}

	@Override
	protected float reach() {
		return 2;
	}

}
