package com.simibubi.create.foundation.data.upgrade;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

class OldContraptionStorage {

	static void convert(CompoundTag contraption) {
		if (contraption.get("Storage") instanceof ListTag) {
			contraption.put("items", convertAll(contraption.getListOrEmpty("Storage"), OldContraptionStorage::itemStorage));
			contraption.remove("Storage");
		}
		if (contraption.get("FluidStorage") instanceof ListTag) {
			contraption.put("fluids",
				convertAll(contraption.getListOrEmpty("FluidStorage"), OldContraptionStorage::fluidStorage));
			contraption.remove("FluidStorage");
		}
		contraption.getListOrEmpty("fluids")
			.compoundStream()
			.map(entry -> entry.getCompoundOrEmpty("storage"))
			.filter(storage -> storage.getStringOr("type", "")
				.equals("create:creative_fluid_tank") && storage.contains("value"))
			.forEach(storage -> storage.merge((CompoundTag) storage.remove("value")));
	}

	private static ListTag convertAll(ListTag entries, Function<CompoundTag, CompoundTag> converter) {
		ListTag converted = new ListTag();
		for (CompoundTag entry : entries.compoundStream()
			.toList()) {
			Tag pos = entry.get("Pos");
			if (pos == null)
				continue;
			CompoundTag tag = new CompoundTag();
			tag.put("pos", pos);
			tag.put("storage", converter.apply(entry.getCompoundOrEmpty("Data")));
			converted.add(tag);
		}
		return converted;
	}

	private static CompoundTag itemStorage(CompoundTag data) {
		if (data.contains("Toolbox"))
			return storage("create:toolbox", ItemComponentLayouts.toolbox(OldWorldUpgrade.slots(data),
				data.getListOrEmpty("Compartments")));
		if (data.contains("NoFuel"))
			return storage("create:vault", itemSlots(data));
		if (data.contains("Bottomless"))
			return storage("create:creative_crate", data.getCompoundOrEmpty("ProvidedStack"));
		if (data.contains("Synced")) {
			Map<Integer, CompoundTag> slots = OldWorldUpgrade.slots(data);
			return storage("create:depot",
				size(data) == 1 ? slots.getOrDefault(0, new CompoundTag()) : new CompoundTag());
		}
		return storage("create:fallback", itemSlots(data));
	}

	private static CompoundTag itemSlots(CompoundTag data) {
		return ItemComponentLayouts.itemSlots(OldWorldUpgrade.slots(data), size(data));
	}

	private static int size(CompoundTag data) {
		if (data.get("Size") instanceof NumericTag size)
			return size.intValue();
		return data.getListOrEmpty("stacks")
			.size();
	}

	private static CompoundTag storage(String type, CompoundTag value) {
		CompoundTag storage = new CompoundTag();
		storage.putString("type", type);
		storage.put("value", value);
		return storage;
	}

	private static CompoundTag fluidStorage(CompoundTag data) {
		CompoundTag storage = new CompoundTag();
		boolean creative = data.contains("Bottomless");
		storage.putString("type", creative ? "create:creative_fluid_tank" : "create:fluid_tank");
		storage.putInt("capacity", data.getIntOr("Capacity", 0));
		storage.put("fluid", creative ? data.getCompoundOrEmpty("ProvidedStack") : fluid(data));
		return storage;
	}

	private static CompoundTag fluid(CompoundTag data) {
		CompoundTag fluid = new CompoundTag();
		for (String key : List.of("id", "amount", "components"))
			if (data.contains(key))
				fluid.put(key, data.get(key));
		return fluid;
	}
}
