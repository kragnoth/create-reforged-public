package com.simibubi.create.content.contraptions.actors.roller;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class RollerMovementRender implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		BlockState state = context.state;
		Direction facing = state.getValue(RollerBlock.FACING);
		float speed = !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
			? context.getAnimationSpeed()
			: -context.getAnimationSpeed();
		if (context.contraption.stalled)
			speed = 0;
		return new RollerState(state, facing, RollerRenderer.wheelAngle(context.world, speed), context.localPos,
			transform, light);
	}

	private record RollerState(BlockState state, Direction facing, float angle, BlockPos pos, PoseStack.Pose transform,
		int light) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			matrices.pushPose();
			matrices.translate(0, -.25, 0);
			RollerRenderer.wheel(CachedBuffers.partial(AllPartialModels.ROLLER_WHEEL, state)
					.transform(transform)
					.translate(pos), facing, angle)
				.light(light)
				.submit(matrices, collector);
			matrices.popPose();
			RollerRenderer.frame(CachedBuffers.partial(AllPartialModels.ROLLER_FRAME, state)
					.transform(transform)
					.translate(pos), facing)
				.light(light)
				.submit(matrices, collector);
		}
	}

}
