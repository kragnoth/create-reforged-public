package com.simibubi.create.content.trains.track;

import static com.simibubi.create.AllPartialModels.GIRDER_SEGMENT_BOTTOM;
import static com.simibubi.create.AllPartialModels.GIRDER_SEGMENT_MIDDLE;
import static com.simibubi.create.AllPartialModels.GIRDER_SEGMENT_TOP;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.trains.track.BezierConnection.GirderAngles;
import com.simibubi.create.content.trains.track.BezierConnection.SegmentAngles;

import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class TrackRenderer implements BlockEntityRenderer<TrackBlockEntity, TrackRenderer.State> {

	public static class State extends BlockEntityRenderState {
		final List<BezierConnection> curves = new ArrayList<>();
		final List<int[]> trackLights = new ArrayList<>();
		final List<int[]> girderLights = new ArrayList<>();
	}

	public TrackRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TrackBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.curves.clear();
		state.trackLights.clear();
		state.girderLights.clear();
		Level level = be.getLevel();
		for (BezierConnection bc : be.connections.values()) {
			if (!bc.isPrimary())
				continue;
			state.curves.add(bc);
			state.trackLights.add(trackLights(level, bc));
			state.girderLights.add(girderLights(level, bc));
		}
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.curves.isEmpty())
			return;
		List<BezierConnection> curves = List.copyOf(state.curves);
		List<int[]> trackLights = List.copyOf(state.trackLights);
		List<int[]> girderLights = List.copyOf(state.girderLights);
		collector.submitCustomGeometry(ms, Sheets.cutoutBlockSheet(), (pose, vb) -> {
			PoseStack local = new PoseStack();
			local.last()
				.set(pose);
			for (int i = 0; i < curves.size(); i++)
				renderBezierTurn(curves.get(i), trackLights.get(i), girderLights.get(i), local, vb);
		});
	}

	private static int[] trackLights(Level level, BezierConnection bc) {
		BlockPos bePosition = bc.bePositions.getFirst();
		SegmentAngles segment = bc.getBakedSegments();
		int[] lights = new int[segment.length];
		for (int i = 1; i < segment.length; i++)
			lights[i] = LevelRenderer.getLightCoords(level, segment.lightPosition[i].offset(bePosition));
		return lights;
	}

	private static int[] girderLights(Level level, BezierConnection bc) {
		if (!bc.hasGirder)
			return new int[0];
		BlockPos bePosition = bc.bePositions.getFirst();
		GirderAngles segment = bc.getBakedGirders();
		int[] lights = new int[segment.length];
		for (int i = 1; i < segment.length; i++)
			lights[i] = LevelRenderer.getLightCoords(level, segment.lightPosition[i].offset(bePosition));
		return lights;
	}

	public static void renderBezierTurn(Level level, BezierConnection bc, PoseStack ms, VertexConsumer vb) {
		if (!bc.isPrimary())
			return;
		renderBezierTurn(bc, trackLights(level, bc), girderLights(level, bc), ms, vb);
	}

	public static void renderBezierTurn(BezierConnection bc, int[] lights, int[] girderLights, PoseStack ms,
		VertexConsumer vb) {
		ms.pushPose();
		BlockState air = Blocks.AIR.defaultBlockState();
		SegmentAngles segment = bc.getBakedSegments();

		renderGirder(bc, girderLights, ms, vb);

		TrackMaterial.TrackModelHolder modelHolder = bc.getMaterial().getModelHolder();
		for (int i = 1; i < segment.length; i++) {
			int light = lights[i];

			CachedBuffers.partial(modelHolder.tie(), air)
				.mulPose(segment.tieTransform[i].pose())
				.mulNormal(segment.tieTransform[i].normal())
				.light(light)
				.renderInto(ms, vb);

			for (boolean first : Iterate.trueAndFalse) {
				Pose transform = segment.railTransforms[i].get(first);
				CachedBuffers.partial(first ? modelHolder.leftSegment() : modelHolder.rightSegment(), air)
					.mulPose(transform.pose())
					.mulNormal(transform.normal())
					.light(light)
					.renderInto(ms, vb);
			}
		}

		ms.popPose();
	}

	private static void renderGirder(BezierConnection bc, int[] lights, PoseStack ms, VertexConsumer vb) {
		if (!bc.hasGirder || lights.length == 0)
			return;

		BlockState air = Blocks.AIR.defaultBlockState();
		GirderAngles segment = bc.getBakedGirders();

		for (int i = 1; i < segment.length; i++) {
			int light = lights[i];

			for (boolean first : Iterate.trueAndFalse) {
				Pose beamTransform = segment.beams[i].get(first);
				CachedBuffers.partial(GIRDER_SEGMENT_MIDDLE, air)
					.mulPose(beamTransform.pose())
					.mulNormal(beamTransform.normal())
					.light(light)
					.renderInto(ms, vb);

				for (boolean top : Iterate.trueAndFalse) {
					Pose beamCapTransform = segment.beamCaps[i].get(top)
						.get(first);
					CachedBuffers.partial(top ? GIRDER_SEGMENT_TOP : GIRDER_SEGMENT_BOTTOM, air)
						.mulPose(beamCapTransform.pose())
						.mulNormal(beamCapTransform.normal())
						.light(light)
						.renderInto(ms, vb);
				}
			}
		}
	}

	public static Vec3 getModelAngles(Vec3 normal, Vec3 diff) {
		double diffX = diff.x();
		double diffY = diff.y();
		double diffZ = diff.z();
		double len = Mth.sqrt((float) (diffX * diffX + diffZ * diffZ));
		double yaw = Mth.atan2(diffX, diffZ);
		double pitch = Mth.atan2(len, diffY) - Math.PI * .5;

		Vec3 yawPitchNormal = VecHelper.rotate(VecHelper.rotate(new Vec3(0, 1, 0), AngleHelper.deg(pitch), Axis.X),
			AngleHelper.deg(yaw), Axis.Y);

		double signum = Math.signum(yawPitchNormal.dot(normal));
		if (Math.abs(signum) < 0.5f)
			signum = yawPitchNormal.distanceToSqr(normal) < 0.5f ? -1 : 1;
		double dot = diff.cross(normal)
			.normalize()
			.dot(yawPitchNormal);
		double roll = Math.acos(Mth.clamp(dot, -1, 1)) * signum;
		return new Vec3(pitch, yaw, roll);
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public AABB getRenderBoundingBox(TrackBlockEntity be) {
		return be.getRenderBoundingBox();
	}

	@Override
	public int getViewDistance() {
		return 96 * 2;
	}

}
