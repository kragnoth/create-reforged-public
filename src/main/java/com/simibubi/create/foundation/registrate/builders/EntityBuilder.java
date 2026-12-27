package com.simibubi.create.foundation.registrate.builders;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.registrate.AbstractRegistrate;
import com.simibubi.create.foundation.registrate.RegistrateClient;
import com.simibubi.create.foundation.registrate.util.entry.EntityEntry;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.fml.loading.FMLEnvironment;

public class EntityBuilder<T extends Entity, P>
	extends AbstractBuilder<EntityType<?>, EntityType<T>, P, EntityBuilder<T, P>> {

	private final Supplier<EntityType.Builder<T>> builder;
	private Consumer<EntityType.Builder<T>> properties = b -> {
	};
	private @Nullable Supplier<Function<EntityRendererProvider.Context, EntityRenderer<T, ?>>> renderer;

	public EntityBuilder(AbstractRegistrate<?> owner, P parent, String name, EntityType.EntityFactory<T> factory,
		MobCategory classification) {
		super(owner, parent, name, Registries.ENTITY_TYPE);
		builder = () -> EntityType.Builder.of(factory, classification);
	}

	public EntityBuilder<T, P> properties(Consumer<EntityType.Builder<T>> consumer) {
		properties = properties.andThen(consumer);
		return this;
	}

	public EntityBuilder<T, P> renderer(Supplier<Function<EntityRendererProvider.Context, EntityRenderer<T, ?>>> renderer) {
		this.renderer = renderer;
		return this;
	}

	@Override
	protected EntityType<T> createEntry(ResourceKey<EntityType<?>> key) {
		EntityType.Builder<T> entityBuilder = builder.get();
		properties.accept(entityBuilder);
		return entityBuilder.build(key);
	}

	@Override
	protected EntityEntry<T> createEntryWrapper(ResourceKey<EntityType<?>> key) {
		return new EntityEntry<>(key);
	}

	@Override
	public EntityEntry<T> register() {
		EntityEntry<T> entry = (EntityEntry<T>) super.register();
		if (renderer != null && FMLEnvironment.getDist()
			.isClient())
			RegistrateClient.registerEntityRenderer(getOwner(), entry, renderer);
		return entry;
	}

}
