package com.simibubi.create.content.decoration.steamWhistle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock.WhistleSize;

import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class WhistleRenderer implements BlockEntityRenderer<WhistleBlockEntity, WhistleRenderer.State> {
	public static class State extends BlockEntityRenderState {
		public @Nullable WhistleBlockEntity be;
		public float partialTicks;
		private BlockState blockState = Blocks.AIR.defaultBlockState();
		private @Nullable Partial mouth;
		private float facingAngle;
		private float offset;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WhistleBlockEntity be, State renderState, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = renderState;
		state.be = be;
		state.partialTicks = partialTicks;
		state.mouth = null;

		BlockState blockState = be.getBlockState();
		if (!(blockState.getBlock() instanceof WhistleBlock))
			return;

		WhistleSize size = blockState.getValue(WhistleBlock.SIZE);
		state.blockState = blockState;
		state.facingAngle = AngleHelper.horizontalAngle(blockState.getValue(WhistleBlock.FACING));
		state.mouth = size == WhistleSize.LARGE ? AllPartialModels.WHISTLE_MOUTH_LARGE
			: size == WhistleSize.MEDIUM ? AllPartialModels.WHISTLE_MOUTH_MEDIUM : AllPartialModels.WHISTLE_MOUTH_SMALL;

		float offset = be.animation.getValue(partialTicks);
		if (be.animation.getChaseTarget() > 0 && be.animation.getValue() > 0.5f) {
			float wiggleProgress = (AnimationTickHolder.getTicks(be.getLevel()) + partialTicks) / 8f;
			offset -= Math.sin(wiggleProgress * (2 * Mth.PI) * (4 - size.ordinal())) / 16f;
		}
		state.offset = offset;
	}

	public WhistleRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		if (state.mouth == null)
			return;
		CachedBuffers.partial(state.mouth, state.blockState)
			.center()
			.rotateYDegrees(state.facingAngle)
			.uncenter()
			.translate(0, state.offset * 4 / 16f, 0)
			.light(state.lightCoords)
			.submit(ms, buffer);
	}

}
