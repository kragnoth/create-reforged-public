package com.simibubi.create.content.contraptions.render.actor;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

public interface MovementRenderBehaviour {

	@Nullable
	MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform, Matrix4f worldMatrix,
		int light);

}
