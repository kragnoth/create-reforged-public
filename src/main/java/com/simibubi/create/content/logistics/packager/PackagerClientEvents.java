package com.simibubi.create.content.logistics.packager;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.utility.TickBasedCache;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class PackagerClientEvents {

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		TickBasedCache.clientTick();
	}

	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PACKAGER.get(), PackagerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.REPACKAGER.get(), PackagerRenderer::new);
	}
}
