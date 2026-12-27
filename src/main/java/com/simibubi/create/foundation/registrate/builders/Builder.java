package com.simibubi.create.foundation.registrate.builders;

import java.util.function.Consumer;
import java.util.function.Function;

import com.simibubi.create.foundation.registrate.AbstractRegistrate;
import com.simibubi.create.foundation.registrate.util.entry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface Builder<R, T extends R, P, S extends Builder<R, T, P, S>> {

	RegistryEntry<R, T> register();

	AbstractRegistrate<?> getOwner();

	P getParent();

	String getName();

	ResourceKey<? extends Registry<R>> getRegistryKey();

	S onRegister(Consumer<? super T> callback);

	@SuppressWarnings("unchecked")
	default <R2, T2 extends R2, P2, S2 extends Builder<R2, T2, P2, S2>> S2 transform(Function<S, S2> transformer) {
		return transformer.apply((S) this);
	}

	default P build() {
		register();
		return getParent();
	}

}
