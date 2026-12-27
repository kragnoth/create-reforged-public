package com.simibubi.create.foundation.data.upgrade;

import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

class OldFilterRules {

	private static final Map<String, String> VALUE_KEYS = Map.of("create:in_tag", "tag", "create:in_item_group", "group",
		"create:added_by", "modId", "create:has_enchant", "enchantId", "create:shulker_fill_level", "level",
		"create:has_color", "color", "create:has_fluid", "fluidId", "create:has_name", "name", "create:book_author",
		"author", "create:book_copy", "generation");

	static ListTag convert(ListTag rules) {
		ListTag converted = new ListTag();
		for (CompoundTag rule : rules.compoundStream()
			.toList()) {
			CompoundTag attribute = attribute(rule.contains("attributeId") ? rule : fromOlderForm(rule));
			if (attribute == null)
				continue;
			CompoundTag entry = new CompoundTag();
			entry.put("attribute", attribute);
			entry.putBoolean("inverted", rule.getBooleanOr("Inverted", false));
			converted.add(entry);
		}
		return converted;
	}

	private static CompoundTag fromOlderForm(CompoundTag rule) {
		CompoundTag converted = new CompoundTag();
		for (String key : rule.keySet()) {
			if (!(rule.get(key) instanceof CompoundTag old))
				continue;
			if (key.equals("standard_trait")) {
				old.keySet()
					.stream()
					.findFirst()
					.ifPresent(trait -> converted.putString("attributeId", "create:" + trait.toLowerCase(Locale.ROOT)));
				return converted;
			}
			String type = "create:" + key;
			converted.merge(old);
			converted.putString("attributeId", type);
			if (key.equals("in_tag"))
				converted.putString("tag", old.getStringOr("space", "minecraft") + ":" + old.getStringOr("path", ""));
			else if (old.contains("id") && VALUE_KEYS.containsKey(type))
				converted.put(VALUE_KEYS.get(type), old.get("id"));
			return converted;
		}
		return converted;
	}

	@Nullable
	private static CompoundTag attribute(CompoundTag rule) {
		String type = rule.getStringOr("attributeId", "");
		Identifier id = Identifier.tryParse(type);
		if (id == null || !CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE.containsKey(id))
			return null;
		CompoundTag attribute = new CompoundTag();
		attribute.putString("type", type);
		String key = VALUE_KEYS.get(type);
		if (key == null) {
			attribute.put("value", new CompoundTag());
			return attribute;
		}
		Tag value = value(type, rule.get(key));
		if (value == null)
			return null;
		attribute.put("value", value);
		return attribute;
	}

	@Nullable
	private static Tag value(String type, @Nullable Tag old) {
		if (old instanceof NumericTag number)
			return type.equals("create:has_color") ? StringTag.valueOf(DyeColor.byId(number.intValue())
				.getSerializedName()) : IntTag.valueOf(number.intValue());
		if (!(old instanceof StringTag string))
			return null;
		String name = string.value();
		if (type.equals("create:has_enchant") && name.equals("minecraft:sweeping"))
			name = "minecraft:sweeping_edge";
		Identifier id = Identifier.tryParse(name);
		boolean known = switch (type) {
		case "create:in_tag" -> id != null;
		case "create:has_fluid" -> id != null && BuiltInRegistries.FLUID.containsKey(id);
		case "create:in_item_group" -> id != null && BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(id);
		case "create:has_enchant" -> id != null && isEnchantment(id);
		default -> true;
		};
		return known ? StringTag.valueOf(name) : null;
	}

	private static boolean isEnchantment(Identifier id) {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		return server != null && server.registryAccess()
			.lookupOrThrow(Registries.ENCHANTMENT)
			.get(ResourceKey.create(Registries.ENCHANTMENT, id))
			.isPresent();
	}
}
