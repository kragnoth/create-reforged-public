package com.simibubi.create.content.kinetics.saw;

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
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class SawActorVisual extends ActorVisual {

	private final TransformedInstance blade;
	private final TransformedInstance shaft;
	private final Direction facing;
	private Partial bladePartial;

	public SawActorVisual(VisualizationContext ctx, BlockGetter world, MovementContext context) {
		super(ctx, world, context);
		BlockState state = context.state;
		facing = state.getValue(SawBlock.FACING);
		bladePartial = bladePartial(false);
		blade = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(bladePartial.flywheel()))
			.createInstance();

		Direction.Axis shaftAxis = ((SawBlock) state.getBlock()).getRotationAxis(state);
		float shaftAngle = AngleHelper.rad(KineticBlockEntityRenderer.rotationOffset(state, shaftAxis, context.localPos));
		boolean horizontal = facing.getAxis()
			.isHorizontal();
		shaft = instancerProvider.instancer(InstanceTypes.TRANSFORMED,
				Models.partial((horizontal ? AllPartialModels.SHAFT_HALF : AllPartialModels.SHAFT).flywheel()))
			.createInstance();
		shaft.setIdentityTransform()
			.translate(context.localPos)
			.rotateCentered(shaftAngle, shaftAxis)
			.center();
		if (horizontal) {
			Direction to = facing.getOpposite();
			shaft.rotateY(AngleHelper.rad(AngleHelper.horizontalAngle(to)))
				.rotateX(AngleHelper.rad(AngleHelper.verticalAngle(to)));
		} else
			shaft.rotateTo(Direction.UP, Direction.get(Direction.AxisDirection.POSITIVE, shaftAxis));
		shaft.uncenter()
			.setChanged();
	}

	private Partial bladePartial(boolean animate) {
		if (SawBlock.isHorizontal(context.state))
			return animate ? AllPartialModels.SAW_BLADE_HORIZONTAL_ACTIVE : AllPartialModels.SAW_BLADE_HORIZONTAL_INACTIVE;
		return animate ? AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE : AllPartialModels.SAW_BLADE_VERTICAL_INACTIVE;
	}

	@Override
	public void beginFrame() {
		Vec3 facingVec = context.rotation.apply(Vec3.atLowerCornerOf(facing.getUnitVec3i()));
		Direction closest = Direction.getApproximateNearest(facingVec.x, facingVec.y, facingVec.z);
		boolean horizontal = closest.getAxis()
			.isHorizontal();
		boolean backwards = VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite());
		boolean moving = context.getAnimationSpeed() != 0;
		boolean animate = (context.contraption.stalled && horizontal) || (!context.contraption.stalled && !backwards && moving);
		Partial partial = bladePartial(animate);
		if (partial != bladePartial) {
			bladePartial = partial;
			instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()))
				.stealInstance(blade);
		}
		float zRot = !SawBlock.isHorizontal(context.state) && context.state.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE)
			? AngleHelper.rad(90) : 0;
		blade.setIdentityTransform()
			.translate(context.localPos)
			.center()
			.rotateY(AngleHelper.rad(AngleHelper.horizontalAngle(facing)))
			.rotateX(AngleHelper.rad(AngleHelper.verticalAngle(facing)))
			.rotateZ(zRot)
			.uncenter()
			.setChanged();
	}

	@Override
	protected void _delete() {
		blade.delete();
		shaft.delete();
	}
}
