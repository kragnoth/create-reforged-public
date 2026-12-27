package com.simibubi.create.content.kinetics.drill;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;

public class DrillActorVisual extends ActorVisual {

	private final TransformedInstance drillHead;
	private final Direction facing;

	public DrillActorVisual(VisualizationContext visualizationContext, BlockGetter world, MovementContext context) {
		super(visualizationContext, world, context);
		facing = context.state.getValue(DrillBlock.FACING);
		drillHead = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.DRILL_HEAD.flywheel()))
			.createInstance();
	}

	@Override
	public void beginFrame() {
		float speed = context.contraption.stalled
			|| !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite()) ? context.getAnimationSpeed()
				: 0;
		float angle = AngleHelper.rad((AnimationTickHolder.getRenderTime() / 20 * speed) % 360);
		drillHead.setIdentityTransform()
			.translate(context.localPos)
			.center()
			.rotateY(AngleHelper.rad(AngleHelper.horizontalAngle(facing)))
			.rotateX(AngleHelper.rad(AngleHelper.verticalAngle(facing)))
			.rotateZ(angle)
			.uncenter()
			.setChanged();
	}

	@Override
	protected void _delete() {
		drillHead.delete();
	}
}
