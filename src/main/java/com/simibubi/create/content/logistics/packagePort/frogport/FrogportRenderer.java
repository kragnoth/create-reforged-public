package com.simibubi.create.content.logistics.packagePort.frogport;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.packagePort.PackagePortRenderer;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FrogportRenderer extends PackagePortRenderer<FrogportBlockEntity, FrogportRenderer.State> {

	public static class State extends PackagePortRenderer.State {
		BlockState frogport = Blocks.AIR.defaultBlockState();
		@Nullable FrogportPose pose;
		boolean goggles;
		boolean depositing;
		@Nullable Identifier packageId;
	}

	public FrogportRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public AABB getRenderBoundingBox(FrogportBlockEntity be) {
		return be.renderBounds();
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public void extractRenderState(FrogportBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.pose = null;
		if (VisualizationManager.supportsVisualization(be.getLevel()))
			return;
		state.frogport = be.getBlockState();
		state.pose = FrogportPose.of(be, partialTicks);
		state.goggles = be.goggles;
		state.depositing = be.currentlyDepositing;
		state.packageId = state.pose.showPackage() ? BuiltInRegistries.ITEM.getKey(be.animatedPackage.getItem()) : null;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, ms, collector, camera);
		FrogportPose pose = state.pose;
		if (pose == null)
			return;
		BlockState blockState = state.frogport;

		CachedBuffers.partial(AllPartialModels.FROGPORT_BODY, blockState)
			.center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.light(state.lightCoords)
			.submit(ms, collector);

		CachedBuffers.partial(state.goggles ? AllPartialModels.FROGPORT_HEAD_GOGGLES : AllPartialModels.FROGPORT_HEAD,
				blockState)
			.center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.translate(8 / 16f, 10 / 16f, 11 / 16f)
			.rotateXDegrees(pose.headPitch())
			.translateBack(8 / 16f, 10 / 16f, 11 / 16f)
			.light(state.lightCoords)
			.submit(ms, collector);

		CachedBuffers.partial(AllPartialModels.FROGPORT_TONGUE, blockState)
			.center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.translate(8 / 16f, 10 / 16f, 11 / 16f)
			.rotateXDegrees(pose.tonguePitch())
			.scale(1f, 1f, pose.tongueLength() / (7 / 16f))
			.translateBack(8 / 16f, 10 / 16f, 11 / 16f)
			.light(state.lightCoords)
			.submit(ms, collector);

		if (state.packageId == null || !AllPartialModels.PACKAGES.containsKey(state.packageId))
			return;
		CachedBuffers.partial(AllPartialModels.PACKAGES.get(state.packageId), blockState)
			.translate(pose.packageOffset())
			.center()
			.scale(pose.packageScale())
			.uncenter()
			.light(state.lightCoords)
			.submit(ms, collector);
		if (state.depositing)
			CachedBuffers.partial(AllPartialModels.PACKAGE_RIGGING.get(state.packageId), blockState)
				.translate(pose.packageOffset())
				.center()
				.scale(pose.packageScale())
				.uncenter()
				.light(state.lightCoords)
				.submit(ms, collector);
	}

}
