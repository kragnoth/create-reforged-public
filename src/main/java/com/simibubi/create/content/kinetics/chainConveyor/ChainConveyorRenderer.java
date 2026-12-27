package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity.ConnectionStats;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorRenderer extends KineticBlockEntityRenderer<ChainConveyorBlockEntity> {

	private static final int FAR_DISTANCE = 48;

	public record Chain(Vec3 start, float yaw, float pitch, float length, int lightStart, int lightEnd, boolean far) {
	}

	public static class ConveyorRenderState extends KineticRenderState {
		public final List<Chain> chains = new ArrayList<>();
		public float animation;
		public final List<ChainConveyorPackageRenderer.BoxState> boxes = new ArrayList<>();
	}

	public ChainConveyorRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new ConveyorRenderState();
	}

	@Override
	protected void extractModel(ChainConveyorBlockEntity be, KineticRenderState state) {
		super.extractModel(be, state);
		state.renderBlockModel = false;
		state.partial = AllPartialModels.CHAIN_CONVEYOR_SHAFT.get();
		state.partialFacing = Direction.SOUTH;
		state.staticPart = AllPartialModels.CHAIN_CONVEYOR_WHEEL.get();
	}

	@Override
	public void extractRenderState(ChainConveyorBlockEntity be, KineticRenderState state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		if (!(state instanceof ConveyorRenderState conveyor))
			return;
		conveyor.chains.clear();
		ChainConveyorPackageRenderer.extract(be, conveyor.boxes, partialTicks);
		if (be.connections.isEmpty())
			return;

		be.prepareStats();
		Level level = be.getLevel();
		BlockPos pos = be.getBlockPos();
		conveyor.animation = getRenderTime(level, partialTicks) * Math.abs(be.getSpeed()) / 360 % 1;

		for (Entry<BlockPos, ConnectionStats> entry : be.connectionStats.entrySet()) {
			ConnectionStats stats = entry.getValue();
			Vec3 diff = stats.end()
				.subtract(stats.start());
			Vec3 middle = stats.start()
				.add(diff.scale(.5));
			conveyor.chains.add(new Chain(stats.start()
				.subtract(Vec3.atLowerCornerOf(pos)), (float) Mth.atan2(diff.x, diff.z),
				(float) Mth.atan2(diff.y, diff.horizontalDistance()), stats.chainLength(), lightAt(level, pos),
				lightAt(level, pos.offset(entry.getKey())), !cameraPosition.closerThan(middle, FAR_DISTANCE)));
		}
	}

	private static int lightAt(Level level, BlockPos pos) {
		return LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
	}

	@Override
	public void submit(KineticRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, ms, collector, camera);
		if (!(state instanceof ConveyorRenderState conveyor))
			return;
		ChainConveyorPackageRenderer.submit(conveyor.boxes, ms, collector);
		for (Chain chain : conveyor.chains) {
			if (!state.visualized) {
				ms.pushPose();
				rotateCentered(ms, Direction.Axis.Y, chain.yaw());
				submitPart(ms, collector, AllPartialModels.CHAIN_CONVEYOR_GUARD.get(), state.lightCoords);
				ms.popPose();
			}

			ms.pushPose();
			ms.translate(chain.start());
			ms.mulPose(Axis.YP.rotation(chain.yaw()));
			ms.mulPose(Axis.XP.rotation(Mth.HALF_PI - chain.pitch()));
			ms.mulPose(Axis.YP.rotationDegrees(45));
			ChainRenderer.submit(ms, collector, conveyor.animation, chain.length(), chain.lightStart(), chain.lightEnd(),
				chain.far());
			ms.popPose();
		}
	}

	@Override
	public AABB getRenderBoundingBox(ChainConveyorBlockEntity be) {
		AABB box = new AABB(be.getBlockPos()).inflate(2);
		for (BlockPos connection : be.connections)
			box = box.minmax(new AABB(be.getBlockPos()
				.offset(connection)).inflate(2));
		return box;
	}

	@Override
	public int getViewDistance() {
		return 256;
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

}
