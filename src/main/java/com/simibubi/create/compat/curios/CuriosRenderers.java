package com.simibubi.create.compat.curios;

import com.simibubi.create.AllItems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class CuriosRenderers {
	static void init(IEventBus modEventBus) {
		modEventBus.addListener(FMLClientSetupEvent.class,
			event -> ICurioRenderer.register(AllItems.GOGGLES.get(), GogglesCurioRenderer::new));
	}
}
