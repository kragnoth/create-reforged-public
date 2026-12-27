package com.simibubi.create.content.contraptions.actors.trainControls;

import com.simibubi.create.Create;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Create.ID)
public class TrainControlsEvents {

	@SubscribeEvent
	static void onLevelTick(LevelTickEvent.Post event) {
		if (!event.getLevel()
			.isClientSide())
			ControlsServerHandler.tick(event.getLevel());
	}

}
