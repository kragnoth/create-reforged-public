package com.simibubi.create.content.contraptions.actors.roller;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.world.phys.Vec3;

public class RollerActorVisual extends ActorVisual {

	private final TransformedInstance wheel;
	private final TransformedInstance frame;
	private final Direction facing;

	public RollerActorVisual(VisualizationContext ctx, BlockGetter world, MovementContext context) {
		super(ctx, world, context);
		facing = context.state.getValue(RollerBlock.FACING);
		wheel = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.ROLLER_WHEEL.flywheel()))
			.createInstance();
		frame = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.ROLLER_FRAME.flywheel()))
			.createInstance();
		frame.setIdentityTransform()
			.translate(context.localPos)
			.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing) + 180), Direction.UP)
			.setChanged();
	}

	@Override
	public void beginFrame() {
		org.joml.Vector3f drop = contraptionNormal.transformTranspose(new org.joml.Vector3f(0, -.25f, 0));
		float speed = !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
			? context.getAnimationSpeed()
			: -context.getAnimationSpeed();
		if (context.contraption.stalled)
			speed = 0;
		float angle = RollerRenderer.wheelAngle(context.world, speed);
		wheel.setIdentityTransform()
			.translate(drop)
			.translate(context.localPos)
			.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(17 / 16f))
			.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing)), Direction.UP)
			.rotate(AngleHelper.rad(angle), Direction.WEST)
			.translate(0, -.5f, .5f)
			.rotateYDegrees(90)
			.setChanged();
	}

	@Override
	protected void _delete() {
		wheel.delete();
		frame.delete();
	}
}
