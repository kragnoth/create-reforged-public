package com.simibubi.create.content.equipment.blueprint;

import org.joml.Matrix3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.data.Couple;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class BlueprintRenderer extends EntityRenderer<BlueprintEntity, BlueprintRenderer.State> {

	public static class State extends EntityRenderState {
		int size = 1;
		float yRot;
		float xRot;
		@Nullable
		ItemStackRenderState[] items = new ItemStackRenderState[0];
	}

	private final ItemModelResolver itemModelResolver;

	public BlueprintRenderer(EntityRendererProvider.Context context) {
		super(context);
		itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BlueprintEntity entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.size = entity.size;
		state.yRot = entity.getYRot(partialTicks);
		state.xRot = entity.getXRot();
		state.items = new ItemStackRenderState[state.size * state.size * 2];
		for (int i = 0; i < state.size * state.size; i++) {
			Couple<ItemStack> display = entity.getSection(i)
				.getDisplayItems();
			state.items[i * 2] = item(display.getFirst(), entity);
			state.items[i * 2 + 1] = item(display.getSecond(), entity);
		}
	}

	private @Nullable ItemStackRenderState item(ItemStack stack, BlueprintEntity entity) {
		if (stack.isEmpty())
			return null;
		ItemStackRenderState item = new ItemStackRenderState();
		itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.GUI, entity.level(), null, 0);
		return item;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		Partial model = state.size == 3 ? AllPartialModels.CRAFTING_BLUEPRINT_3x3
			: state.size == 2 ? AllPartialModels.CRAFTING_BLUEPRINT_2x2 : AllPartialModels.CRAFTING_BLUEPRINT_1x1;
		int light = state.lightCoords;
		CachedBuffers.partial(model, Blocks.AIR.defaultBlockState())
			.rotateYDegrees(-state.yRot)
			.rotateXDegrees(90.0F + state.xRot)
			.translate(state.size == 2 ? 0 : -.5, -1 / 32f, state.size == 2 ? -1 : -.5)
			.disableDiffuse()
			.light(light)
			.submit(ms, collector);
		super.submit(state, ms, collector, camera);

		float normalXRot = -15;
		int blockLight = light >> 4 & 0xf;
		int skyLight = light >> 20 & 0xf;
		boolean vertical = state.xRot != 0;
		if (state.xRot == -90)
			normalXRot = -45;
		else if (state.xRot == 90 || state.yRot % 180 != 0) {
			blockLight /= 1.35;
			skyLight /= 1.35;
		}
		int itemLight = skyLight << 20 | blockLight << 4;

		ms.pushPose();
		ms.mulPose(Axis.YP.rotationDegrees(vertical ? 0 : -state.yRot));
		ms.mulPose(Axis.XP.rotationDegrees(normalXRot));
		Matrix3f normal = new Matrix3f(ms.last()
			.normal());
		ms.popPose();

		ms.pushPose();
		ms.mulPose(Axis.YP.rotationDegrees(-state.yRot));
		ms.mulPose(Axis.XP.rotationDegrees(state.xRot));
		float corner = state.size == 3 ? -1 : 0;
		ms.translate(corner, corner, 1 / 32f + .001f);
		for (int i = 0; i < state.items.length; i++) {
			ItemStackRenderState item = state.items[i];
			if (item == null)
				continue;
			int section = i / 2;
			ms.pushPose();
			ms.translate(section % state.size, Mth.floor(section / (float) state.size), 0);
			ms.scale(.5f, .5f, 1 / 1024f);
			if (i % 2 == 1) {
				ms.translate(0.325f, -0.325f, 1);
				ms.scale(.625f, .625f, 1);
			}
			ms.last()
				.normal()
				.set(normal);
			item.submit(ms, collector, itemLight, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();
		}
		ms.popPose();
	}

}
