package com.simibubi.create.content.logistics.packagePort;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class PackagePortRenderer<T extends PackagePortBlockEntity, S extends PackagePortRenderer.State>
	implements BlockEntityRenderer<T, S> {

	public static class State extends BlockEntityRenderState {
		public @Nullable Component name;
		public double distanceSq;
	}

	@Override
	public void extractRenderState(T be, S state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.name = null;
		if (be.addressFilter == null || be.addressFilter.isBlank() || be.isVirtual())
			return;
		HitResult hit = Minecraft.getInstance().hitResult;
		state.distanceSq = cameraPosition.distanceToSqr(Vec3.atCenterOf(be.getBlockPos()));
		if (hit instanceof BlockHitResult bhr && bhr.getBlockPos()
			.equals(be.getBlockPos()) && state.distanceSq < 32 * 32)
			state.name = Component.literal(be.addressFilter);
	}

	@Override
	public void submit(S state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.name != null)
			collector.submitNameTag(ms, new Vec3(.5, 1, .5), 0, state.name, true, state.lightCoords, state.distanceSq,
				camera);
	}
}
