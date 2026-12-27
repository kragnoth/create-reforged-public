package com.simibubi.create.content.contraptions.actors.trainControls;

import java.util.Collection;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsMovementBehaviour.LeverAngles;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class ControlsMovementRenderBehaviour implements MovementRenderBehaviour {

	@Override
	public @Nullable MovementRenderState getRenderState(MovementContext context, PoseStack.Pose transform,
		Matrix4f worldMatrix, int light) {
		if (!(context.temporaryData instanceof LeverAngles angles))
			return null;

		AbstractContraptionEntity entity = context.contraption.entity;
		if (!(entity instanceof CarriageContraptionEntity cce))
			return null;

		StructureBlockInfo info = context.contraption.getBlocks()
			.get(context.localPos);
		Direction initialOrientation = cce.getInitialOrientation()
			.getCounterClockWise();
		boolean inverted = false;
		if (info != null && info.state().hasProperty(ControlsBlock.FACING))
			inverted = !info.state().getValue(ControlsBlock.FACING)
				.equals(initialOrientation);

		if (ControlsHandler.getContraption() == entity && ControlsHandler.getControlsPos() != null
			&& ControlsHandler.getControlsPos().equals(context.localPos)) {
			Collection<Integer> pressed = ControlsHandler.currentlyPressed;
			angles.equipAnimation.chase(1, .2f, Chaser.EXP);
			angles.steering.chase((pressed.contains(3) ? 1 : 0) + (pressed.contains(2) ? -1 : 0), 0.2f, Chaser.EXP);
			float f = cce.movingBackwards ^ inverted ? -1 : 1;
			angles.speed.chase(Math.min(context.motion.length(), 0.5f) * f, 0.2f, Chaser.EXP);

		} else {
			angles.equipAnimation.chase(0, .2f, Chaser.EXP);
			angles.steering.chase(0, 0, Chaser.EXP);
			angles.speed.chase(0, 0, Chaser.EXP);
		}

		float pt = AnimationTickHolder.getPartialTicks(context.world);
		return new LeverState(context.state, context.localPos, transform, light, angles.equipAnimation.getValue(pt),
			angles.speed.getValue(pt), angles.steering.getValue(pt));
	}

	private record LeverState(BlockState state, BlockPos pos, PoseStack.Pose transform, int light, float equipAnimation,
		float firstLever, float secondLever) implements MovementRenderState {

		@Override
		public void submit(PoseStack matrices, SubmitNodeCollector collector) {
			float hAngle = 180 + AngleHelper.horizontalAngle(state.getValue(ControlsBlock.FACING));
			SuperByteBuffer cover = CachedBuffers.partial(AllPartialModels.TRAIN_CONTROLS_COVER, state);
			cover.transform(transform)
				.translate(pos)
				.center()
				.rotateYDegrees(hAngle)
				.uncenter()
				.light(light)
				.submit(matrices, collector);

			double yOffset = Mth.lerp(equipAnimation * equipAnimation, -0.15f, 0.05f);

			for (boolean first : Iterate.trueAndFalse) {
				float vAngle = Mth.clamp(first ? firstLever * 70 - 25 : secondLever * 15, -45, 45);
				SuperByteBuffer lever = CachedBuffers.partial(AllPartialModels.TRAIN_CONTROLS_LEVER, state);
				lever.transform(transform)
					.translate(pos)
					.center()
					.rotateYDegrees(hAngle)
					.translate(0, 4 / 16f, 4 / 16f)
					.rotateXDegrees(vAngle - 45)
					.translate(0, yOffset, 0)
					.rotateXDegrees(45)
					.uncenter()
					.translate(0, -6 / 16f, -3 / 16f)
					.translate(first ? 0 : 6 / 16f, 0, 0);
				lever.light(light)
					.submit(matrices, collector);
			}
		}
	}

}
