package com.simibubi.create.content.kinetics.flywheel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class FlywheelRenderer extends KineticBlockEntityRenderer<FlywheelBlockEntity> {
	public static class State extends KineticRenderState {
		public @Nullable FlywheelBlockEntity be;
		public float partialTicks;
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(FlywheelBlockEntity be, KineticRenderState renderState, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = (State) renderState;
		state.be = be;
		state.partialTicks = partialTicks;
	}

	@Override
	public AABB getRenderBoundingBox(FlywheelBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(2);
	}

	public FlywheelRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		State state = (State) kineticState;
		FlywheelBlockEntity be = state.be;
		if (be == null)
			return;
		float partialTicks = state.partialTicks;
		int light = state.lightCoords;
		int overlay = OverlayTexture.NO_OVERLAY;

		if (state.visualized)
			return;
		super.submit(kineticState, ms, buffer, camera);

		BlockState blockState = be.getBlockState();

		float speed = be.visualSpeed.getValue(partialTicks) * 3 / 10f;
		float angle = be.angle + speed * partialTicks;

		renderFlywheel(be, ms, light, blockState, angle, buffer);
	}

	private void renderFlywheel(FlywheelBlockEntity be, PoseStack ms, int light, BlockState blockState, float angle,
		SubmitNodeCollector buffer) {
		SuperByteBuffer wheel = CachedBuffers.block(blockState);
		kineticRotationTransform(wheel, be, getRotationAxisOf(be), AngleHelper.rad(angle), light);
		wheel.submit(ms, buffer);
	}

	@Override
	protected BlockState getRenderedBlockState(FlywheelBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

}
