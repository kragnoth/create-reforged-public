package com.simibubi.create.content.equipment.potatoCannon;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PotatoProjectileRenderer
	extends EntityRenderer<PotatoProjectileEntity, PotatoProjectileRenderer.PotatoProjectileState> {

	private final ItemModelResolver itemModelResolver;

	public PotatoProjectileRenderer(EntityRendererProvider.Context context) {
		super(context);
		itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public PotatoProjectileState createRenderState() {
		return new PotatoProjectileState();
	}

	@Override
	public void extractRenderState(PotatoProjectileEntity entity, PotatoProjectileState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.item.clear();
		ItemStack stack = entity.getItem();
		if (stack.isEmpty() || entity.getProjectileType() == null)
			return;
		itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.GROUND, entity.level(), null, 0);
		PoseStack ms = new PoseStack();
		ms.translate(0, entity.getBoundingBox()
			.getYsize() / 2 - 1 / 8f, 0);
		entity.getRenderMode()
			.transform(ms, entity, partialTicks);
		state.pose.set(ms.last()
			.pose());
	}

	@Override
	public void submit(PotatoProjectileState state, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		if (state.item.isEmpty())
			return;
		ms.pushPose();
		ms.mulPose(state.pose);
		state.item.submit(ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		ms.popPose();
	}

	public static class PotatoProjectileState extends EntityRenderState {
		final ItemStackRenderState item = new ItemStackRenderState();
		final Matrix4f pose = new Matrix4f();
	}

}
