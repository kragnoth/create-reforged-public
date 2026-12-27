package com.simibubi.create.content.kinetics.deployer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public class DeployerVisual extends KineticBlockEntityVisual<DeployerBlockEntity> implements AnimatedVisual {

	private final TransformedInstance pole;
	private final TransformedInstance hand;
	private Partial handPose;

	public DeployerVisual(VisualizationContext context, DeployerBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		pole = part(AllPartialModels.DEPLOYER_POLE);
		handPose = blockEntity.getHandPose();
		hand = part(handPose);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		if (handPose != blockEntity.getHandPose()) {
			handPose = blockEntity.getHandPose();
			swap(hand, handPose);
			repose();
		}
		float reach = blockEntity.getHandOffset(partialTick);
		if (!changed(reach))
			return;
		pose(pole, reach, true);
		pose(hand, reach, false);
	}

	private void pose(TransformedInstance part, float reach, boolean axisDirectionMatters) {
		Direction facing = blockState.getValue(DeployerBlock.FACING);
		boolean turned = axisDirectionMatters
			&& (blockState.getValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE) ^ facing.getAxis() == Direction.Axis.Z);
		place(part).translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
			.scale(reach))
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0)
			.rotateZDegrees(turned ? 90 : 0)
			.uncenter()
			.setChanged();
	}

	@Override
	protected float reach() {
		return 3;
	}

}
