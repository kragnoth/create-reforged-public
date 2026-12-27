package com.simibubi.create.content.kinetics.drill;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class DrillMovementRenderBehaviour implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		BlockState state = context.state;
		Direction facing = state.getValue(DrillBlock.FACING);
		float speed =
			context.contraption.stalled || !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
				? context.getAnimationSpeed()
				: 0;
		float time = AnimationTickHolder.getRenderTime() / 20;
		float angle = AngleHelper.rad((time * speed) % 360);
		return new DrillState(state, facing, angle, context.localPos, transform, light);
	}

	private record DrillState(BlockState state, Direction facing, float angle, BlockPos pos, PoseStack.Pose transform,
		int light) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			CachedBuffers.partial(AllPartialModels.DRILL_HEAD, state)
				.transform(transform)
				.translate(pos)
				.center()
				.rotateY(AngleHelper.rad(AngleHelper.horizontalAngle(facing)))
				.rotateX(AngleHelper.rad(AngleHelper.verticalAngle(facing)))
				.rotateZ(angle)
				.uncenter()
				.light(light)
				.submit(matrices, collector);
		}
	}

}
