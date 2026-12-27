package com.simibubi.create.content.logistics.packagerLink;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.displayLink.LinkBulbRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class LogisticsClientEvents {

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		LogisticallyLinkedClientHandler.tick();
	}

	@SubscribeEvent
	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PACKAGER_LINK.get(), LinkBulbRenderer::new);
	}

	@SubscribeEvent
	static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(AllParticleTypes.WIFI.get(), WiFiParticle.Factory::new);
	}

}
