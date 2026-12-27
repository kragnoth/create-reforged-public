package com.simibubi.create.content.logistics.packager;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.box.PackageDestroyPacket;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainPackageInteractionPacket;
import com.simibubi.create.foundation.networking.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import com.simibubi.create.foundation.utility.TickBasedCache;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Create.ID)
public class PackagerCommonEvents {

	@SubscribeEvent
	public static void onTick(ServerTickEvent.Post event) {
		TickBasedCache.tick();
	}

	@SubscribeEvent
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		PackagerBlockEntity.registerCapabilities(event);
		RepackagerBlockEntity.registerCapabilities(event);
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(AllEntityTypes.PACKAGE.get(), PackageEntity.createPackageAttributes()
			.build());
	}

	@SubscribeEvent
	public static void registerPackets(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(AllPackets.NETWORK_VERSION);
		registrar.playToClient(PackageDestroyPacket.TYPE, PackageDestroyPacket.STREAM_CODEC, PackageDestroyPacket::handle);
		registrar.playToServer(ChainPackageInteractionPacket.TYPE, ChainPackageInteractionPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
	}

	@SubscribeEvent
	public static void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			AllUnpackingHandlers.registerDefaults();
			AllInventoryIdentifiers.registerDefaults();
		});
	}
}
