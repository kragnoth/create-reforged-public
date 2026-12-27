package com.simibubi.create.foundation.data.upgrade;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;

class OldLogistics {

	private static final Set<String> PANEL_POSITIONS = Set.of("Targeting", "LinkedGauges");
	private static final Set<String> PANEL_CONNECTIONS = Set.of("TargetedBy", "TargetedByLinks");
	private static final Map<String, String> PORT_TARGETS =
		Map.of("ChainConveyor", "create:chain_conveyor", "TrainStation", "create:train_station");

	static Tag convert(CompoundTag tag, String key, boolean inList) {
		if (tag.contains("TilePos")) {
			tag.put("BlockEntityPos", tag.remove("TilePos"));
			if (tag.contains("TileDimension"))
				tag.put("BlockEntityDimension", tag.remove("TileDimension"));
		}

		if (tag.get("Item") instanceof CompoundTag item && tag.get("Amount") instanceof NumericTag amount)
			return bigItem(tag, item, amount.intValue());
		if (inList && tag.get("Slot") instanceof NumericTag slot && tag.contains("X")) {
			if (PANEL_POSITIONS.contains(key))
				return panelPosition(tag, slot.intValue());
			if (PANEL_CONNECTIONS.contains(key)) {
				CompoundTag connection = new CompoundTag();
				connection.put("position", panelPosition(tag, slot.intValue()));
				connection.putInt("amount", tag.getIntOr("Amount", 0));
				connection.putInt("arrow_bending", tag.getIntOr("ArrowBending", -1));
				return connection;
			}
		}

		if (key.equals("LastSummary") && tag.get("List") instanceof ListTag list)
			return list;
		if (key.equals("Target") && tag.contains("RelativePos"))
			return portTarget(tag);
		if (key.equals("EncodedRequest") || key.equals("OrderContext"))
			return order(tag);
		if (tag.contains("TargetOffset") && tag.contains("TargetDim"))
			tag.put("RequestData", takeRequest(tag));
		return tag;
	}

	private static CompoundTag bigItem(CompoundTag tag, CompoundTag item, int amount) {
		CompoundTag stack = new CompoundTag();
		stack.put("item_stack", item);
		stack.putInt("count", Math.max(0, amount));
		if (!(tag.get("Age") instanceof NumericTag age))
			return stack;
		CompoundTag promise = new CompoundTag();
		promise.putInt("ticks_existed", age.intValue());
		promise.put("promised_stack", stack);
		return promise;
	}

	private static CompoundTag panelPosition(CompoundTag tag, int slot) {
		CompoundTag position = new CompoundTag();
		position.put("pos", flatPosition(tag));
		position.putString("slot", PanelSlot.values()[Mth.positiveModulo(slot, 4)].getSerializedName());
		return position;
	}

	static IntArrayTag flatPosition(CompoundTag tag) {
		return new IntArrayTag(new int[] { tag.getIntOr("X", 0), tag.getIntOr("Y", 0), tag.getIntOr("Z", 0) });
	}

	private static CompoundTag portTarget(CompoundTag old) {
		CompoundTag target = new CompoundTag();
		String type = old.getStringOr("Type", "");
		target.putString("type", PORT_TARGETS.getOrDefault(type, type.toLowerCase(Locale.ROOT)));
		target.put("relative_pos", old.get("RelativePos"));
		if (!type.equals("ChainConveyor"))
			return target;
		target.putFloat("chain_pos", old.getFloatOr("ChainPos", 0));
		if (old.contains("Connection"))
			target.put("connection", old.get("Connection"));
		target.putBoolean("flipped", old.getBooleanOr("Flipped", false));
		return target;
	}

	private static CompoundTag order(CompoundTag old) {
		if (!old.contains("Entries") && !old.contains("OrderedStacks"))
			return old;
		CompoundTag order = new CompoundTag();
		order.put("ordered_stacks", entries(old.contains("Entries") ? old : old.getCompoundOrEmpty("OrderedStacks")));
		ListTag crafts = new ListTag();
		for (CompoundTag oldCraft : old.getListOrEmpty("OrderedCrafts")
			.compoundStream()
			.toList()) {
			CompoundTag craft = new CompoundTag();
			craft.put("pattern", entries(oldCraft.getCompoundOrEmpty("Pattern")));
			craft.putInt("count", oldCraft.getIntOr("Count", 0));
			crafts.add(craft);
		}
		order.put("ordered_crafts", crafts);
		return order;
	}

	private static CompoundTag entries(CompoundTag old) {
		CompoundTag entries = new CompoundTag();
		entries.put("entries", old.getListOrEmpty("Entries"));
		return entries;
	}

	static CompoundTag takeRequest(CompoundTag tag) {
		CompoundTag request = new CompoundTag();
		request.put("encoded_request", tag.contains("EncodedRequest") ? tag.get("EncodedRequest") : emptyOrder());
		request.putString("encoded_target_address", tag.getStringOr("EncodedAddress", ""));
		request.put("target_offset", tag.get("TargetOffset"));
		request.putString("target_dim", tag.getStringOr("TargetDim", ""));
		request.putBoolean("is_valid", tag.getBooleanOr("Valid", false));
		List.of("EncodedRequest", "EncodedAddress", "TargetOffset", "TargetDim", "Valid")
			.forEach(tag::remove);
		return request;
	}

	private static CompoundTag emptyOrder() {
		CompoundTag order = new CompoundTag();
		order.put("Entries", new ListTag());
		return order(order);
	}
}
