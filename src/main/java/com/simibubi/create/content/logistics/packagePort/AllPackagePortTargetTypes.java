package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.Create;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget.ChainConveyorFrogportTarget;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.logistics.packagePort.PackagePortTarget.TrainStationFrogportTarget;
public class AllPackagePortTargetTypes {
	private static final DeferredRegister<PackagePortTargetType> REGISTER =
		DeferredRegister.create(CreateRegistries.PACKAGE_PORT_TARGET_TYPE, Create.ID);

	public static final DeferredHolder<PackagePortTargetType, ChainConveyorFrogportTarget.Type> CHAIN_CONVEYOR =
		REGISTER.register("chain_conveyor", ChainConveyorFrogportTarget.Type::new);

	public static final DeferredHolder<PackagePortTargetType, TrainStationFrogportTarget.Type> TRAIN_STATION =
		REGISTER.register("train_station", TrainStationFrogportTarget.Type::new);

	public static void register(IEventBus eventBus) {
		REGISTER.register(eventBus);
	}
}
