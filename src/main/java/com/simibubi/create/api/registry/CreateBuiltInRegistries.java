package com.simibubi.create.api.registry;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileRenderMode;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;

import net.minecraft.core.Registry;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetType;
public class CreateBuiltInRegistries {

	public static final Registry<FanProcessingType> FAN_PROCESSING_TYPE =
		new RegistryBuilder<>(CreateRegistries.FAN_PROCESSING_TYPE).create();

	public static final Registry<ItemAttributeType> ITEM_ATTRIBUTE_TYPE =
		new RegistryBuilder<>(CreateRegistries.ITEM_ATTRIBUTE_TYPE).sync(true).create();

	public static final Registry<ContraptionType> CONTRAPTION_TYPE =
		new RegistryBuilder<>(CreateRegistries.CONTRAPTION_TYPE).sync(true).create();

	public static final Registry<MountedItemStorageType<?>> MOUNTED_ITEM_STORAGE_TYPE =
		new RegistryBuilder<>(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE).sync(true).create();

	public static final Registry<MountedFluidStorageType<?>> MOUNTED_FLUID_STORAGE_TYPE =
		new RegistryBuilder<>(CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE).sync(true).create();
	public static final Registry<MapCodec<? extends PotatoProjectileRenderMode>> POTATO_PROJECTILE_RENDER_MODE =
		new RegistryBuilder<>(CreateRegistries.POTATO_PROJECTILE_RENDER_MODE).create();
	public static final Registry<MapCodec<? extends PotatoProjectileEntityHitAction>> POTATO_PROJECTILE_ENTITY_HIT_ACTION =
		new RegistryBuilder<>(CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION).create();
	public static final Registry<MapCodec<? extends PotatoProjectileBlockHitAction>> POTATO_PROJECTILE_BLOCK_HIT_ACTION =
		new RegistryBuilder<>(CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION).create();

	public static final Registry<DisplaySource> DISPLAY_SOURCE =
		new RegistryBuilder<>(CreateRegistries.DISPLAY_SOURCE).sync(true).create();

	public static final Registry<DisplayTarget> DISPLAY_TARGET =
		new RegistryBuilder<>(CreateRegistries.DISPLAY_TARGET).sync(true).create();

	public static final Registry<PackagePortTargetType> PACKAGE_PORT_TARGET_TYPE =
		new RegistryBuilder<>(CreateRegistries.PACKAGE_PORT_TARGET_TYPE).sync(true).create();
	public static void register(NewRegistryEvent event) {
		event.register(PACKAGE_PORT_TARGET_TYPE);
		event.register(POTATO_PROJECTILE_RENDER_MODE);
		event.register(POTATO_PROJECTILE_ENTITY_HIT_ACTION);
		event.register(POTATO_PROJECTILE_BLOCK_HIT_ACTION);
		event.register(FAN_PROCESSING_TYPE);
		event.register(ITEM_ATTRIBUTE_TYPE);
		event.register(CONTRAPTION_TYPE);
		event.register(DISPLAY_SOURCE);
		event.register(DISPLAY_TARGET);
		event.register(MOUNTED_ITEM_STORAGE_TYPE);
		event.register(MOUNTED_FLUID_STORAGE_TYPE);
	}

}
