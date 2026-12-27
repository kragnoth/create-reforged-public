package com.simibubi.create.content.trains;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.bogey.BogeyBlockEntityRenderer;
import com.simibubi.create.content.trains.entity.CarriageCouplingRenderer;
import com.simibubi.create.content.trains.entity.TrainRelocatorClient;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class TrainsClientEvents {

	@SubscribeEvent
	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.BOGEY.get(), BogeyBlockEntityRenderer::new);
	}

	@SubscribeEvent
	static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(AllParticleTypes.CUBE.get(), CubeParticle.Factory::new);
	}

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null)
			return;
		TrainRelocatorClient.clientTick();
	}

	@SubscribeEvent
	static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
		if (event.isUseItem())
			TrainRelocatorClient.onClicked(event);
	}

	@SubscribeEvent
	static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
		CarriageCouplingRenderer.renderAll(event);
	}
}
