package com.simibubi.create.content.trains;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;

import com.simibubi.create.foundation.data.upgrade.OldSavedData;
import com.simibubi.create.foundation.lib.nbt.NBTHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public class RailwaySavedData extends SavedData {

	private Map<UUID, TrackGraph> trackNetworks = new HashMap<>();
	private Map<UUID, SignalEdgeGroup> signalEdgeGroups = new HashMap<>();
	private Map<UUID, Train> trains = new HashMap<>();

	private static final Codec<RailwaySavedData> CODEC =
		Codec.of(RailwaySavedData::encode, CompoundTag.CODEC.map(tag -> load(tag, registries())));
	private static final SavedDataType<RailwaySavedData> TYPE =
		new SavedDataType<>(Create.asResource("tracks"), RailwaySavedData::new, CODEC);

	@SuppressWarnings("unchecked")
	private static <T> DataResult<T> encode(RailwaySavedData data, DynamicOps<T> ops, T prefix) {
		CompoundTag tag = data.save(new CompoundTag(), registries());
		if (ops.empty() instanceof Tag && prefix.equals(ops.empty()))
			return DataResult.success((T) tag.copy());
		return CompoundTag.CODEC.encode(tag, ops, prefix);
	}

	private static HolderLookup.Provider registries() {
		return ServerLifecycleHooks.getCurrentServer().registryAccess();
	}

	public CompoundTag save(CompoundTag nbt, HolderLookup.Provider registries) {
		GlobalRailwayManager railways = Create.RAILWAYS;
		DimensionPalette dimensions = new DimensionPalette();
		nbt.put("RailGraphs", NBTHelper.writeCompoundList(railways.trackNetworks.values(), tg -> tg.write(registries, dimensions)));
		nbt.put("SignalBlocks", NBTHelper.writeCompoundList(railways.signalEdgeGroups.values(), seg -> {
			if (seg.fallbackGroup && !railways.trackNetworks.containsKey(seg.id))
				return null;
			return seg.write();
		}));
		nbt.put("Trains", NBTHelper.writeCompoundList(railways.trains.values(), t -> t.write(dimensions, registries)));
		dimensions.write(nbt);
		return nbt;
	}

	private static RailwaySavedData load(CompoundTag nbt, HolderLookup.Provider registries) {
		RailwaySavedData sd = new RailwaySavedData();
		sd.trackNetworks = new HashMap<>();
		sd.signalEdgeGroups = new HashMap<>();
		sd.trains = new HashMap<>();

		DimensionPalette dimensions = DimensionPalette.read(nbt);
		NBTHelper.iterateCompoundList(nbt.getListOrEmpty("RailGraphs"), c -> {
			TrackGraph graph = TrackGraph.read(c, registries, dimensions);
			sd.trackNetworks.put(graph.id, graph);
		});
		NBTHelper.iterateCompoundList(nbt.getListOrEmpty("SignalBlocks"), c -> {
			SignalEdgeGroup group = SignalEdgeGroup.read(c);
			sd.signalEdgeGroups.put(group.id, group);
		});
		NBTHelper.iterateCompoundList(nbt.getListOrEmpty("Trains"), c -> {
			Train train = Train.read(c, registries, sd.trackNetworks, dimensions);
			sd.trains.put(train.id, train);
		});

		for (TrackGraph graph : sd.trackNetworks.values()) {
			for (SignalBoundary signal : graph.getPoints(EdgePointType.SIGNAL)) {
				UUID groupId = signal.groups.getFirst();
				UUID otherGroupId = signal.groups.getSecond();
				if (groupId == null || otherGroupId == null)
					continue;
				SignalEdgeGroup group = sd.signalEdgeGroups.get(groupId);
				SignalEdgeGroup otherGroup = sd.signalEdgeGroups.get(otherGroupId);
				if (group == null || otherGroup == null)
					continue;
				group.putAdjacent(otherGroupId);
				otherGroup.putAdjacent(groupId);
			}
		}

		return sd;
	}

	public Map<UUID, TrackGraph> getTrackNetworks() {
		return trackNetworks;
	}

	public Map<UUID, Train> getTrains() {
		return trains;
	}

	public Map<UUID, SignalEdgeGroup> getSignalBlocks() {
		return signalEdgeGroups;
	}

	private RailwaySavedData() {}

	public static RailwaySavedData load(MinecraftServer server) {
		return load(server, server.overworld()
			.getDataStorage(), OldSavedData.tracks(server));
	}

	public static RailwaySavedData load(MinecraftServer server, SavedDataStorage storage, Path oldFile) {
		if (storage.get(TYPE) == null) {
			CompoundTag old = OldSavedData.readTracks(oldFile, server.getFixerUpper());
			if (old != null)
				storage.set(TYPE, load(old, server.registryAccess()));
		}
		return storage.computeIfAbsent(TYPE);
	}

}
