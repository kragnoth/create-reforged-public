package com.simibubi.create.foundation.data.upgrade;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.equipment.zapper.PlacementPatterns;
import com.simibubi.create.content.equipment.zapper.terrainzapper.PlacementOptions;
import com.simibubi.create.content.equipment.zapper.terrainzapper.TerrainBrushes;
import com.simibubi.create.content.equipment.zapper.terrainzapper.TerrainTools;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

class OldItemTags {

	static void moveToComponents(OldWorldUpgrade upgrade, String id, CompoundTag tag, CompoundTag components) {
		if (tag.remove("SequencedAssembly") instanceof CompoundTag assembly) {
			CompoundTag component = new CompoundTag();
			component.putString("id", assembly.getStringOr("id", ""));
			component.putInt("step", assembly.getIntOr("Step", 1));
			component.putFloat("progress", assembly.getFloatOr("Progress", 0));
			components.put("create:sequenced_assembly", component);
		}

		if (tag.contains("TargetOffset") && tag.contains("TargetDim"))
			components.put("create:auto_request_data", OldLogistics.takeRequest(tag));

		switch (id) {
		case "create:copper_backtank", "create:netherite_backtank" ->
			move(tag, "Air", components, "create:banktank_air");
		case "create:belt_connector" -> move(tag, "FirstPulley", components, "create:belt_first_shaft");
		case "create:handheld_worldshaper" -> {
			moveEnum(tag, "Pattern", components, "create:placement_pattern", PlacementPatterns.values());
			moveEnum(tag, "Brush", components, "create:shaper_brush", TerrainBrushes.values());
			moveEnum(tag, "Placement", components, "create:shaper_placement_options", PlacementOptions.values());
			moveEnum(tag, "Tool", components, "create:shaper_tool", TerrainTools.values());
			move(tag, "BrushParams", components, "create:shaper_brush_params");
			move(tag, "BlockUsed", components, "create:shaper_block_used");
			move(tag, "BlockData", components, "create:shaper_block_data");
			move(tag, "_Swap", components, "create:shaper_swap");
		}
		case "create:filter" -> {
			moveInventory(tag, "Items", components, "create:filter_items");
			move(tag, "RespectNBT", components, "create:filter_items_respect_nbt");
			move(tag, "Blacklist", components, "create:filter_items_blacklist");
		}
		case "create:attribute_filter" -> {
			moveEnum(tag, "WhitelistMode", components, "create:attribute_filter_whitelist_mode",
				AttributeFilterWhitelistMode.values());
			if (tag.remove("MatchedAttributes") instanceof ListTag rules)
				components.put("create:attribute_filter_matched_attributes", OldFilterRules.convert(rules));
		}
		case "create:package_filter" -> move(tag, "Address", components, "create:package_address");
		case "create:shopping_list" -> moveShoppingList(tag, components);
		case "create:wand_of_symmetry" -> {
			move(tag, "enable", components, "create:symmetry_wand_enable");
			if (tag.remove("symmetry") instanceof CompoundTag mirror)
				components.put("create:symmetry_wand", mirror(mirror));
		}
		case "create:clipboard" -> moveClipboard(upgrade, tag, components);
		case "create:track" -> {
			if (tag.remove("ConnectingFrom") instanceof CompoundTag from)
				components.put("create:track_connecting_from",
					rename(from, Map.of("Pos", "pos", "Axis", "axis", "Normal", "normal", "End", "end")));
			move(tag, "ExtendCurve", components, "create:track_extend_curve");
		}
		case "create:track_station", "create:track_signal", "create:track_observer" -> {
			move(tag, "SelectedPos", components, "create:track_targeting_item_selected_pos");
			move(tag, "SelectedDirection", components, "create:track_targeting_item_selected_direction");
			if (tag.remove("Bezier") instanceof CompoundTag bezier)
				components.put("create:track_targeting_item_bezier",
					rename(bezier, Map.of("Key", "curve_target", "Segment", "segment")));
		}
		case "create:schematic" -> {
			move(tag, "Deployed", components, "create:schematic_deployed");
			move(tag, "Owner", components, "create:schematic_owner");
			move(tag, "File", components, "create:schematic_file");
			move(tag, "Anchor", components, "create:schematic_anchor");
			move(tag, "Bounds", components, "create:schematic_bounds");
			moveEnum(tag, "Rotation", components, "create:schematic_rotation", Rotation.values());
			moveEnum(tag, "Mirror", components, "create:schematic_mirror", Mirror.values());
		}
		case "create:chromatic_compound" ->
			move(tag, "CollectingLight", components, "create:chromatic_compound_collecting_light");
		case "create:sand_paper", "create:red_sand_paper" -> {
			if (tag.remove("Polishing") instanceof CompoundTag item) {
				CompoundTag polishing = new CompoundTag();
				polishing.put("item", item);
				components.put("create:sand_paper_polishing", polishing);
			}
		}
		case "create:minecart_contraption", "create:furnace_minecart_contraption",
			"create:chest_minecart_contraption" ->
			move(tag, "Contraption", components, "create:minecart_contraption_data");
		case "create:linked_controller" -> moveInventory(tag, "Items", components, "create:linked_controller_items");
		case "create:schedule" -> move(tag, "Schedule", components, "create:train_schedule");
		case "create:display_link" -> {
			if (tag.contains("SelectedPos") && tag.contains("SelectedDimension")) {
				CompoundTag link = new CompoundTag();
				link.put("selected_pos", tag.remove("SelectedPos"));
				link.put("selected_dim", tag.remove("SelectedDimension"));
				components.put("create:click_to_link_data", link);
			}
		}
		default -> {
			if (id.endsWith("_toolbox")) {
				move(tag, "Inventory", components, "create:toolbox_inventory");
				move(tag, "UniqueId", components, "create:toolbox_uuid");
			} else if (id.contains("_package_")) {
				moveInventory(tag, "Items", components, "create:package_contents");
				move(tag, "Address", components, "create:package_address");
				if (tag.remove("Fragment") instanceof CompoundTag fragment)
					movePackageOrder(fragment, components);
			}
		}
		}
	}

