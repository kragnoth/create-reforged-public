package com.simibubi.create.content.logistics.packagerLink;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Create.ID)
public class LogisticsEvents {

	@SubscribeEvent
	public static void onLoadWorld(LevelEvent.Load event) {
		Create.LOGISTICS.levelLoaded(event.getLevel());
	}

	@SubscribeEvent
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		StockTickerBlockEntity.registerCapabilities(event);
	}

	@SubscribeEvent
	public static void onLevelTick(LevelTickEvent.Post event) {
		if (!event.getLevel().isClientSide())
			Create.LOGISTICS.tick(event.getLevel());
	}

}
