package com.simibubi.create.content.schematics;

import com.simibubi.create.Create;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Create.ID)
public class SchematicEvents {

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		Create.SCHEMATIC_RECEIVER.tick();
	}

	@SubscribeEvent
	public static void serverStopping(ServerStoppingEvent event) {
		Create.SCHEMATIC_RECEIVER.shutdown();
	}
}
