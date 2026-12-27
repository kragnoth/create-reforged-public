package com.simibubi.create.foundation.data.upgrade;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.jetbrains.annotations.Nullable;

import com.mojang.datafixers.DataFixer;
import com.simibubi.create.Create;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

public class OldSavedData {

	public static Path tracks(MinecraftServer server) {
		return file(server, "create_tracks.dat");
	}

	public static Path logistics(MinecraftServer server) {
		return file(server, "create_logistics.dat");
	}

	private static Path file(MinecraftServer server, String name) {
		return server.getWorldPath(LevelResource.ROOT)
			.resolve("data")
			.resolve(name);
	}

	@Nullable
	public static CompoundTag readTracks(Path file, DataFixer fixer) {
		CompoundTag root = read(file);
		if (root == null)
			return null;
		OldWorldUpgrade upgrade = OldWorldUpgrade.forSavedData(fixer, version(root));
		CompoundTag data = upgrade.upgradeCreateData(root.getCompoundOrEmpty("data"));
		data.getListOrEmpty("Trains")
			.compoundStream()
			.forEach(train -> {
				if (train.get("Name") instanceof StringTag name)
					train.put("Name", upgrade.upgradeText(name));
			});
		return data;
	}

	@Nullable
	public static ListTag readLogistics(Path file, DataFixer fixer) {
		CompoundTag root = read(file);
		if (root == null)
			return null;
		ListTag networks = OldWorldUpgrade.forSavedData(fixer, version(root))
			.upgradeCreateData(root.getCompoundOrEmpty("data"))
			.getListOrEmpty("LogisticsNetworks");
		networks.compoundStream()
			.forEach(OldSavedData::convertNetwork);
		return networks;
	}

	public static CompoundTag readMapMarkers(MinecraftServer server) {
		return readMapMarkers(server.getWorldPath(LevelResource.ROOT)
			.resolve("data/minecraft/maps"), server.getFixerUpper());
	}

	public static CompoundTag readMapMarkers(Path maps, DataFixer fixer) {
		CompoundTag markers = new CompoundTag();
		if (!Files.isDirectory(maps))
			return markers;
		try (DirectoryStream<Path> files = Files.newDirectoryStream(maps, "*.dat")) {
			for (Path file : files) {
				String map = file.getFileName()
					.toString()
					.replace(".dat", "");
				CompoundTag root = map.matches("\\d+") ? read(file) : null;
				if (root == null)
					continue;
				ListTag stations = root.getCompoundOrEmpty("data")
					.getListOrEmpty("create:stations");
				if (stations.isEmpty())
					continue;
				OldWorldUpgrade upgrade = OldWorldUpgrade.forSavedData(fixer, version(root));
				for (CompoundTag station : stations.compoundStream()
					.toList()) {
					upgrade.upgradeCreateData(station);
					if (station.get("name") instanceof StringTag name)
						station.put("name", upgrade.upgradeText(name));
				}
				markers.put(map, stations);
			}
		} catch (IOException e) {
			Create.LOGGER.error("Could not read old station markers from {}", maps, e);
		}
		return markers;
	}

	private static void convertNetwork(CompoundTag network) {
		ListTag links = new ListTag();
		network.getListOrEmpty("Links")
			.compoundStream()
			.forEach(old -> {
				Tag pos = old.contains("Pos") ? old.get("Pos") : OldLogistics.flatPosition(old);
				CompoundTag link = new CompoundTag();
				link.putString("dimension", old.getStringOr("Dim", "minecraft:overworld"));
				link.put("pos", pos);
				links.add(link);
			});
		network.put("Links", links);

		CompoundTag promises = network.getCompoundOrEmpty("Promises");
		promises.put("List", promises.getListOrEmpty("List"));
		network.put("Promises", promises);
	}

	private static int version(CompoundTag root) {
		return NbtUtils.getDataVersion(root, OldWorldUpgrade.VERSION_1_20_1);
	}

	@Nullable
	private static CompoundTag read(Path file) {
		if (!Files.exists(file))
			return null;
		try {
			return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
		} catch (IOException e) {
			Create.LOGGER.error("Could not read data of an older version from {}", file, e);
			return null;
		}
	}
}
