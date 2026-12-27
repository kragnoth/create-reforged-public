package com.simibubi.create.content.logistics.chute;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class SmartChuteRenderer implements BlockEntityRenderer<SmartChuteBlockEntity, SmartChuteRenderer.State> {

	public static class State extends BlockEntityRenderState {
		private final FilteringRenderer.Slots filter = new FilteringRenderer.Slots();
		private final ItemStackRenderState item = new ItemStackRenderState();
		private boolean hasItem;
		private boolean box;
		private float itemPosition;
	}

	private final ItemModelResolver itemModelResolver;

	public SmartChuteRenderer(BlockEntityRendererProvider.Context context) {
		itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SmartChuteBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.filter.extract(be, itemModelResolver, cameraPosition);
		state.itemPosition = be.itemPosition.getValue(partialTicks);
		state.hasItem = !be.item.isEmpty() && state.itemPosition <= 0;
		state.box = PackageItem.isPackage(be.item);
		if (state.hasItem)
			itemModelResolver.updateForTopItem(state.item, be.item, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		state.filter.submit(ms, collector, state.lightCoords);
		if (state.hasItem)
			ChuteRenderer.submitItem(state.item, state.box, state.itemPosition, ms, collector, state.lightCoords);
	}

}
