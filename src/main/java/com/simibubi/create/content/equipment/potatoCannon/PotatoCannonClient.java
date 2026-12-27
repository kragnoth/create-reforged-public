package com.simibubi.create.content.equipment.potatoCannon;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.render.PartialItemModel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class PotatoCannonClient {

	public static final PotatoCannonRenderHandler RENDER_HANDLER = new PotatoCannonRenderHandler();

	@SubscribeEvent
	static void registerItemModel(RegisterItemModelsEvent event) {
		PartialItemModel.register(event, Create.asResource("potato_cannon"), PotatoCannonClient::renderItem);
	}

	@SubscribeEvent
	static void registerExtensions(RegisterClientExtensionsEvent event) {
		RENDER_HANDLER.registerListeners(NeoForge.EVENT_BUS);
		event.registerItem(new IClientItemExtensions() {
			@Override
			public @Nullable ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
				return entity.swinging ? null : ArmPose.CROSSBOW_HOLD;
			}
		}, AllItems.POTATO_CANNON.get());
	}

	@SubscribeEvent
	static void registerDecorations(RegisterItemDecorationsEvent event) {
		event.register(AllItems.POTATO_CANNON.get(), PotatoCannonClient::drawAmmo);
	}

	private static boolean drawAmmo(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
		LocalPlayer player = Minecraft.getInstance().player;
		PotatoCannonItem.Ammo ammo = player == null ? null : PotatoCannonItem.getAmmo(player, stack);
		if (ammo == null)
			return false;
		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(x, y + 8);
		graphics.pose()
			.scale(.5f, .5f);
		graphics.item(ammo.stack(), 0, 0);
		graphics.pose()
			.popMatrix();
		return false;
	}

	private static void renderItem(PartialItemModel.Frame frame, PoseStack ms) {
		LocalPlayer player = Minecraft.getInstance().player;
		float angle = AnimationTickHolder.getRenderTime() * -2.5f;

		if (player != null) {
			boolean inMainHand = player.getMainHandItem() == frame.stack();
			boolean inOffHand = player.getOffhandItem() == frame.stack();
			if (inMainHand || inOffHand) {
				boolean leftHanded = player.getMainArm() == HumanoidArm.LEFT;
				float speed = RENDER_HANDLER.getAnimation(inMainHand ^ leftHanded, AnimationTickHolder.getPartialTicks());
				angle += 360 * Mth.clamp(speed * 5, 0, 1);
			}
		}

		float offset = .5f / 16;
		ms.pushPose();
		ms.translate(0, offset, 0);
		ms.mulPose(Axis.ZP.rotationDegrees(angle % 360));
		ms.translate(0, -offset, 0);
		frame.part(AllPartialModels.POTATO_CANNON_COG, ms);
		ms.popPose();
	}

}
