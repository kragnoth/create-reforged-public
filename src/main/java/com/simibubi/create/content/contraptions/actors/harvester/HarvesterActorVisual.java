package com.simibubi.create.content.contraptions.actors.harvester;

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

public class HarvesterActorVisual extends ActorVisual {

	private final TransformedInstance harvester;
	private final Direction facing;

	public HarvesterActorVisual(VisualizationContext visualizationContext, BlockGetter world, MovementContext context) {
		super(visualizationContext, world, context);
		facing = context.state.getValue(HarvesterBlock.FACING);
		harvester = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.HARVESTER_BLADE.flywheel()))
			.createInstance();
	}

	@Override
	public void beginFrame() {
		float speed = !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
			? context.getAnimationSpeed()
			: 0;
		if (context.contraption.stalled)
			speed = 0;
		float angle = (AnimationTickHolder.getRenderTime() / 20 * speed) % 360;
		harvester.setIdentityTransform()
			.translate(context.localPos)
			.center()
			.rotateY(AngleHelper.rad(AngleHelper.horizontalAngle(facing)))
			.uncenter();
		if (angle != 0)
			harvester.translate(0, 0.375f, 0.5625f)
				.rotate(AngleHelper.rad(angle), Direction.WEST)
				.translate(0, -0.375f, -0.5625f);
		harvester.setChanged();
	}

	@Override
	protected void _delete() {
		harvester.delete();
	}
}
