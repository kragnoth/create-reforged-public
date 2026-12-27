package com.simibubi.create.content.trains;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.track.CurvedTrackInteraction;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.content.trains.track.TrackPlacement;
import com.simibubi.create.content.trains.track.TrackPlacementOverlay;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.TrackTargetingClient;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class TrackClientEvents {

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null)
			return;
		TrackBlockOutline.pickCurves();
		CreateClient.RAILWAYS.clientTick();
		TrackTargetingClient.clientTick();
		TrackPlacement.clientTick();
		CurvedTrackInteraction.clientTick();
	}

	@SubscribeEvent
	static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		CreateClient.RAILWAYS.cleanUp();
	}

	@SubscribeEvent
	static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null || mc.level == null)
			return;
		TrackBlockOutline.pickCurves();
		if (CurvedTrackInteraction.onClickInput(event))
			event.setCanceled(true);
	}

	@SubscribeEvent
	static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null)
			return;
		PoseStack ms = event.getPoseStack();
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		TrackBlockOutline.drawCurveSelection(ms, event.getSubmitNodeCollector(), camera);
		TrackTargetingClient.render(ms, event.getSubmitNodeCollector(), camera);
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	public static class TrackClientModEvents {
		@SubscribeEvent
		static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerBlockEntityRenderer(AllBlockEntityTypes.TRACK.get(), TrackRenderer::new);
		}

		@SubscribeEvent
		static void registerGuiLayers(RegisterGuiLayersEvent event) {
			event.registerAbove(VanillaGuiLayers.HOTBAR, Create.asResource("track_placement"),
				TrackPlacementOverlay.INSTANCE);
		}
	}

}
