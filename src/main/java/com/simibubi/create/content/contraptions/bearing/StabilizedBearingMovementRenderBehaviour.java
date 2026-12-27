package com.simibubi.create.content.contraptions.bearing;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class StabilizedBearingMovementRenderBehaviour implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		Direction facing = context.state.getValue(BlockStateProperties.FACING);
		float angle = StabilizedBearingMovementBehaviour.getCounterRotationAngle(context, facing,
			AnimationTickHolder.getPartialTicks());
		return new TopState(context.state, facing, angle, context.localPos, transform, light);
	}

	private record TopState(BlockState state, Direction facing, float angle, BlockPos pos, PoseStack.Pose transform,
		int light) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			var model = CachedBuffers.partial(AllPartialModels.BEARING_TOP, state)
				.transform(transform)
				.translate(pos)
				.rotateCentered(AngleHelper.rad(angle), Direction.get(Direction.AxisDirection.POSITIVE, facing.getAxis()))
				.center();
			if (facing.getAxis()
				.isHorizontal())
				model.rotateYDegrees(AngleHelper.horizontalAngle(facing.getOpposite()));
			model.rotateXDegrees(-90 - AngleHelper.verticalAngle(facing))
				.uncenter()
				.light(light)
				.submit(matrices, collector);
		}
	}

}
