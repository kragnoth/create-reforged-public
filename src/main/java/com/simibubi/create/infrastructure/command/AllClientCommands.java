package com.simibubi.create.infrastructure.command;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.CameraDistanceModifier;

import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class AllClientCommands {

	@SubscribeEvent
	static void registerCommands(RegisterClientCommandsEvent event) {
		event.getDispatcher()
			.register(Commands.literal("create")
				.then(OverlayConfigCommand.register())
				.then(FixLightingCommand.register())
				.then(Commands.literal("util")
					.then(ClearBufferCacheCommand.register())
					.then(CameraDistanceCommand.register())
					.then(CameraAngleCommand.register())));
	}

	@SubscribeEvent
	static void onTick(ClientTickEvent.Post event) {
		CameraDistanceModifier.tick();
		CameraAngleAnimationService.tick();
	}

	@SubscribeEvent
	static void onLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
		CameraDistanceModifier.reset();
	}

	@SubscribeEvent
	static void onCameraDistance(CalculateDetachedCameraDistanceEvent event) {
		event.setDistance(event.getDistance() * CameraDistanceModifier.getMultiplier());
	}

	@SubscribeEvent
	static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
		float partialTicks = AnimationTickHolder.getPartialTicks();
		if (CameraAngleAnimationService.isYawAnimating())
			event.setYaw(CameraAngleAnimationService.getYaw(partialTicks));
		if (CameraAngleAnimationService.isPitchAnimating())
			event.setPitch(CameraAngleAnimationService.getPitch(partialTicks));
	}

}
