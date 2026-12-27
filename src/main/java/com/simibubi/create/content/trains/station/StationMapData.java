package com.simibubi.create.content.trains.station;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.simibubi.create.AllMapDecorationTypes;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.upgrade.OldSavedData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber
public class StationMapData extends SavedData {

	private static final Codec<StationMapData> CODEC = Codec.unboundedMap(Codec.STRING, StationMarker.CODEC.listOf())
		.xmap(StationMapData::new, StationMapData::toLists);

	private static final SavedDataType<StationMapData> TYPE =
		new SavedDataType<>(Create.asResource("map_stations"), StationMapData::new, CODEC);

	private final Map<Integer, Map<String, StationMarker>> markers = new HashMap<>();

	private StationMapData() {}

	private StationMapData(Map<String, List<StationMarker>> loaded) {
		loaded.forEach((id, list) -> {
			Map<String, StationMarker> ofMap = new LinkedHashMap<>();
			list.forEach(m -> ofMap.put(m.getId(), m));
			markers.put(Integer.valueOf(id), ofMap);
		});
	}

	private Map<String, List<StationMarker>> toLists() {
		Map<String, List<StationMarker>> out = new HashMap<>();
		markers.forEach((id, ofMap) -> {
			if (!ofMap.isEmpty())
				out.put(String.valueOf(id), List.copyOf(ofMap.values()));
		});
		return out;
	}

	private static StationMapData get(MinecraftServer server) {
		SavedDataStorage storage = server.overworld()
			.getDataStorage();
		if (storage.get(TYPE) == null)
			load(OldSavedData.readMapMarkers(server), server.registryAccess())
				.ifPresent(data -> storage.set(TYPE, data));
		return storage.computeIfAbsent(TYPE);
	}

	private static Optional<StationMapData> load(CompoundTag oldMarkers, HolderLookup.Provider registries) {
		return CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), oldMarkers)
			.resultOrPartial(error -> Create.LOGGER.error("Failed to read old station markers: {}", error));
	}

	public static boolean toggleStation(ServerLevel level, BlockPos pos, ItemStack mapStack) {
		MapId id = mapStack.get(DataComponents.MAP_ID);
		MapItemSavedData map = MapItem.getSavedData(mapStack, level);
		if (id == null || map == null)
			return false;
		if (!isOnMap(map, pos.getX() + 0.5D, pos.getZ() + 0.5D))
			return false;

		StationMarker marker = StationMarker.fromWorld(level, pos);
		if (marker == null)
			return false;

		StationMapData data = get(level.getServer());
		Map<String, StationMarker> ofMap = data.markers.computeIfAbsent(id.id(), $ -> new LinkedHashMap<>());
		if (ofMap.remove(marker.getId(), marker)) {
			map.removeDecoration(marker.getId());
			data.setDirty();
			return true;
		}

		if (map.isTrackedCountOverLimit(MapItemSavedData.TRACKED_DECORATION_LIMIT))
			return false;

		ofMap.put(marker.getId(), marker);
		data.setDirty();
		show(map, marker);
		return true;
	}

	private static boolean isOnMap(MapItemSavedData map, double x, double z) {
		int scaleMultiplier = 1 << map.scale;
		double localX = (x - map.centerX) / scaleMultiplier;
		double localZ = (z - map.centerZ) / scaleMultiplier;
		return localX >= -63 && localX <= 63 && localZ >= -63 && localZ <= 63;
	}

	private static void show(MapItemSavedData map, StationMarker marker) {
		BlockPos target = marker.getTarget();
		if (!isOnMap(map, target.getX(), target.getZ())) {
			map.removeDecoration(marker.getId());
			return;
		}
		map.addDecoration(AllMapDecorationTypes.STATION_MAP_DECORATION, null, marker.getId(), target.getX(),
			target.getZ(), 0, marker.getName());
	}

	private @Nullable Map<String, StationMarker> markersOf(ItemStack stack) {
		MapId id = stack.get(DataComponents.MAP_ID);
		if (id == null)
			return null;
		Map<String, StationMarker> ofMap = markers.get(id.id());
		return ofMap == null || ofMap.isEmpty() ? null : ofMap;
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0)
			return;
		ServerLevel level = player.level();
		StationMapData data = get(level.getServer());
		if (data.markers.isEmpty())
			return;

		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			Map<String, StationMarker> ofMap = data.markersOf(stack);
			if (ofMap == null)
				continue;
			MapItemSavedData map = MapItem.getSavedData(stack, level);
			if (map == null)
				continue;
			if (!map.locked && map.dimension == level.dimension())
				data.checkStations(level, player, map, ofMap);
			ofMap.values()
				.forEach(m -> show(map, m));
		}
	}

	@SubscribeEvent
	public static void onItemFrameLoaded(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ItemFrame frame))
			return;
		ItemStack stack = frame.getItem();
		if (!stack.has(DataComponents.MAP_ID))
			return;
		Map<String, StationMarker> ofMap = get(level.getServer()).markersOf(stack);
		MapItemSavedData map = ofMap == null ? null : MapItem.getSavedData(stack, level);
		if (map != null)
			ofMap.values()
				.forEach(m -> show(map, m));
	}

	private void checkStations(ServerLevel level, ServerPlayer player, MapItemSavedData map,
		Map<String, StationMarker> ofMap) {
		for (StationMarker marker : new ArrayList<>(ofMap.values())) {
			if (!marker.getSource()
				.closerThan(player.blockPosition(), 128) || !level.isLoaded(marker.getSource())
				|| !level.isLoaded(marker.getTarget()))
				continue;
			if (level.getBlockEntity(marker.getSource()) instanceof StationBlockEntity be && be.getStation() == null)
				continue;
			StationMarker other = StationMarker.fromWorld(level, marker.getSource());
			if (marker.equals(other))
				continue;
			ofMap.remove(marker.getId());
			map.removeDecoration(marker.getId());
			if (other != null && marker.getTarget()
				.equals(other.getTarget()))
				ofMap.put(other.getId(), other);
			setDirty();
		}
	}

}
