package com.simibubi.create.content.redstone.diodes;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BrassDiodeRenderer<T extends BrassDiodeBlockEntity> implements BlockEntityRenderer<T, BrassDiodeRenderer.State> {

	public static class State extends BlockEntityRenderState {
		int color;
		BlockState diodeState = Blocks.AIR.defaultBlockState();
	}

	public BrassDiodeRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.diodeState = be.getBlockState();
		state.color = mixColors(0x2C0300, 0xCD0000, be.getProgress());
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		CachedBuffers.partial(AllPartialModels.FLEXPEATER_INDICATOR, state.diodeState)
			.color(state.color)
			.light(state.lightCoords)
			.submit(ms, collector);
	}

	public static int mixColors(int from, int to, float w) {
		w = Math.max(0, Math.min(1, w));
		int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * w);
		int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * w);
		int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * w);
		return 0xFF000000 | r << 16 | g << 8 | b;
	}
}
