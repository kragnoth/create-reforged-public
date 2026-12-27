package com.simibubi.create.content.contraptions.actors.harvester;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HarvesterRenderer implements BlockEntityRenderer<HarvesterBlockEntity, HarvesterRenderer.State> {

	public static class State extends BlockEntityRenderState {
		BlockState harvester = Blocks.AIR.defaultBlockState();
		float angle;
		Direction facing = Direction.NORTH;
	}

	public HarvesterRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(HarvesterBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.harvester = be.getBlockState();
		state.facing = state.harvester.getValue(HarvesterBlock.FACING);
		state.angle = angle(be);
	}

	static float angle(HarvesterBlockEntity be) {
		return AnimationTickHolder.getRenderTime(be.getLevel()) / 20 * be.getAnimatedSpeed() % 360;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		var model = CachedBuffers.partial(AllPartialModels.HARVESTER_BLADE, state.harvester)
			.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(state.facing)), Direction.UP);
		if (state.angle != 0)
			model.translate(0, 0.375f, 0.5625f)
				.rotate(AngleHelper.rad(state.angle), Direction.WEST)
				.translate(0, -0.375f, -0.5625f);
		model.light(state.lightCoords)
			.submit(ms, collector);
	}
}
