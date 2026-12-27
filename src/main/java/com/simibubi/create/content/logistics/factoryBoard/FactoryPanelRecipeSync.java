package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.Create;

import net.minecraft.world.item.crafting.RecipeType;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber(modid = Create.ID)
class FactoryPanelRecipeSync {

	@SubscribeEvent
	static void onDatapackSync(OnDatapackSyncEvent event) {
		event.sendRecipes(RecipeType.CRAFTING);
	}

}
