package com.simibubi.create.content.trains.station;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class StationRenderer implements BlockEntityRenderer<StationBlockEntity, StationRenderer.State> {

	private record AssemblyMark(int offset, int color, int light) {
	}

	public static class State extends BlockEntityRenderState {
		final DepotRenderer.State depot = new DepotRenderer.State();
		final List<AssemblyMark> assembly = new ArrayList<>();
		boolean hasDepotItems;

		@Nullable StationBlockEntity station;
		@Nullable Partial flag;
		float flagProgress;
		int flagYRot;
		boolean flagFlipped;

		boolean trackOverlay;
		BlockPos targetPosition = BlockPos.ZERO;
		@Nullable BlockState trackState;
		@Nullable Direction assemblyDirection;
	}

	private final DepotRenderer<StationBlockEntity> depotRenderer;

	public StationRenderer(BlockEntityRendererProvider.Context context) {
		depotRenderer = new DepotRenderer<>(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(StationBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.station = be;
		state.assembly.clear();
		state.flag = null;
		state.trackOverlay = false;
		state.assemblyDirection = null;

		state.hasDepotItems = !be.depotBehaviour.isEmpty();
		if (state.hasDepotItems)
			depotRenderer.extractRenderState(be, state.depot, partialTicks, cameraPosition, breakProgress);

		TrackTargetingBehaviour<GlobalStation> target = be.edgePoint;
		state.targetPosition = target.getGlobalPosition();
		Level level = be.getLevel();
		state.trackState = level.getBlockState(state.targetPosition);
		if (!(state.trackState.getBlock() instanceof ITrackBlock))
			return;

		GlobalStation station = be.getStation();
		boolean isAssembling = be.getBlockState()
			.getValue(StationBlock.ASSEMBLING);

		if (!isAssembling || (station == null || station.getPresentTrain() != null) && !be.isVirtual()) {
			extractFlag(be.flag.getValue(partialTicks) > 0.75f ? AllPartialModels.STATION_ON
				: AllPartialModels.STATION_OFF, be, state, partialTicks);
			state.trackOverlay = true;
			return;
		}

		extractFlag(AllPartialModels.STATION_ASSEMBLE, be, state, partialTicks);

		Direction direction = be.assemblyDirection;

		if (be.isVirtual() && be.bogeyLocations == null)
			be.refreshAssemblyInfo();

		if (direction == null || be.assemblyLength == 0 || be.bogeyLocations == null)
			return;

		state.assemblyDirection = direction;
		MutableBlockPos currentPos = state.targetPosition.mutable();
		int colorWhenValid = 0xFF96B5FF;
		int colorWhenCarriage = 0xFFCAFF96;

		currentPos.move(direction, 1);
		for (int i = 0; i < be.assemblyLength; i++) {
			int valid = be.isValidBogeyOffset(i) ? colorWhenValid : -1;

			for (int j : be.bogeyLocations)
				if (i == j) {
					valid = colorWhenCarriage;
					break;
				}

			if (valid != -1)
				state.assembly.add(new AssemblyMark(i, valid, LevelRenderer.getLightCoords(level, currentPos)));
			currentPos.move(direction);
		}
	}

	private static void extractFlag(Partial flag, StationBlockEntity be, State state, float partialTicks) {
		if (!be.resolveFlagAngle())
			return;
		state.flag = flag;
		state.flagProgress = getFlagProgress(be, partialTicks);
		state.flagYRot = be.flagYRot;
		state.flagFlipped = be.flagFlipped;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.hasDepotItems) {
			state.depot.lightCoords = state.lightCoords;
			depotRenderer.submit(state.depot, ms, collector, camera);
		}

		StationBlockEntity be = state.station;
		if (be == null || be.getLevel() == null || state.trackState == null)
			return;

		if (state.flag != null)
			submitFlag(state, ms, collector);

		BlockPos offset = state.targetPosition.subtract(state.blockPos);

		if (state.trackOverlay) {
			ms.pushPose();
			ms.translate(offset.getX(), offset.getY(), offset.getZ());
			TrackTargetingBehaviour.render(be.getLevel(), state.targetPosition, be.edgePoint.getTargetDirection(),
				be.edgePoint.getTargetBezier(), ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
				RenderedTrackOverlayType.STATION, 1);
			ms.popPose();
			return;
		}

		if (state.assembly.isEmpty() || state.assemblyDirection == null
			|| !(state.trackState.getBlock() instanceof ITrackBlock track))
			return;

		ms.pushPose();
		ms.translate(offset.getX(), offset.getY(), offset.getZ());
		Partial assemblyOverlay = track.prepareAssemblyOverlay(be.getLevel(), state.targetPosition, state.trackState,
			state.assemblyDirection, ms);
		for (AssemblyMark mark : state.assembly) {
			ms.pushPose();
			ms.translate(0, 0, mark.offset() + 1);
			CachedBuffers.partial(assemblyOverlay, state.trackState)
				.color(mark.color())
				.light(mark.light())
				.submit(ms, collector);
			ms.popPose();
		}
		ms.popPose();
	}

	private static void submitFlag(State state, PoseStack ms, SubmitNodeCollector collector) {
		ms.pushPose();
		transformFlag(TransformStack.of(ms), state.flagProgress, state.flagYRot, state.flagFlipped);
		CachedBuffers.partial(state.flag, state.trackState)
			.translate(0.5f / 16, 0, 0)
			.rotateYDegrees(state.flagFlipped ? 0 : 180)
			.translate(-0.5f / 16, 0, 0)
			.light(state.lightCoords)
			.submit(ms, collector);
		ms.popPose();
	}

	private static float getFlagProgress(StationBlockEntity be, float partialTicks) {
		float value = be.flag.getValue(partialTicks);
		float progress = (float) (Math.pow(Math.min(value * 5, 1), 2));
		if (be.flag.getChaseTarget() > 0 && !be.flag.settled() && progress == 1) {
			float wiggleProgress = (value - .2f) / .8f;
			progress += (Math.sin(wiggleProgress * (2 * Mth.PI) * 4) / 8f) / Math.max(1, 8f * wiggleProgress);
		}
		return progress;
	}

	private static void transformFlag(PoseTransformStack flag, float progress, int yRot, boolean flipped) {
		float nudge = 1 / 512f;
		flag.center()
			.rotateYDegrees(yRot)
			.translate(nudge, 9.5f / 16f, flipped ? 14f / 16f - nudge : 2f / 16f + nudge)
			.uncenter()
			.rotateXDegrees((flipped ? 1 : -1) * (progress * 90 + 270));
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 96 * 2;
	}

	@Override
	public AABB getRenderBoundingBox(StationBlockEntity be) {
		if (be.isAssembling())
			return AABB.INFINITE;
		return new AABB(Vec3.atLowerCornerOf(be.getBlockPos()),
			Vec3.atLowerCornerOf(be.edgePoint.getGlobalPosition())).inflate(2);
	}

}
