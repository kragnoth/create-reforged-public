package com.simibubi.create.content.trains.bogey;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BogeyBlockEntityRenderer<T extends AbstractBogeyBlockEntity>
	implements BlockEntityRenderer<T, BogeyBlockEntityRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public @Nullable BogeyStyle style;
		public @Nullable BogeySize size;
		public @Nullable CompoundTag bogeyData;
		public float angle;
		public float partialTicks;
		public boolean axisX;
	}

	public BogeyBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T be, State state, float partialTicks, Vec3 cameraPos,
		ModelFeatureRenderer.@Nullable CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumbling);
		state.style = null;
		BlockState blockState = be.getBlockState();
		if (!(blockState.getBlock() instanceof AbstractBogeyBlock<?> bogey))
			return;
		state.style = be.getStyle();
		state.size = bogey.getSize();
		state.bogeyData = be.getBogeyData();
		state.angle = be.getVirtualAngle(partialTicks);
		state.partialTicks = partialTicks;
		state.axisX = blockState.getValue(AbstractBogeyBlock.AXIS) == Direction.Axis.X;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.style == null || state.size == null)
			return;
		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		if (state.axisX)
			ms.mulPose(Axis.YP.rotationDegrees(90));
		state.style.render(state.size, state.partialTicks, ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY,
			state.angle, state.bogeyData, false);
		ms.popPose();
	}

	@Override
	public AABB getRenderBoundingBox(T be) {
		return be.getRenderBoundingBox();
	}
}
