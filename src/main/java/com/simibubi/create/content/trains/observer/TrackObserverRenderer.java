package com.simibubi.create.content.trains.observer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.signal.TrackOverlayState;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TrackObserverRenderer extends SmartBlockEntityRenderer<TrackObserverBlockEntity> {

	public static class ObserverState extends SmartBlockEntityRenderer.State {
		private final TrackOverlayState overlay = new TrackOverlayState();
	}

	public TrackObserverRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ObserverState createRenderState() {
		return new ObserverState();
	}

	@Override
	public void extractRenderState(TrackObserverBlockEntity be, SmartBlockEntityRenderer.State state,
		float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		if (com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.hasVisual(be))
			((ObserverState) state).overlay.clear();
		else
			((ObserverState) state).overlay.extract(be.getBlockPos(), be.getLevel(), be.edgePoint,
			RenderedTrackOverlayType.OBSERVER);
	}

	@Override
	public void submit(SmartBlockEntityRenderer.State state, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(state, ms, collector, camera);
		((ObserverState) state).overlay.submit(ms, collector);
	}

	@Override
	public AABB getRenderBoundingBox(TrackObserverBlockEntity be) {
		return be.getObserverRenderBox();
	}

}
