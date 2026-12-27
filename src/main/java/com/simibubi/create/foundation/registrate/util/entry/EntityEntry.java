package com.simibubi.create.foundation.registrate.util.entry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class EntityEntry<T extends Entity> extends RegistryEntry<EntityType<?>, EntityType<T>> {

	public EntityEntry(ResourceKey<EntityType<?>> key) {
		super(key);
	}

}
