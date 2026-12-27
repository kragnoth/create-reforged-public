package com.simibubi.create.content.equipment.armor;

import com.google.common.reflect.TypeToken;
import com.simibubi.create.Create;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public final class NetheriteDivingClient {

	@SubscribeEvent
	public static void hideFireOverlay(RenderBlockScreenEffectEvent event) {
		if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE
			&& NetheriteDivingHandler.wearsFullSet(event.getPlayer()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
		event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
			(entity, state) -> {
				if (state.displayFireAnimation && NetheriteDivingHandler.wearsFullSet(entity))
					state.displayFireAnimation = false;
			});
	}
}
