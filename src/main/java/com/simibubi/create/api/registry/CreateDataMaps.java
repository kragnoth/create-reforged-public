package com.simibubi.create.api.registry;

import com.simibubi.create.Create;
import com.simibubi.create.api.data.datamaps.BlazeBurnerFuel;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class CreateDataMaps {

	public static final DataMapType<Item, BlazeBurnerFuel> REGULAR_BLAZE_BURNER_FUELS = DataMapType
		.builder(Create.asResource("regular_blaze_burner_fuels"), Registries.ITEM, BlazeBurnerFuel.CODEC)
		.build();

	public static final DataMapType<Item, BlazeBurnerFuel> SUPERHEATED_BLAZE_BURNER_FUELS = DataMapType
		.builder(Create.asResource("superheated_blaze_burner_fuels"), Registries.ITEM, BlazeBurnerFuel.CODEC)
		.build();

	public static void register(RegisterDataMapTypesEvent event) {
		event.register(REGULAR_BLAZE_BURNER_FUELS);
		event.register(SUPERHEATED_BLAZE_BURNER_FUELS);
	}

	private CreateDataMaps() {
		throw new AssertionError("This class should not be instantiated");
	}

}
