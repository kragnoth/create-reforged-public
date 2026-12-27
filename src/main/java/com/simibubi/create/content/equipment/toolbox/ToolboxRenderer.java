package com.simibubi.create.content.equipment.toolbox;

import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ToolboxRenderer implements BlockEntityRenderer<ToolboxBlockEntity, ToolboxRenderer.State> {

	public static class State extends BlockEntityRenderState {
		BlockState toolbox = Blocks.AIR.defaultBlockState();
		DyeColor color = DyeColor.BROWN;
		float yRot;
		float lidAngle;
		float drawerOffset;
	}

	public ToolboxRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ToolboxBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.toolbox = be.getBlockState();
		state.color = be.getColor();
		state.yRot = -be.getBlockState()
			.getValue(ToolboxBlock.FACING)
			.getOpposite()
			.toYRot();
		state.lidAngle = be.lid.getValue(partialTicks);
		state.drawerOffset = be.drawers.getValue(partialTicks);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		BlockState blockState = state.toolbox;
		CachedBuffers.partial(AllPartialModels.TOOLBOX_LIDS.get(state.color), blockState)
			.center()
			.rotateYDegrees(state.yRot)
			.uncenter()
			.translate(0, 6 / 16f, 12 / 16f)
			.rotateXDegrees(135 * state.lidAngle)
			.translate(0, -6 / 16f, -12 / 16f)
			.light(state.lightCoords)
			.submit(ms, buffer);

		for (int offset : Iterate.zeroAndOne)
			CachedBuffers.partial(AllPartialModels.TOOLBOX_DRAWER, blockState)
				.center()
				.rotateYDegrees(state.yRot)
				.uncenter()
				.translate(0, offset * 1 / 8f, -state.drawerOffset * .175f * (2 - offset))
				.light(state.lightCoords)
				.submit(ms, buffer);
	}

}
