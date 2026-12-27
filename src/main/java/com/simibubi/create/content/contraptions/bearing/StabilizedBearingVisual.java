package com.simibubi.create.content.contraptions.bearing;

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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class StabilizedBearingVisual extends ActorVisual {

	private final TransformedInstance top;
	private final Direction facing;

	public StabilizedBearingVisual(VisualizationContext ctx, BlockGetter world, MovementContext context) {
		super(ctx, world, context);
		facing = context.state.getValue(BlockStateProperties.FACING);
		top = instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.BEARING_TOP.flywheel()))
			.createInstance();
	}

	@Override
	public void beginFrame() {
		float angle = StabilizedBearingMovementBehaviour.getCounterRotationAngle(context, facing,
			AnimationTickHolder.getPartialTicks());
		top.setIdentityTransform()
			.translate(context.localPos)
			.rotateCentered(AngleHelper.rad(angle), Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis()))
			.center();
		if (facing.getAxis()
			.isHorizontal())
			top.rotateYDegrees(AngleHelper.horizontalAngle(facing.getOpposite()));
		top.rotateXDegrees(-90 - AngleHelper.verticalAngle(facing))
			.uncenter()
			.setChanged();
	}

	@Override
	protected void _delete() {
		top.delete();
	}
}
