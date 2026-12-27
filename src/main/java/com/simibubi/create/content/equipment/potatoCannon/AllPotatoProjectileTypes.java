package com.simibubi.create.content.equipment.potatoCannon;

import com.simibubi.create.Create;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

public class AllPotatoProjectileTypes {
	public static final ResourceKey<PotatoCannonProjectileType> FALLBACK =
		ResourceKey.create(CreateRegistries.POTATO_PROJECTILE_TYPE, Create.asResource("fallback"));

	public static void register(IEventBus modEventBus) {
		AllPotatoProjectileRenderModes.REGISTER.register(modEventBus);
		AllPotatoProjectileEntityHitActions.REGISTER.register(modEventBus);
		AllPotatoProjectileBlockHitActions.REGISTER.register(modEventBus);
		modEventBus.addListener((DataPackRegistryEvent.NewRegistry event) -> event.dataPackRegistry(
			CreateRegistries.POTATO_PROJECTILE_TYPE, PotatoCannonProjectileType.CODEC, PotatoCannonProjectileType.CODEC));
	}
}