	private static void moveShoppingList(CompoundTag tag, CompoundTag components) {
		move(tag, "Address", components, "create:shopping_list_address");
		if (!(tag.remove("ShoppingList") instanceof CompoundTag old) || !old.contains("ShopOwner")
			|| !old.contains("ShopNetwork"))
			return;
		ListTag purchases = new ListTag();
		old.getListOrEmpty("Purchases")
			.compoundStream()
			.filter(purchase -> purchase.contains("Item"))
			.forEach(purchase -> {
				CompoundTag converted = new CompoundTag();
				converted.putInt("first", purchase.getIntOr("Location", 0));
				converted.put("second", purchase.get("Item"));
				purchases.add(converted);
			});
		CompoundTag list = rename(old, Map.of("ShopOwner", "shop_owner", "ShopNetwork", "shop_network"));
		list.put("purchases", purchases);
		components.put("create:shopping_list", list);
	}

	private static CompoundTag mirror(CompoundTag old) {
		ListTag position = new ListTag();
		for (int i = 0; i < 3; i++)
			position.add(DoubleTag.valueOf(old.getListOrEmpty("pos")
				.getFloatOr(i, 0)));
		CompoundTag mirror = new CompoundTag();
		mirror.putInt("orientation_index", old.getIntOr("direction", 0));
		mirror.put("position", position);
		mirror.putString("type", old.getStringOr("type", "empty"));
		mirror.putBoolean("enable", old.getBooleanOr("enable", true));
		return mirror;
	}

	private static void movePackageOrder(CompoundTag fragment, CompoundTag components) {
		if (!fragment.contains("OrderId")) {
			move(fragment, "OrderContext", components, "create:package_order_context");
			return;
		}
		CompoundTag order = new CompoundTag();
		order.putInt("order_id", fragment.getIntOr("OrderId", 0));
		order.putInt("link_index", fragment.getIntOr("LinkIndex", 0));
		order.putBoolean("is_final_link", fragment.getBooleanOr("IsFinalLink", false));
		order.putInt("fragment_index", fragment.getIntOr("Index", 0));
		order.putBoolean("is_final", fragment.getBooleanOr("IsFinal", false));
		move(fragment, "OrderContext", order, "order_context");
		components.put("create:package_order_data", order);
	}

