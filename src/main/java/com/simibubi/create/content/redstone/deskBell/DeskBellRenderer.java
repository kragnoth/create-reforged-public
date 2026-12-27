package com.simibubi.create.content.redstone.deskBell;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class DeskBellRenderer implements BlockEntityRenderer<DeskBellBlockEntity, DeskBellRenderer.State> {

	public static class State extends BlockEntityRenderState {
		boolean active;
		float progress;
		float offset;
		Direction facing = Direction.UP;
	}

	public DeskBellRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DeskBellBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.progress = be.animation.getValue(partialTicks);
		state.offset = be.animationOffset;
		state.facing = be.getBlockState()
			.getValue(DeskBellBlock.FACING);
		state.active = state.progress >= 0.004 || be.getBlockState()
			.getValue(DeskBellBlock.POWERED);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		if (!state.active)
			return;
		float p = state.progress;
		float f = (float) (1 - 4 * Math.pow((Math.max(p - 0.5, 0)) - 0.5, 2));
		float f2 = (float) (Math.pow(p, 1.25f));
		Direction facing = state.facing;

		CachedBuffers.partial(AllPartialModels.DESK_BELL_PLUNGER, Blocks.AIR.defaultBlockState())
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing) + 90)
			.uncenter()
			.translate(0, f * -.75f / 16f, 0)
			.light(state.lightCoords)
			.submit(ms, buffer);

		CachedBuffers.partial(AllPartialModels.DESK_BELL_BELL, Blocks.AIR.defaultBlockState())
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing) + 90)
			.rotateXDegrees(f2 * 8 * Mth.sin(p * Mth.PI * 4 + state.offset))
			.rotateZDegrees(f2 * 8 * Mth.cos(p * Mth.PI * 4 + state.offset))
			.scale(0.995f)
			.uncenter()
			.light(state.lightCoords)
			.submit(ms, buffer);
	}

}
