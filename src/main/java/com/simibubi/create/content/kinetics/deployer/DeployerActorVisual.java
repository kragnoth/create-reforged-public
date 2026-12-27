package com.simibubi.create.content.kinetics.deployer;

import static com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

import java.util.Locale;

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
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity.Mode;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DeployerActorVisual extends ActorVisual {

	private final TransformedInstance shaft;
	private final TransformedInstance pole;
	private final TransformedInstance hand;
	private Partial handPose;

	public DeployerActorVisual(VisualizationContext ctx, BlockGetter world, MovementContext context) {
		super(ctx, world, context);
		shaft = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.SHAFT.flywheel()))
			.createInstance();
		pole = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.DEPLOYER_POLE.flywheel()))
			.createInstance();
		handPose = handPose();
		hand = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(handPose.flywheel()))
			.createInstance();
	}

	private Partial handPose() {
		Mode mode = Mode.PUNCH;
		if (context.blockEntityData != null) {
			try {
				mode = Mode.valueOf(context.blockEntityData.getStringOr("Mode", "")
					.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				mode = Mode.values()[0];
			}
		}
		return mode == Mode.PUNCH ? AllPartialModels.DEPLOYER_HAND_PUNCHING : AllPartialModels.DEPLOYER_HAND_POINTING;
	}

	@Override
	public void beginFrame() {
		BlockState blockState = context.state;
		Direction facing = blockState.getValue(FACING);
		Partial pose = handPose();
		if (pose != handPose) {
			handPose = pose;
			instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(pose.flywheel()))
				.stealInstance(hand);
		}

		float speed = context.contraption.stalled ? 0 : context.getAnimationSpeed();
		double factor;
		if (context.contraption.stalled || context.position == null || context.data.contains("StationaryTimer")) {
			factor = Mth.sin(AnimationTickHolder.getRenderTime() * .5f) * .25f + .25f;
		} else {
			Vec3 center = VecHelper.getCenterOf(BlockPos.containing(context.position));
			double distance = context.position.distanceTo(center);
			double nextDistance = context.position.add(context.motion)
				.distanceTo(center);
			factor = .5f - Mth.clamp(Mth.lerp(AnimationTickHolder.getPartialTicks(), distance, nextDistance), 0, 1);
		}
		Vec3 offset = context.disabled ? Vec3.ZERO
			: Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(factor);

		Direction.Axis axis = Direction.Axis.Y;
		if (blockState.getBlock() instanceof IRotate def)
			axis = def.getRotationAxis(blockState);
		float time = AnimationTickHolder.getRenderTime(context.world) / 20;
		float angle = AngleHelper.rad((time * speed) % 360);
		float yRot = axis == Direction.Axis.Z ? AngleHelper.rad(90) : 0;
		float zRot = axis.isHorizontal() ? AngleHelper.rad(90) : 0;
		float upAngle = AngleHelper.rad(AngleHelper.horizontalAngle(facing));
		float eastAngle = AngleHelper.rad(facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0);
		boolean axisAlongFirst = blockState.getValue(AXIS_ALONG_FIRST_COORDINATE);
		float southAngle = AngleHelper.rad((axisAlongFirst ^ facing.getAxis() == Direction.Axis.Z) ? 90 : 0);

		shaft.setIdentityTransform()
			.translate(context.localPos)
			.center()
			.rotateY(yRot)
			.rotateZ(zRot)
			.uncenter()
			.rotateCentered(angle, Direction.UP)
			.setChanged();
		pole.setIdentityTransform()
			.translate(context.localPos)
			.translate(offset)
			.rotateCentered(upAngle, Direction.UP)
			.rotateCentered(eastAngle, Direction.EAST)
			.rotateCentered(southAngle, Direction.SOUTH)
			.setChanged();
		hand.setIdentityTransform()
			.translate(context.localPos)
			.translate(offset)
			.rotateCentered(upAngle, Direction.UP)
			.rotateCentered(eastAngle, Direction.EAST)
			.setChanged();
	}

	@Override
	protected void _delete() {
		shaft.delete();
		pole.delete();
		hand.delete();
	}
}
