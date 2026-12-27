package com.simibubi.create.content.contraptions.actors.harvester;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class HarvesterMovementRenderBehaviour implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		BlockState state = context.state;
		Direction facing = state.getValue(HarvesterBlock.FACING);
		float speed = !VecHelper.isVecPointingTowards(context.relativeMotion, facing.getOpposite())
			? context.getAnimationSpeed()
			: 0;
		if (context.contraption.stalled)
			speed = 0;
		float angle = (AnimationTickHolder.getRenderTime() / 20 * speed) % 360;
		return new BladeState(state, facing, angle, context.localPos, transform, light);
	}

	private record BladeState(BlockState state, Direction facing, float angle, BlockPos pos, PoseStack.Pose transform,
		int light) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			var model = CachedBuffers.partial(AllPartialModels.HARVESTER_BLADE, state)
				.transform(transform)
				.translate(pos)
				.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing)), Direction.UP);
			if (angle != 0)
				model.translate(0, 0.375f, 0.5625f)
					.rotate(AngleHelper.rad(angle), Direction.WEST)
					.translate(0, -0.375f, -0.5625f);
			model.light(light)
				.submit(matrices, collector);
		}
	}

}
