package com.simibubi.create.content.equipment.zapper.terrainzapper;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.zapper.ZapperItem;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler;
import com.simibubi.create.foundation.item.render.PartialItemModel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.networking.LeftClickPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class WorldshaperClient {

	public static final ZapperRenderHandler RENDER_HANDLER = new ZapperRenderHandler();

	@SubscribeEvent
	static void registerItemModel(RegisterItemModelsEvent event) {
		PartialItemModel.register(event, Create.asResource("handheld_worldshaper"), WorldshaperClient::renderItem);
	}

	@SubscribeEvent
	static void registerExtensions(RegisterClientExtensionsEvent event) {
		RENDER_HANDLER.registerListeners(NeoForge.EVENT_BUS);
		event.registerItem(new IClientItemExtensions() {
			@Override
			public @Nullable ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
				return entity.swinging ? null : ArmPose.CROSSBOW_HOLD;
			}
		}, AllItems.WORLDSHAPER.get());
	}

	@SubscribeEvent
	static void registerDecorations(RegisterItemDecorationsEvent event) {
		event.register(AllItems.WORLDSHAPER.get(), WorldshaperClient::drawBlockUsed);
	}

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.player != null)
			WorldshaperRenderHandler.tick();
	}

	@SubscribeEvent
	static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
		if (event.getItemStack()
			.getItem() instanceof ZapperItem)
			ClientPacketDistributor.sendToServer(LeftClickPacket.INSTANCE);
	}

	private static boolean drawBlockUsed(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
		BlockState used = stack.get(AllDataComponents.SHAPER_BLOCK_USED.get());
		if (used == null)
			return false;
		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(x, y + 8);
		graphics.pose()
			.scale(.5f, .5f);
		graphics.fakeItem(new ItemStack(used.getBlock()), 0, 0);
		graphics.pose()
			.popMatrix();
		return false;
	}

	private static void renderItem(PartialItemModel.Frame frame, PoseStack ms) {
		LocalPlayer player = Minecraft.getInstance().player;
		float worldTime = AnimationTickHolder.getRenderTime() / 20;
		boolean mainHand = player != null && player.getMainHandItem() == frame.stack();
		boolean offHand = player != null && player.getOffhandItem() == frame.stack();
		float animation = 0;
		if (mainHand || offHand) {
			boolean leftHanded = player.getMainArm() == HumanoidArm.LEFT;
			animation = Mth.clamp(
				RENDER_HANDLER.getAnimation(mainHand ^ leftHanded, AnimationTickHolder.getPartialTicks()) * 5, 0, 1);
		}

		float multiplier = mainHand || offHand ? animation : Mth.sin(worldTime * 5);
		int intensity = (int) (15 * Mth.clamp(multiplier, 0, 1));
		int glowLight = intensity << 4 | Math.max(intensity, 4) << 20;
		frame.part(AllPartialModels.WORLDSHAPER_CORE, ms, glowLight, null);
		frame.part(AllPartialModels.WORLDSHAPER_CORE_GLOW, ms, glowLight, Sheets.translucentBlockItemSheet());

		float angle = (worldTime * -25 + 360 * animation) % 360;
		float offset = -.155f;
		ms.pushPose();
		ms.translate(0, offset, 0);
		ms.mulPose(Axis.ZP.rotationDegrees(angle));
		ms.translate(0, -offset, 0);
		frame.part(AllPartialModels.WORLDSHAPER_ACCELERATOR, ms);
		ms.popPose();
	}

}
