package com.simibubi.create.content.kinetics.transmission;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.Vec3;

public class SplitShaftRenderer extends KineticBlockEntityRenderer<SplitShaftBlockEntity> {

	public SplitShaftRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void extractRenderState(SplitShaftBlockEntity be, KineticRenderState state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);

		state.halfAngles.clear();
		final Axis boxAxis = ((IRotate) be.getBlockState()
			.getBlock()).getRotationAxis(be.getBlockState());
		final BlockPos pos = be.getBlockPos();
		float time = getRenderTime(be.getLevel(), partialTicks);

		for (Direction direction : Iterate.directions) {
			final Axis axis = direction.getAxis();
			if (boxAxis != axis)
				continue;

			float offset = getRotationOffsetForPosition(be, pos, axis);
			float angle = (time * be.getSpeed() * 3f / 10) % 360;
			angle *= be.getRotationSpeedModifier(direction);

			angle += offset;
			angle = angle / 180f * (float) Math.PI;
			state.halfAngles.put(direction, angle);
		}
	}

	@Override
	protected void extractModel(SplitShaftBlockEntity be, KineticRenderState state) {
		state.renderBlockModel = false;
		state.partial = AllPartialModels.SHAFT_HALF.get();
	}

	@Override
	public void submit(KineticRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
		CameraRenderState camera) {
		if (state.partial == null)
			return;
		state.halfAngles.forEach((direction, angle) -> {
			poseStack.pushPose();
			rotateCentered(poseStack, direction.getAxis(), angle);
			submitPartial(poseStack, collector, state.partial, direction, state.lightCoords, state.tint);
			poseStack.popPose();
		});
	}

}
