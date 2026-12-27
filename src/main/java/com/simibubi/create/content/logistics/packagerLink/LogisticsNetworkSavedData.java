package com.simibubi.create.content.logistics.packagerLink;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.upgrade.OldSavedData;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

public class LogisticsNetworkSavedData extends SavedData {

	public static final Codec<LogisticsNetworkSavedData> CODEC = Codec.list(LogisticsNetwork.CODEC)
		.xmap(LogisticsNetworkSavedData::fromList, LogisticsNetworkSavedData::toList);

	private static final SavedDataType<LogisticsNetworkSavedData> TYPE =
		new SavedDataType<>(Create.asResource("logistics"), LogisticsNetworkSavedData::new, CODEC, null);

	private Map<UUID, LogisticsNetwork> logisticsNetworks = new HashMap<>();

	private static LogisticsNetworkSavedData fromList(List<LogisticsNetwork> list) {
		LogisticsNetworkSavedData sd = new LogisticsNetworkSavedData();
		list.forEach(network -> sd.logisticsNetworks.put(network.id, network));
		return sd;
	}

	private List<LogisticsNetwork> toList() {
		return List.copyOf(logisticsNetworks.values());
	}

	public Map<UUID, LogisticsNetwork> getLogisticsNetworks() {
		return logisticsNetworks;
	}

	private LogisticsNetworkSavedData() {}

	public static LogisticsNetworkSavedData load(MinecraftServer server) {
		return load(server, server.getDataStorage(), OldSavedData.logistics(server));
	}

	public static LogisticsNetworkSavedData load(MinecraftServer server, SavedDataStorage storage, Path oldFile) {
		if (storage.get(TYPE) == null) {
			ListTag old = OldSavedData.readLogistics(oldFile, server.getFixerUpper());
			if (old != null)
				CODEC.parse(server.registryAccess()
					.createSerializationContext(NbtOps.INSTANCE), old)
					.resultOrPartial(error -> Create.LOGGER.error("Failed to read old logistics networks: {}", error))
					.ifPresent(data -> storage.set(TYPE, data));
		}
		return storage.computeIfAbsent(TYPE);
	}

}
