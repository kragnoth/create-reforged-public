package com.simibubi.create.foundation.registrate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.registrate.builders.EntityBuilder;
import com.simibubi.create.foundation.registrate.builders.MenuBuilder;
import com.simibubi.create.foundation.registrate.builders.MenuBuilder.ForgeMenuFactory;
import com.simibubi.create.foundation.registrate.builders.MenuBuilder.ScreenFactory;
import com.simibubi.create.foundation.registrate.util.entry.RegistryEntry;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

public abstract class AbstractRegistrate<S extends AbstractRegistrate<S>> {

	private final String modid;
	private final Map<ResourceKey<?>, Registration<?, ?>> registrations = new LinkedHashMap<>();
	private final List<Consumer<IEventBus>> modListeners = new ArrayList<>();
	private @Nullable IEventBus modEventBus;

	protected AbstractRegistrate(String modid) {
		this.modid = modid;
	}

	@SuppressWarnings("unchecked")
	protected final S self() {
		return (S) this;
	}

	public String getModid() {
		return modid;
	}

	public S registerEventListeners(IEventBus bus) {
		if (modEventBus != null)
			throw new IllegalStateException("Event listeners of " + modid + " are already registered");
		modEventBus = bus;
		bus.addListener(this::onRegister);
		modListeners.forEach(listener -> listener.accept(bus));
		modListeners.clear();
		return self();
	}

	public void addModListener(Consumer<IEventBus> listener) {
		if (modEventBus == null)
			modListeners.add(listener);
		else
			listener.accept(modEventBus);
	}

	public <R, T extends R> void accept(ResourceKey<? extends Registry<R>> registry, RegistryEntry<R, T> entry,
		Supplier<? extends T> creator, List<Consumer<? super T>> callbacks) {
		Registration<R, T> registration = new Registration<>(registry, entry, creator, List.copyOf(callbacks));
		if (registrations.putIfAbsent(entry.getKey(), registration) != null)
			throw new IllegalArgumentException("Duplicate registration of " + entry.getKey());
	}

	private void onRegister(RegisterEvent event) {
		for (Registration<?, ?> registration : registrations.values())
			if (registration.registry()
				.equals(event.getRegistryKey()))
				registration.register(event);
	}

	public <T extends Entity> EntityBuilder<T, S> entity(String name, EntityType.EntityFactory<T> factory,
		MobCategory classification) {
		return new EntityBuilder<>(this, self(), name, factory, classification);
	}

	public <T extends AbstractContainerMenu, SC extends Screen & MenuAccess<T>> MenuBuilder<T, SC, S> menu(String name,
		ForgeMenuFactory<T> factory, Supplier<ScreenFactory<T, SC>> screenFactory) {
		return new MenuBuilder<>(this, self(), name, factory, screenFactory);
	}

	private record Registration<R, T extends R>(ResourceKey<? extends Registry<R>> registry, RegistryEntry<R, T> entry,
		Supplier<? extends T> creator, List<Consumer<? super T>> callbacks) {

		private void register(RegisterEvent event) {
			T value = creator.get();
			Identifier id = entry.getId();
			event.register(registry, id, () -> value);
			callbacks.forEach(callback -> callback.accept(value));
		}
	}

}
