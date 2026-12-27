package com.simibubi.create.content.contraptions.actors.psi;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PortableStorageInterfaceMovementRender implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		LerpedFloat animation = PortableStorageInterfaceMovement.getAnimation(context);
		float progress = animation.getValue(AnimationTickHolder.getPartialTicks());
		return new PlatesState(context.state, animation.settled(), progress, context.localPos, transform, light);
	}

	private record PlatesState(BlockState state, boolean lit, float progress, BlockPos pos, PoseStack.Pose transform,
		int light) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			PortableStorageInterfaceRenderer.render(state, lit, progress, transform, pos, sbb -> sbb.light(light)
				.submit(matrices, collector));
		}
	}

}
