package com.simibubi.create.content.trains.station;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllMapDecorationTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfoReloadListener;
import com.simibubi.create.foundation.map.StationMapDecorationRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.map.RegisterMapDecorationRenderersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class TrainStationClient {

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TRACK_STATION.get(), StationRenderer::new);
	}

	@SubscribeEvent
	public static void registerMapDecorations(RegisterMapDecorationRenderersEvent event) {
		event.register(AllMapDecorationTypes.STATION_MAP_DECORATION.value(), new StationMapDecorationRenderer());
	}

	@SubscribeEvent
	public static void registerReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(Create.asResource("train_hat_info"), TrainHatInfoReloadListener.LISTENER);
	}

}
