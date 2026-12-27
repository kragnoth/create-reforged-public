package com.simibubi.create.content.trains.signal;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.OverlayState;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SignalRenderer implements BlockEntityRenderer<SignalBlockEntity, SignalRenderer.State> {

	public static class State extends BlockEntityRenderState {
		private BlockState blockStateIn;
		private boolean red;
		private final TrackOverlayState overlay = new TrackOverlayState();
	}

	public SignalRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SignalBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.blockStateIn = be.getBlockState();
		state.red = be.getState()
			.isRedLight(AnimationTickHolder.getRenderTime(be.getLevel()));

		OverlayState overlayState = be.getOverlay();
		if (overlayState == OverlayState.SKIP) {
			state.overlay.clear();
			return;
		}
		state.overlay.extract(be.getBlockPos(), be.getLevel(), be.edgePoint,
			overlayState == OverlayState.DUAL ? RenderedTrackOverlayType.DUAL_SIGNAL : RenderedTrackOverlayType.SIGNAL);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		CachedBuffers.partial(state.red ? AllPartialModels.SIGNAL_ON : AllPartialModels.SIGNAL_OFF, state.blockStateIn)
			.light(state.red ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords)
			.submit(ms, collector, Sheets.cutoutBlockSheet());
		state.overlay.submit(ms, collector);
	}

	@Override
	public AABB getRenderBoundingBox(SignalBlockEntity be) {
		return be.getSignalRenderBox();
	}

}
