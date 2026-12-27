package com.simibubi.create.content.decoration.slidingDoor;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class SlidingDoorMovementRender implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		StructureBlockInfo info = context.contraption.getBlocks()
			.get(context.localPos);
		if (info == null)
			return null;
		BlockState state = info.state();
		if (!(state.getBlock() instanceof SlidingDoorBlock door) || state.getValue(SlidingDoorBlock.VISIBLE)
			|| state.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER)
			return null;

		float value = SlidingDoorMovementBehaviour.getAnimationValue(context,
			net.minecraft.client.Minecraft.getInstance()
				.getDeltaTracker()
				.getGameTimeDeltaPartialTick(false),
			state.getValue(DoorBlock.OPEN));
		boolean folding = door.isFoldingDoor();
		BlockPos pos = context.localPos;

		return new MovementRenderState() {
			@Override
			public void submit(PoseStack matrices, SubmitNodeCollector collector) {
				matrices.pushPose();
				transform(matrices, transform, pos);
				SlidingDoorRenderer.renderDoor(state, value, folding, light, matrices, collector);
				matrices.popPose();
			}
		};
	}

}