	static void completeBlockEntityData(String id, CompoundTag components) {
		if (!(components.get("minecraft:block_entity_data") instanceof CompoundTag data) || data.contains("id"))
			return;
		Identifier item = Identifier.tryParse(id);
		if (item != null && BuiltInRegistries.ITEM.getValue(item) instanceof BlockItem blockItem)
			for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE)
				if (type.isValid(blockItem.getBlock()
					.defaultBlockState())) {
					data.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)
						.toString());
					return;
				}
		components.remove("minecraft:block_entity_data");
	}

	static void convertLectern(CompoundTag lectern) {
		CompoundTag components = new CompoundTag();
		if (lectern.remove("Controller") instanceof CompoundTag controller)
			move(controller.getCompoundOrEmpty("components"), "create:linked_controller_items", components, "items");
		else if (lectern.get("ControllerData") instanceof CompoundTag data)
			moveInventory(data, "Items", components, "items");
		else
			moveInventory(lectern, "ControllerFreq", components, "items");
		move(components, "items", lectern, "ControllerData");
	}

	private static void moveClipboard(OldWorldUpgrade upgrade, CompoundTag tag, CompoundTag components) {
		if (!tag.contains("Pages") && !tag.contains("Type") && !tag.contains("CopiedValues"))
			return;

		ListTag pages = new ListTag();
		if (tag.remove("Pages") instanceof ListTag oldPages)
			for (CompoundTag oldPage : oldPages.compoundStream()
				.toList()) {
				ListTag page = new ListTag();
				for (CompoundTag oldEntry : oldPage.getListOrEmpty("Entries")
					.compoundStream()
					.toList()) {
					CompoundTag entry = new CompoundTag();
					entry.putBoolean("checked", oldEntry.getBooleanOr("Checked", false));
					entry.put("text", upgrade.upgradeText(StringTag.valueOf(oldEntry.getStringOr("Text", ""))));
					entry.put("icon", oldEntry.getCompoundOrEmpty("Icon"));
					entry.putInt("item_amount", oldEntry.getIntOr("ItemAmount", 0));
					page.add(entry);
				}
				pages.add(page);
			}
		components.put("create:clipboard_pages", pages);
		moveEnum(tag, "Type", components, "create:clipboard_type", ClipboardType.values());
		if (tag.remove("Readonly") != null)
			components.put("create:clipboard_read_only", new CompoundTag());
		move(tag, "CopiedValues", components, "create:clipboard_copied_values");
		move(tag, "PreviouslyOpenedPage", components, "create:clipboard_previously_opened_page");
	}

	static void convertCannonOptions(CompoundTag cannon) {
		if (cannon.get("Options") instanceof CompoundTag options && options.contains("ReplaceMode"))
			cannon.put("Options", rename(options, Map.of("ReplaceMode", "replace_mode", "SkipMissing", "skip_missing",
				"ReplaceTileEntities", "replace_block_entities")));
	}

	private static void move(CompoundTag tag, String key, CompoundTag components, String component) {
		Tag value = tag.remove(key);
		if (value != null)
			components.put(component, value);
	}

	private static void moveInventory(CompoundTag tag, String key, CompoundTag components, String component) {
		if (!(tag.remove(key) instanceof CompoundTag inventory))
			return;
		ListTag contents = new ListTag();
		OldWorldUpgrade.slots(inventory)
			.forEach((slot, item) -> {
				CompoundTag entry = new CompoundTag();
				entry.putInt("slot", slot);
				entry.put("item", item);
				contents.add(entry);
			});
		components.put(component, contents);
	}

	private static <T extends Enum<T> & StringRepresentable> void moveEnum(CompoundTag tag, String key,
		CompoundTag components, String component, T[] values) {
		Tag value = tag.remove(key);
		for (T constant : List.of(values)) {
			boolean matches = value instanceof NumericTag number && number.intValue() == constant.ordinal()
				|| value instanceof StringTag name && name.value()
					.toLowerCase(Locale.ROOT)
					.equals(constant.name()
						.toLowerCase(Locale.ROOT));
			if (matches)
				components.putString(component, constant.getSerializedName());
		}
	}

	private static CompoundTag rename(CompoundTag tag, Map<String, String> names) {
		CompoundTag renamed = new CompoundTag();
		names.forEach((from, to) -> {
			if (tag.contains(from))
				renamed.put(to, tag.get(from));
		});
		return renamed;
	}
}
