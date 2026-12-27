package com.simibubi.create.foundation.registrate.builders;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.foundation.registrate.AbstractRegistrate;
import com.simibubi.create.foundation.registrate.util.entry.RegistryEntry;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public abstract class AbstractBuilder<R, T extends R, P, S extends AbstractBuilder<R, T, P, S>>
	implements Builder<R, T, P, S> {

	private final AbstractRegistrate<?> owner;
	private final P parent;
	private final String name;
	private final ResourceKey<? extends Registry<R>> registryKey;
	private final List<Consumer<? super T>> callbacks = new ArrayList<>();

	protected AbstractBuilder(AbstractRegistrate<?> owner, P parent, String name,
		ResourceKey<? extends Registry<R>> registryKey) {
		this.owner = owner;
		this.parent = parent;
		this.name = name;
		this.registryKey = registryKey;
	}

	protected abstract T createEntry(ResourceKey<R> key);

	protected RegistryEntry<R, T> createEntryWrapper(ResourceKey<R> key) {
		return new RegistryEntry<>(key);
	}

	@SuppressWarnings("unchecked")
	protected final S self() {
		return (S) this;
	}

	@Override
	public RegistryEntry<R, T> register() {
		ResourceKey<R> key = ResourceKey.create(registryKey, Identifier.fromNamespaceAndPath(owner.getModid(), name));
		RegistryEntry<R, T> entry = createEntryWrapper(key);
		owner.accept(registryKey, entry, () -> createEntry(key), callbacks);
		return entry;
	}

	@Override
	public AbstractRegistrate<?> getOwner() {
		return owner;
	}

	@Override
	public P getParent() {
		return parent;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public ResourceKey<? extends Registry<R>> getRegistryKey() {
		return registryKey;
	}

	@Override
	public S onRegister(Consumer<? super T> callback) {
		callbacks.add(callback);
		return self();
	}

}
