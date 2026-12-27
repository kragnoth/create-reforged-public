package com.simibubi.create.content.contraptions.render.actor;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;

public interface MovementRenderState {

	default void transform(PoseStack matrices, PoseStack.Pose pose, BlockPos pos) {
		PoseStack.Pose entry = matrices.last();
		entry.pose()
			.mul(pose.pose());
		entry.normal()
			.mul(pose.normal());
		entry.translate(pos.getX(), pos.getY(), pos.getZ());
	}

	void submit(PoseStack matrices, SubmitNodeCollector collector);

}
