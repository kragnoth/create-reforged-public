package com.simibubi.create.content.equipment.bell;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.phys.Vec3;

public class BellRenderer<BE extends AbstractBellBlockEntity> implements BlockEntityRenderer<BE, BellRenderer.State> {

	public static class State extends BlockEntityRenderState {
		float swing;
		float yRot;
		@Nullable Direction swingAxis;
	}

	private final AllPartialModels.Partial model;

	public BellRenderer(AllPartialModels.Partial model) {
		this.model = model;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BE be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.swingAxis = be.isRinging && be.ringDirection.getAxis()
			.isHorizontal() ? be.ringDirection.getCounterClockWise() : null;
		state.swing = getSwingAngle(be.ringingTicks + partialTicks);

		BlockState blockState = be.getBlockState();
		BellAttachType attachment = blockState.getValue(BellBlock.ATTACHMENT);
		state.yRot = AngleHelper.horizontalAngle(blockState.getValue(BellBlock.FACING));
		if (attachment == BellAttachType.SINGLE_WALL || attachment == BellAttachType.DOUBLE_WALL)
			state.yRot += 90;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		SuperByteBuffer bell = CachedBuffers.partial(model, Blocks.AIR.defaultBlockState());
		if (state.swingAxis != null)
			bell.rotateCentered(state.swing, state.swingAxis);
		bell.rotateCentered(AngleHelper.rad(state.yRot), Direction.UP)
			.light(state.lightCoords)
			.submit(ms, buffer);
	}

	public static float getSwingAngle(float time) {
		float t = time / 1.5f;
		return 1.2f * Mth.sin(t / (float) Math.PI) / (2.5f + t / 3.0f);
	}

}
