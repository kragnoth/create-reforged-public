package com.simibubi.create.foundation.registrate.util.entry;

import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;

public class RegistryEntry<R, T extends R> extends DeferredHolder<R, T> {

	public RegistryEntry(ResourceKey<R> key) {
		super(key);
	}

}
