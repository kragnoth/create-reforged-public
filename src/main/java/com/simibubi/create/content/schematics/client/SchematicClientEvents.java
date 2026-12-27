package com.simibubi.create.content.schematics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;

import net.createmod.catnip.api.client.render.DefaultSuperRenderTypeBuffer;
import net.createmod.catnip.api.client.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class SchematicClientEvents {

	private static boolean inGame() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level != null && mc.player != null;
	}

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		if (!inGame())
			return;
		CreateClient.SCHEMATIC_SENDER.tick();
		CreateClient.SCHEMATIC_AND_QUILL_HANDLER.tick();
		CreateClient.SCHEMATIC_HANDLER.tick();
	}

	@SubscribeEvent
	public static void onKeyInput(InputEvent.Key event) {
		if (inGame() && Minecraft.getInstance().screen == null)
			CreateClient.SCHEMATIC_HANDLER.onKeyInput(event.getKey(), event.getAction() != 0);
	}

	@SubscribeEvent
	public static void onMouseScrolled(InputEvent.MouseScrollingEvent event) {
		if (!inGame() || Minecraft.getInstance().screen != null)
			return;
		double delta = event.getScrollDeltaY();
		if (CreateClient.SCHEMATIC_HANDLER.mouseScrolled(delta)
			|| CreateClient.SCHEMATIC_AND_QUILL_HANDLER.mouseScrolled(delta))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onMouseInput(InputEvent.MouseButton.Pre event) {
		if (!inGame() || Minecraft.getInstance().screen != null)
			return;
		int button = event.getButton();
		boolean pressed = event.getAction() != 0;
		if (CreateClient.SCHEMATIC_HANDLER.onMouseInput(button, pressed)
			|| CreateClient.SCHEMATIC_AND_QUILL_HANDLER.onMouseInput(button, pressed))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void registerGuiLayer(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR, Create.asResource("schematic"),
			(graphics, deltaTracker) -> CreateClient.SCHEMATIC_HANDLER.render(graphics, deltaTracker));
	}

	@SubscribeEvent
	public static void onSubmit(SubmitCustomGeometryEvent event) {
		CreateClient.SCHEMATIC_HANDLER.submitHologram(event.getPoseStack(), event.getSubmitNodeCollector(),
			event.getLevelRenderState().cameraRenderState);
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent.AfterTranslucentFeatures event) {
		if (!CreateClient.SCHEMATIC_HANDLER.isActive())
			return;
		PoseStack ms = event.getPoseStack();
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		ms.pushPose();
		SuperRenderTypeBuffer buffer = DefaultSuperRenderTypeBuffer.getInstance();
		CreateClient.SCHEMATIC_HANDLER.renderTools(ms, buffer, camera);
		buffer.draw();
		ms.popPose();
	}

	@SubscribeEvent
	public static void onReload(AddClientReloadListenersEvent event) {
		event.addListener(Create.asResource("schematic_holograms"),
			(net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> CreateClient.SCHEMATIC_HANDLER
				.updateRenderers());
	}
}
