package com.simibubi.create.content.decoration.slidingDoor;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.data.Couple;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SlidingDoorRenderer implements BlockEntityRenderer<SlidingDoorBlockEntity, SlidingDoorRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public boolean render;
		public BlockState blockState = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		public float value;
		public boolean folding;
	}

	public SlidingDoorRenderer(Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SlidingDoorBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = be.getBlockState();
		state.blockState = blockState;
		state.render = be.shouldRenderSpecial(blockState) && blockState.getBlock() instanceof SlidingDoorBlock;
		state.value = be.animation.getValue(partialTicks);
		state.folding = state.render && ((SlidingDoorBlock) blockState.getBlock()).isFoldingDoor();
	}

	@Override
	public AABB getRenderBoundingBox(SlidingDoorBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(1);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		if (state.render)
			renderDoor(state.blockState, state.value, state.folding, state.lightCoords, ms, buffer);
	}

	static void renderDoor(BlockState blockState, float value, boolean folding, int light, PoseStack ms,
		SubmitNodeCollector buffer) {

		Direction facing = blockState.getValue(DoorBlock.FACING);
		Direction movementDirection = facing.getClockWise();

		if (blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT)
			movementDirection = movementDirection.getOpposite();

		float value2 = Mth.clamp(value * 10, 0, 1);

		Vec3 offset = Vec3.atLowerCornerOf(movementDirection.getUnitVec3i())
			.scale(value * value * 13 / 16f)
			.add(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(value2 * 1 / 32f));

		if (folding) {
			Couple<Partial> partials = SlidingDoorPartials.FOLDING_DOORS.get(BuiltInRegistries.BLOCK.getKey(blockState.getBlock()));
			if (partials == null)
				return;

			boolean flip = blockState.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT;
			for (boolean left : Iterate.trueAndFalse) {
				SuperByteBuffer partial = CachedBuffers.partial(partials.get(left ^ flip), blockState);
				float f = flip ? -1 : 1;

				partial.translate(0, -1 / 512f, 0)
					.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
						.scale(value2 * 1 / 32f));
				partial.rotateCentered(Mth.DEG_TO_RAD * AngleHelper.horizontalAngle(facing.getClockWise()), Direction.UP);

				if (flip)
					partial.translate(0, 0, 1);
				partial.rotateYDegrees(91 * f * value * value);

				if (!left)
					partial.translate(0, 0, f / 2f)
						.rotateYDegrees(-181 * f * value * value);

				if (flip)
					partial.translate(0, 0, -1 / 2f);

				partial.light(light)
					.submit(ms, buffer);
			}
			return;
		}

		for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
			CachedBuffers.block(blockState.setValue(DoorBlock.OPEN, false)
				.setValue(DoorBlock.HALF, half))
				.translate(0, half == DoubleBlockHalf.UPPER ? 1 - 1 / 512f : 0, 0)
				.translate(offset)
				.light(light)
				.submit(ms, buffer);
		}
	}

}
