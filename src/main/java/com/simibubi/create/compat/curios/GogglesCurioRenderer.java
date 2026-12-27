package com.simibubi.create.compat.curios;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class GogglesCurioRenderer implements ICurioRenderer {

	@Override
	public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack,
		SlotContext slotContext, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S renderState,
		RenderLayerParent<S, M> renderLayerParent, EntityRendererProvider.Context context, float yRotation,
		float xRotation) {
		M model = renderLayerParent.getModel();
		if (!(model instanceof HeadedModel headed))
			return;
		Minecraft mc = Minecraft.getInstance();
		ItemStackRenderState item = new ItemStackRenderState();
		mc.getItemModelResolver()
			.updateForTopItem(item, stack, ItemDisplayContext.HEAD, mc.level, null, 0);
		if (item.isEmpty())
			return;

		poseStack.pushPose();
		model.root()
			.translateAndRotate(poseStack);
		headed.translateToHead(poseStack);
		CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
		if (!slotContext.entity()
			.getItemBySlot(EquipmentSlot.HEAD)
			.isEmpty())
			poseStack.scale(1.1f, 1.1f, 1.1f);
		item.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, renderState.outlineColor);
		poseStack.popPose();
	}
}
