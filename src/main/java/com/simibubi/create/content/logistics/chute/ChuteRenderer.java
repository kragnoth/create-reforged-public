package com.simibubi.create.content.logistics.chute;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.chute.ChuteBlock.Shape;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ChuteRenderer implements BlockEntityRenderer<ChuteBlockEntity, ChuteRenderer.State> {

	private final ItemModelResolver itemModelResolver;

	public ChuteRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	public static class State extends BlockEntityRenderState {
		public boolean hasItem;
		public boolean box;
		public final ItemStackRenderState item = new ItemStackRenderState();
		public float itemPosition;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ChuteBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.hasItem = false;
		if (be.item.isEmpty())
			return;
		BlockState blockState = be.getBlockState();
		if (!(blockState.getBlock() instanceof ChuteBlock) || blockState.getValue(ChuteBlock.FACING) != Direction.DOWN)
			return;
		state.itemPosition = be.itemPosition.getValue(partialTicks);
		if (blockState.getValue(ChuteBlock.SHAPE) != Shape.WINDOW
			&& (be.bottomPullDistance == 0 || state.itemPosition > .5f))
			return;
		state.hasItem = true;
		state.box = PackageItem.isPackage(be.item);
		itemModelResolver.updateForTopItem(state.item, be.item, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.hasItem)
			submitItem(state.item, state.box, state.itemPosition, ms, collector, state.lightCoords);
	}

	static void submitItem(ItemStackRenderState item, boolean box, float itemPosition, PoseStack ms,
		SubmitNodeCollector collector, int light) {
		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		float itemScale = .5f;
		ms.translate(0, -.5 + itemPosition, 0);
		if (box) {
			ms.scale(1.5f, 1.5f, 1.5f);
		} else {
			ms.scale(itemScale, itemScale, itemScale);
			ms.mulPose(Axis.XP.rotationDegrees(itemPosition * 180));
			ms.mulPose(Axis.YP.rotationDegrees(itemPosition * 180));
		}
		item.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
		ms.popPose();
	}

	@Override
	public AABB getRenderBoundingBox(ChuteBlockEntity be) {
		return new AABB(be.getBlockPos()).expandTowards(0, -3, 0);
	}

}
