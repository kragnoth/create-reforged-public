package com.simibubi.create.content.redstone.link.controller;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import net.createmod.catnip.api.math.AngleHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class LecternControllerRenderer
	implements BlockEntityRenderer<LecternControllerBlockEntity, LecternControllerRenderer.State> {

	private final ItemModelResolver itemModelResolver;

	public static class State extends BlockEntityRenderState {
		final ItemStackRenderState controller = new ItemStackRenderState();
		Direction facing = Direction.NORTH;
	}

	public LecternControllerRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(LecternControllerBlockEntity be, State state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.facing = be.getBlockState()
			.getValue(LecternControllerBlock.FACING);
		boolean active = be.hasUser();
		boolean renderDepression = Minecraft.getInstance().player != null && be.isUsedBy(Minecraft.getInstance().player);
		ClientLevel level = be.getLevel() instanceof ClientLevel cl ? cl : null;
		LinkedControllerItemModel.updateInLectern(itemModelResolver, state.controller,
			new ItemStack(AllItems.LINKED_CONTROLLER.get()), level, active, renderDepression);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		ms.pushPose();
		ms.translate(0.5, 1.45, 0.5);
		ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(state.facing) - 90));
		ms.translate(0.28, 0, 0);
		ms.mulPose(Axis.ZP.rotationDegrees(-22.0f));
		state.controller.submit(ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		ms.popPose();
	}
}
