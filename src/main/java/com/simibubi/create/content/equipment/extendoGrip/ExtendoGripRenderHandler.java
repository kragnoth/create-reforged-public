package com.simibubi.create.content.equipment.extendoGrip;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.render.PartialItemModel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class ExtendoGripRenderHandler {

	public static float mainHandAnimation;
	public static float lastMainHandAnimation;
	public static AllPartialModels.Partial pose = AllPartialModels.DEPLOYER_HAND_PUNCHING;

	@SubscribeEvent
	static void registerItemModel(RegisterItemModelsEvent event) {
		PartialItemModel.register(event, Create.asResource("extendo_grip"), ExtendoGripItemRenderer::render);
	}

	static float getAnimation() {
		return Mth.lerp(AnimationTickHolder.getPartialTicks(), lastMainHandAnimation, mainHandAnimation);
	}

	@SubscribeEvent
	static void tick(ClientTickEvent.Post event) {
		lastMainHandAnimation = mainHandAnimation;
		mainHandAnimation *= Mth.clamp(mainHandAnimation, 0.8f, 0.99f);

		pose = AllPartialModels.DEPLOYER_HAND_PUNCHING;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null && player.getOffhandItem()
			.is(AllItems.EXTENDO_GRIP.get()) && isBlock(player.getMainHandItem()))
			pose = AllPartialModels.DEPLOYER_HAND_HOLDING;
	}

	private static boolean isBlock(ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem))
			return false;
		ItemStackRenderState state = new ItemStackRenderState();
		Minecraft.getInstance()
			.getItemModelResolver()
			.updateForTopItem(state, stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, null, null, 0);
		return !state.isEmpty() && state.usesBlockLight();
	}

	@SubscribeEvent
	public static void onRenderPlayerHand(RenderHandEvent event) {
		ItemStack heldItem = event.getItemStack();
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null)
			return;

		ItemStack offhandItem = player.getOffhandItem();
		boolean notInOffhand = !offhandItem.is(AllItems.EXTENDO_GRIP.get());
		if (notInOffhand && !heldItem.is(AllItems.EXTENDO_GRIP.get()))
			return;

		event.setCanceled(true);
		if (event.getHand() != InteractionHand.MAIN_HAND)
			return;

		boolean rightHand = player.getMainArm() == HumanoidArm.RIGHT;
		PoseStack ms = event.getPoseStack();
		float flip = rightHand ? 1.0F : -1.0F;
		float swingProgress = event.getSwingProgress();
		boolean blockItem = heldItem.getItem() instanceof BlockItem;
		float equipProgress = blockItem ? 0 : event.getEquipProgress() / 4;

		if (1 - swingProgress > mainHandAnimation && swingProgress > 0)
			mainHandAnimation = 0.95f;
		float animation = getAnimation();
		animation = animation * animation * animation;

		ms.pushPose();
		ms.translate(flip * (0.64000005F - .1f), -0.4F + equipProgress * -0.6F, -0.71999997F + .3f);

		ms.pushPose();
		ms.mulPose(Axis.YP.rotationDegrees(flip * 75.0F));
		ms.translate(flip * -1.0F, 3.6F, 3.5F);
		ms.mulPose(Axis.ZP.rotationDegrees(flip * 120));
		ms.mulPose(Axis.XP.rotationDegrees(200));
		ms.mulPose(Axis.YP.rotationDegrees(flip * -135.0F));
		ms.translate(flip * 5.6F, 0.0F, 0.0F);
		ms.mulPose(Axis.YP.rotationDegrees(flip * 40.0F));
		ms.translate(flip * 0.05f, -0.3f, -0.3f);

		var playerRenderer = mc.getEntityRenderDispatcher()
			.getPlayerRenderer(player);
		Identifier skin = player.getSkin()
			.body()
			.texturePath();
		if (rightHand)
			playerRenderer.renderRightHand(ms, event.getSubmitNodeCollector(), event.getPackedLight(), skin,
				player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), player);
		else
			playerRenderer.renderLeftHand(ms, event.getSubmitNodeCollector(), event.getPackedLight(), skin,
				player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), player);
		ms.popPose();

		ms.pushPose();
		ms.translate(flip * -0.1f, 0, -0.3f);
		ItemInHandRenderer firstPersonRenderer = mc.getEntityRenderDispatcher()
			.getItemInHandRenderer();
		ItemDisplayContext transform =
			rightHand ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
		firstPersonRenderer.renderItem(player, notInOffhand ? heldItem : offhandItem, transform, ms,
			event.getSubmitNodeCollector(), event.getPackedLight());

		if (!notInOffhand) {
			PartialItemModel.applyTransform(offhandItem, transform, ms);
			ms.translate(flip * -.05f, .15f, -1.2f);
			ms.translate(0, 0, -animation * 2.25f);
			if (isBlock(heldItem)) {
				ms.mulPose(Axis.YP.rotationDegrees(flip * 45));
				ms.translate(flip * 0.15f, -0.15f, -.05f);
				ms.scale(1.25f, 1.25f, 1.25f);
			}
			firstPersonRenderer.renderItem(player, heldItem, transform, ms, event.getSubmitNodeCollector(),
				event.getPackedLight());
		}

		ms.popPose();
		ms.popPose();
	}

}
