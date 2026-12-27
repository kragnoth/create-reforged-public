package com.simibubi.create.foundation.events;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import com.simibubi.create.content.equipment.armor.NetheriteDivingHandler;

import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class ClientEvents {

	@SubscribeEvent
	public static void getFogDensity(ViewportEvent.RenderFog event) {
		Entity entity = event.getCamera()
			.entity();
		if (entity.isSpectator())
			return;

		ItemStack divingHelmet = DivingHelmetItem.getWornItem(entity);
		if (divingHelmet.isEmpty())
			return;

		if (event.getType() == FogType.WATER) {
			event.scaleFarPlaneDistance(6.25f);
			FogData fog = event.getFogData();
			fog.skyEnd *= 6.25f;
			fog.cloudEnd *= 6.25f;
			return;
		}

		if (event.getType() != FogType.LAVA || !NetheriteDivingHandler.isNetheriteDivingHelmet(divingHelmet))
			return;

		event.setNearPlaneDistance(-4.0f);
		event.setFarPlaneDistance(20.0f);
		FogData fog = event.getFogData();
		fog.skyEnd = 20.0f;
		fog.cloudEnd = 20.0f;
	}

}
