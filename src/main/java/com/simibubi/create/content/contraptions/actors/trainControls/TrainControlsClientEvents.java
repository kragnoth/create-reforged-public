package com.simibubi.create.content.contraptions.actors.trainControls;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.utility.CameraDistanceModifier;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class TrainControlsClientEvents {

	@SubscribeEvent
	static void onTickPre(ClientTickEvent.Pre event) {
		if (isGameActive())
			ControlsHandler.tick();
	}

	@SubscribeEvent
	static void onTickPost(ClientTickEvent.Post event) {
		if (isGameActive())
			TrainHUD.tick();
	}

	@SubscribeEvent
	static void onUnload(LevelEvent.Unload event) {
		if (event.getLevel()
			.isClientSide())
			ControlsHandler.levelUnloaded(event.getLevel());
	}

	@SubscribeEvent
	static void onMouseScrolled(InputEvent.MouseScrollingEvent event) {
		if (Minecraft.getInstance().screen != null)
			return;
		if (TrainHUD.onScroll(event.getScrollDeltaY()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	static void onMount(EntityMountEvent event) {
		if (event.getEntityMounting() != Minecraft.getInstance().player)
			return;

		if (event.isDismounting()) {
			CameraDistanceModifier.reset();
			return;
		}

		if (!event.isMounting() || !(event.getEntityBeingMounted() instanceof CarriageContraptionEntity))
			return;

		CameraDistanceModifier.zoomOut();
	}

	@SubscribeEvent
	static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, Create.asResource("train_hud"), TrainHUD.OVERLAY);
	}

	private static boolean isGameActive() {
		return Minecraft.getInstance().level != null && Minecraft.getInstance().player != null;
	}

}
