package com.simibubi.create.foundation.data.upgrade;

import java.util.Map;
import java.util.TreeMap;

import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

class ItemComponentLayouts {

	private static final int COMPARTMENTS = 8;

	static void convert(CompoundTag components) {
		convertClipboard(components);
		convertToolbox(components);
	}

	private static void convertClipboard(CompoundTag components) {
		Tag type = components.remove("create:clipboard_type");
		Tag pages = components.remove("create:clipboard_pages");
		Tag readOnly = components.remove("create:clipboard_read_only");
		Tag openedPage = components.remove("create:clipboard_previously_opened_page");
		Tag copiedValues = components.remove("create:clipboard_copied_values");
		if (components.contains("create:clipboard_content")
			|| type == null && pages == null && readOnly == null && copiedValues == null)
			return;

		CompoundTag content = new CompoundTag();
		if (type == null)
			content.putString("type", pages instanceof ListTag list && !list.isEmpty() ? "written" : "empty");
		else
			content.put("type", type);
		content.put("pages", pages == null ? new ListTag() : pages);
		content.putBoolean("read_only", readOnly != null);
		if (openedPage == null)
			content.putInt("previously_opened_page", 0);
		else
			content.put("previously_opened_page", openedPage);
		if (copiedValues != null)
			content.put("copied_values", copiedValues);
		components.put("create:clipboard_content", content);
	}

	private static void convertToolbox(CompoundTag components) {
		Tag old = components.get("create:toolbox_inventory");
		Map<Integer, CompoundTag> slots = new TreeMap<>();
		ListTag filters = new ListTag();
		if (old instanceof ListTag contents) {
			contents.compoundStream()
				.forEach(entry -> slots.put(entry.getIntOr("slot", 0), entry.getCompoundOrEmpty("item")));
		} else if (old instanceof CompoundTag inventory && inventory.contains("Items")) {
			slots.putAll(OldWorldUpgrade.slots(inventory));
			filters = inventory.getListOrEmpty("Compartments");
		} else {
			return;
		}

		components.put("create:toolbox_inventory", toolbox(slots, filters));
	}

	static CompoundTag itemSlots(Map<Integer, CompoundTag> slots, int size) {
		CompoundTag items = new CompoundTag();
		slots.forEach((slot, item) -> items.put(String.valueOf(slot), item));
		CompoundTag itemSlots = new CompoundTag();
		itemSlots.put("items", items);
		itemSlots.putInt("size", size);
		return itemSlots;
	}

	static CompoundTag toolbox(Map<Integer, CompoundTag> slots, ListTag filters) {
		if (filters.size() != COMPARTMENTS) {
			filters = new ListTag();
			for (int compartment = 0; compartment < COMPARTMENTS; compartment++)
				filters.add(filterOf(slots, compartment));
		}

		CompoundTag toolbox = new CompoundTag();
		toolbox.put("items", itemSlots(slots, COMPARTMENTS * ToolboxInventory.STACKS_PER_COMPARTMENT));
		toolbox.put("filters", filters);
		return toolbox;
	}

	private static CompoundTag filterOf(Map<Integer, CompoundTag> slots, int compartment) {
		int first = compartment * ToolboxInventory.STACKS_PER_COMPARTMENT;
		for (int slot = first; slot < first + ToolboxInventory.STACKS_PER_COMPARTMENT; slot++) {
			if (!slots.containsKey(slot))
				continue;
			CompoundTag filter = slots.get(slot)
				.copy();
			filter.putInt("count", 1);
			return filter;
		}
		return new CompoundTag();
	}
}
