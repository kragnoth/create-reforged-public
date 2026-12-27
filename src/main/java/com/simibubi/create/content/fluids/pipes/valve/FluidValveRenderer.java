package com.simibubi.create.content.fluids.pipes.valve;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class FluidValveRenderer extends KineticBlockEntityRenderer<FluidValveBlockEntity> {

	public static class State extends KineticRenderState {
		public @Nullable BlockState valveState;
		public float pointer;
		public Axis shaftAxis = Axis.Y;
	}

	public FluidValveRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FluidValveBlockEntity be, KineticRenderState renderState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = (State) renderState;
		BlockState blockState = be.getBlockState();
		state.valveState = blockState.getBlock() instanceof FluidValveBlock ? blockState : null;
		state.pointer = be.pointer.getValue(partialTicks);
		state.shaftAxis = getRotationAxisOf(be);
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		super.submit(kineticState, ms, buffer, camera);
		State state = (State) kineticState;
		BlockState blockState = state.valveState;
		if (blockState == null || state.visualized)
			return;
		SuperByteBuffer pointer = CachedBuffers.partial(AllPartialModels.FLUID_VALVE_POINTER, blockState);
		Direction facing = blockState.getValue(FluidValveBlock.FACING);

		float pointerRotation = Mth.lerp(state.pointer, 0, -90);
		Axis pipeAxis = FluidValveBlock.getPipeAxis(blockState);

		int pointerRotationOffset = 0;
		if (pipeAxis.isHorizontal() && state.shaftAxis == Axis.X || pipeAxis.isVertical())
			pointerRotationOffset = 90;

		pointer.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.rotateYDegrees(pointerRotationOffset + pointerRotation)
			.uncenter()
			.light(state.lightCoords)
			.submit(ms, buffer);
	}

	@Override
	protected BlockState getRenderedBlockState(FluidValveBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

}
