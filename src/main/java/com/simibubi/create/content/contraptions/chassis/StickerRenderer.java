package com.simibubi.create.content.contraptions.chassis;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.Minecraft;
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

public class StickerRenderer implements BlockEntityRenderer<StickerBlockEntity, StickerRenderer.State> {

	public static class State extends BlockEntityRenderState {
		BlockState sticker = Blocks.AIR.defaultBlockState();
		float offset;
		int nudge;
	}

	public StickerRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(StickerBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.sticker = be.getBlockState();
		float offset = be.piston.getValue(AnimationTickHolder.getPartialTicks(be.getLevel()));
		if (be.getLevel() != Minecraft.getInstance().level && !be.isVirtual())
			offset = state.sticker.getValue(StickerBlock.EXTENDED) ? 1 : 0;
		state.offset = offset;
		state.nudge = be.hashCode();
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		Direction facing = state.sticker.getValue(StickerBlock.FACING);
		CachedBuffers.partial(AllPartialModels.STICKER_HEAD, state.sticker)
			.nudge(state.nudge)
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing) + 90)
			.uncenter()
			.translate(0, (state.offset * state.offset) * 4 / 16f, 0)
			.light(state.lightCoords)
			.submit(ms, collector);
	}
}
