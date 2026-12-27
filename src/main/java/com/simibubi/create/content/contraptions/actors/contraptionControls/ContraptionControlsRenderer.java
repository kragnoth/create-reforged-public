package com.simibubi.create.content.contraptions.actors.contraptionControls;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ContraptionControlsRenderer extends SmartBlockEntityRenderer<ContraptionControlsBlockEntity> {

	public static class ControlsState extends SmartBlockEntityRenderer.State {
		BlockState controls = Blocks.AIR.defaultBlockState();
		float button;
		float indicator;
	}

	public ContraptionControlsRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new ControlsState();
	}

	@Override
	public void extractRenderState(ContraptionControlsBlockEntity be, State state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		ControlsState s = (ControlsState) state;
		s.controls = be.getBlockState();
		s.button = be.button.getValue(partialTicks);
		s.indicator = be.indicator.getValue(partialTicks);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		ControlsState s = (ControlsState) state;
		Direction facing = s.controls.getValue(ContraptionControlsBlock.FACING)
			.getOpposite();
		Vec3 buttonMovementAxis = VecHelper.rotate(new Vec3(0, 1, -.325), AngleHelper.horizontalAngle(facing), Axis.Y);
		Vec3 buttonMovement = buttonMovementAxis.scale(-0.07f + -1 / 24f * s.button);
		Vec3 buttonOffset = buttonMovementAxis.scale(0.07f);

		ms.pushPose();
		ms.translate(buttonMovement.x, buttonMovement.y, buttonMovement.z);
		super.submit(state, ms, collector, camera);
		ms.translate(buttonOffset.x, buttonOffset.y, buttonOffset.z);
		CachedBuffers.partialFacing(AllPartialModels.CONTRAPTION_CONTROLS_BUTTON, s.controls, facing)
			.light(state.lightCoords)
			.submit(ms, collector);
		ms.popPose();

		int i = (((int) s.indicator / 45) % 8) + 8;
		CachedBuffers.partialFacing(AllPartialModels.CONTRAPTION_CONTROLS_INDICATOR.get(i % 8), s.controls, facing)
			.light(state.lightCoords)
			.submit(ms, collector);
	}
}
