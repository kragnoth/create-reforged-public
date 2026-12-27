package com.simibubi.create.content.contraptions.actors.roller;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;

import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

public class RollerRenderer implements BlockEntityRenderer<RollerBlockEntity, RollerRenderer.State> {
	private final ItemModelResolver itemModelResolver;

	public static class State extends BlockEntityRenderState {
		public boolean visualized;
		BlockState roller = Blocks.AIR.defaultBlockState();
		float wheelAngle;
		public final FilteringRenderer.Slots filter = new FilteringRenderer.Slots();
	}

	public RollerRenderer(BlockEntityRendererProvider.Context context) {
		itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(RollerBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.visualized = KineticBlockEntityRenderer.hasVisual(be);
		state.roller = be.getBlockState();
		state.wheelAngle = wheelAngle(be.getLevel(), be.getAnimatedSpeed());
		state.filter.extract(be, itemModelResolver, cameraPosition);
	}

	@Override
	public AABB getRenderBoundingBox(RollerBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(1);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		int light = state.lightCoords;
		state.filter.submit(ms, collector, light);

		if (state.visualized)
			return;
		BlockState blockState = state.roller;
		Direction facing = blockState.getValue(RollerBlock.FACING);
		ms.pushPose();
		ms.translate(0, -0.25, 0);
		wheel(CachedBuffers.partial(AllPartialModels.ROLLER_WHEEL, blockState), facing, state.wheelAngle)
			.light(light)
			.submit(ms, collector);
		ms.popPose();

		frame(CachedBuffers.partial(AllPartialModels.ROLLER_FRAME, blockState), facing)
			.light(light)
			.submit(ms, collector);
	}

	static float wheelAngle(@Nullable Level level, float speed) {
		float time = AnimationTickHolder.getRenderTime(level) / 20;
		return (time * speed) % 360;
	}

	static SuperByteBuffer wheel(SuperByteBuffer wheel, Direction facing, float angle) {
		return wheel.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(17 / 16f))
			.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing)), Direction.UP)
			.rotate(AngleHelper.rad(angle), Direction.WEST)
			.translate(0, -.5, .5)
			.rotateYDegrees(90);
	}

	static SuperByteBuffer frame(SuperByteBuffer frame, Direction facing) {
		return frame.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing) + 180), Direction.UP);
	}

}
