package com.simibubi.create.content.contraptions.minecart;

import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class MinecartClientEvents {

	@SubscribeEvent
	public static void onTickPost(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		Level world = mc.level;
		if (world == null || mc.player == null)
			return;
		CapabilityMinecartController.tick(world);
		CouplingPhysics.tick(world);
		CouplingHandlerClient.tick();
		CouplingRenderer.tickDebugModeRenders();
	}

	@SubscribeEvent
	public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
		CouplingRenderer.renderAll(event);
	}
}
