package com.simibubi.create.content.kinetics.mixer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;

public class MixerVisual extends KineticBlockEntityVisual<MechanicalMixerBlockEntity> implements AnimatedVisual {

	private final TransformedInstance pole;
	private final RotatingInstance head;

	public MixerVisual(VisualizationContext context, MechanicalMixerBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		spin(Models.partial(AllPartialModels.SHAFTLESS_COGWHEEL.flywheel()), Direction.UP, Direction.UP, pos,
			cog -> cog.setup(blockEntity));
		pole = part(AllPartialModels.MECHANICAL_MIXER_POLE);
		head = add(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.MECHANICAL_MIXER_HEAD.flywheel()), pos);
		head.setRotationAxis(Direction.Axis.Y);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float drop = blockEntity.getRenderedHeadOffset(partialTick);
		float speed = blockEntity.getRenderedHeadRotationSpeed(partialTick);
		if (!changed(drop, speed))
			return;
		place(pole).translate(0, -drop, 0)
			.setChanged();
		head.setPosition(getVisualPosition())
			.nudge(0, -drop, 0)
			.setRotationalSpeed(speed * 2 * RotatingInstance.SPEED_MULTIPLIER)
			.setChanged();
	}

	@Override
	protected float reach() {
		return 2.5f;
	}

}
