package com.simibubi.create.foundation.data.upgrade;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.fixes.References;

public class OldWorldUpgrade {

	public static final int VERSION_1_20_1 = 3465;
	public static final int VERSION_1_21_1 = 3955;
	private static final int FIRST_COMPONENT_VERSION = 3820;

	private static final Set<DataFixTypes> UPGRADED_TYPES = Set.of(DataFixTypes.CHUNK, DataFixTypes.ENTITY_CHUNK,
		DataFixTypes.STRUCTURE, DataFixTypes.PLAYER, DataFixTypes.LEVEL, DataFixTypes.HOTBAR);

	private static final Set<String> CREATE_DATA_KEYS = Set.of("CreateToolboxData", "BypassCrushingWheel");
	private static final Set<String> TEXT_KEYS =
		Set.of("CustomName", "PrevTrainName", "RawCustomText", "CustomText", "Component");
	private static final Set<String> POSITION_LISTS = Set.of("MirrorChildren", "DeferredBlocks", "Connections");
	private static final Set<String> DIRECTION_KEYS =
		Set.of("Ringing", "PreferredSpoutput", "DisabledSpoutput", "StackEnteredFrom");
	private static final Set<String> SLOT_LIST_OWNERS = Set.of("create:schematicannon", "create:schematic_table");

	private final DataFixer fixer;
	private final int from;
	private final int to;

	private OldWorldUpgrade(DataFixer fixer, int from, int to) {
		this.fixer = fixer;
		this.from = from;
		this.to = to;
	}

	public static void upgrade(DataFixTypes type, DataFixer fixer, Object data, int from, int to) {
		if (from > VERSION_1_21_1 || to <= VERSION_1_21_1 || !UPGRADED_TYPES.contains(type))
			return;
		if (data instanceof CompoundTag root)
			new OldWorldUpgrade(fixer, from, to).visitChildren(root, false, "");
	}

	static OldWorldUpgrade forSavedData(DataFixer fixer, int from) {
		return new OldWorldUpgrade(fixer, from, SharedConstants.getCurrentVersion()
			.dataVersion()
			.version());
	}

	CompoundTag upgradeCreateData(CompoundTag data) {
		visitChildren(data, true, "");
		return data;
	}

	private Tag visit(Tag tag, String key, boolean inList, boolean stored, String owner) {
		if (tag instanceof ListTag list) {
			for (int i = 0; i < list.size(); i++)
				list.set(i, visit(list.get(i), key, true, stored, owner));
			return list;
		}

		if (stored && tag instanceof StringTag string)
			return visitString(string, key, owner);
		if (!(tag instanceof CompoundTag compound))
			return tag;

		if (isItem(compound))
			return visitItem(compound, stored);

		String id = compound.getStringOr("id", "");
		if (id.startsWith("create:")) {
			stored = true;
			owner = id;
			renamePersistentData(compound);
		} else if (stored && !id.isEmpty() && isPassenger(key, inList)) {
			compound = update(References.ENTITY, compound, from);
			stored = false;
		} else if (stored && !id.isEmpty() && key.equals("Data")) {
			compound = update(References.BLOCK_ENTITY, compound, from);
			stored = false;
		}

		if (!stored) {
			visitChildren(compound, false, owner);
			return compound;
		}

		if (isBlockState(compound))
			return update(References.BLOCK_STATE, compound, from);
		if (isPosition(compound) && !key.equals("Pivot") && (!inList || POSITION_LISTS.contains(key)))
			return toIntArray(compound);

		if (owner.equals("create:clipboard") || owner.equals("create:backtank"))
			convertItemHolder(compound, owner);
		visitChildren(compound, true, owner);
		return convertLayout(compound, key, inList, owner);
	}

	private void visitChildren(CompoundTag compound, boolean stored, String owner) {
		moveCreatePersistentData(compound);
		for (String key : List.copyOf(compound.keySet())) {
			if (stored && isComponentMap(key, compound.get(key))) {
				compound.put(key, upgradeComponents(compound.getCompoundOrEmpty(key)));
				continue;
			}
			boolean createData = stored || key.startsWith("create:") || CREATE_DATA_KEYS.contains(key);
			compound.put(key, visit(compound.get(key), key, false, createData, owner));
		}
	}

	private static boolean isPassenger(String key, boolean inList) {
		return inList ? key.equals("Passengers") : key.matches("Seat\\d+");
	}

	private static boolean isComponentMap(String key, Tag value) {
		return value instanceof CompoundTag && (key.equals("components") || key.equals("Components"));
	}

	private Tag visitString(StringTag string, String key, String owner) {
		String value = string.value();
		if (DIRECTION_KEYS.contains(key) || owner.equals("create:flap_display") && key.matches("Dye\\d+"))
			return StringTag.valueOf(value.toLowerCase(Locale.ROOT));
		boolean text = TEXT_KEYS.contains(key) || key.equals("Text") && owner.equals("create:flap_display");
		return text ? upgradeText(string) : string;
	}

	Tag upgradeText(StringTag json) {
		String value = json.value();
		if (value.isEmpty() || "{[\"".indexOf(value.charAt(0)) == -1)
			return json;
		return fixer.update(References.TEXT_COMPONENT, new Dynamic<Tag>(NbtOps.INSTANCE, json),
			Math.min(from, VERSION_1_21_1), to)
			.getValue();
	}

	private CompoundTag update(TypeReference type, CompoundTag tag, int version) {
		return (CompoundTag) fixer.update(type, new Dynamic<Tag>(NbtOps.INSTANCE, tag), version, to)
			.getValue();
	}

	static boolean isItem(CompoundTag tag) {
		return tag.get("id") instanceof StringTag
			&& (tag.get("Count") instanceof NumericTag || tag.get("count") instanceof NumericTag);
	}

	private static boolean isBlockState(CompoundTag tag) {
		return tag.get("Name") instanceof StringTag name && name.value()
			.contains(":") && (tag.size() == 1 || tag.size() == 2 && tag.get("Properties") instanceof CompoundTag);
	}

	private static boolean isPosition(CompoundTag tag) {
		return tag.size() == 3 && tag.get("X") instanceof NumericTag && tag.get("Y") instanceof NumericTag
			&& tag.get("Z") instanceof NumericTag;
	}

	private static IntArrayTag toIntArray(CompoundTag pos) {
		return new IntArrayTag(new int[] { pos.getIntOr("X", 0), pos.getIntOr("Y", 0), pos.getIntOr("Z", 0) });
	}

	private CompoundTag visitItem(CompoundTag item, boolean stored) {
		boolean hadTag = from < FIRST_COMPONENT_VERSION;
		if (stored) {
			boolean oldItem = item.contains("Count");
			hadTag |= oldItem;
			item = update(References.ITEM_STACK, item, oldItem ? Math.min(from, VERSION_1_20_1) : from);
			if (item.getStringOr("id", "")
				.equals("minecraft:air") && item.size() == 2)
				return new CompoundTag();
		}

		String id = item.getStringOr("id", "");
		if (!(item.get("components") instanceof CompoundTag components))
			return item;

		if (hadTag && id.startsWith("create:"))
			OldItemTags.completeBlockEntityData(id, components);
		Tag customData = components.remove("minecraft:custom_data");
		visitChildren(components, false, "");
		if (customData != null)
			components.put("minecraft:custom_data", customData);
		if (hadTag && id.startsWith("create:") && customData instanceof CompoundTag tag) {
			visitChildren(tag, true, id);
			OldItemTags.moveToComponents(this, id, tag, components);
			if (tag.isEmpty())
				components.remove("minecraft:custom_data");
		}

		ItemComponentLayouts.convert(components);
		if (components.isEmpty())
			item.remove("components");
		return item;
	}

	private CompoundTag upgradeComponents(CompoundTag components) {
		CompoundTag item = new CompoundTag();
		item.putString("id", "minecraft:stone");
		item.putInt("count", 1);
		item.put("components", components);
		return visitItem(item, true).getCompoundOrEmpty("components");
	}

	private void renamePersistentData(CompoundTag tag) {
		if (tag.contains("ForgeData") && !tag.contains("NeoForgeData"))
			tag.put("NeoForgeData", tag.remove("ForgeData"));
	}

	private static void moveCreatePersistentData(CompoundTag tag) {
		if (!(tag.get("ForgeData") instanceof CompoundTag old))
			return;
		for (String key : CREATE_DATA_KEYS) {
			Tag value = old.remove(key);
			if (value == null)
				continue;
			CompoundTag data = tag.getCompoundOrEmpty("NeoForgeData");
			data.put(key, value);
			tag.put("NeoForgeData", data);
		}
	}

	private static void convertBlueprint(CompoundTag tag) {
		for (String key : List.of("Facing", "Orientation"))
			if (tag.get(key) instanceof NumericTag side)
				tag.putString(key, Direction.from3DDataValue(side.intValue())
					.getSerializedName());
		if (tag.contains("TileX") && !tag.contains("block_pos"))
			tag.put("block_pos", new IntArrayTag(new int[] { tag.getIntOr("TileX", 0), tag.getIntOr("TileY", 0),
				tag.getIntOr("TileZ", 0) }));
	}

	private void convertItemHolder(CompoundTag block, String owner) {
		if (owner.equals("create:clipboard")) {
			if (block.get("Item") instanceof CompoundTag item && isItem(item) && !block.contains("components")) {
				block.remove("Item");
				putComponents(block, "components", item);
			}
			return;
		}

		if (block.get("VanillaTag") instanceof CompoundTag tag && !block.contains("Components")) {
			block.remove("VanillaTag");
			CompoundTag item = new CompoundTag();
			item.putString("id", "create:copper_backtank");
			item.putByte("Count", (byte) 1);
			item.put("tag", tag);
			putComponents(block, "Components", item);
		}
	}

	private void putComponents(CompoundTag block, String key, CompoundTag item) {
		visitItem(item, true).getCompound("components")
			.ifPresent(components -> block.put(key, components));
	}

	private Tag convertLayout(CompoundTag tag, String key, boolean inList, String owner) {
		if (from < FIRST_COMPONENT_VERSION) {
			if (owner.equals("create:lectern_controller"))
				OldItemTags.convertLectern(tag);
			Tag converted = OldLogistics.convert(tag, key, inList);
			if (converted != tag)
				return converted;
		}

		if (tag.get("FluidName") instanceof StringTag) {
			CompoundTag fluid = convertFluid(tag);
			if (tag.contains("Capacity")) {
				List.of("FluidName", "Amount", "Tag")
					.forEach(tag::remove);
				return tag.merge(fluid);
			}
			if (!key.equals("OpenEnd"))
				return fluid;
			tag.put("Fluid", fluid);
			List.of("FluidName", "Amount", "Tag")
				.forEach(tag::remove);
			return tag;
		}

		if (inList && POSITION_LISTS.contains(key) && tag.size() == 1 && tag.get("Pos") instanceof IntArrayTag pos)
			return pos;

		if (tag.get("Size") instanceof NumericTag size && tag.get("Items") instanceof ListTag
			&& !owner.endsWith("toolbox") && !SLOT_LIST_OWNERS.contains(owner)) {
			ListTag stacks = toStackList(tag, size.intValue());
			if (owner.equals("create:crafting_blueprint") || key.equals("OfflineBuffer"))
				return stacks;
			tag.remove("Size");
			tag.remove("Items");
			tag.put("stacks", stacks);
		}

		if (tag.get("TankContent") instanceof CompoundTag content && !content.contains("stacks")) {
			CompoundTag fluid = unwrapFluid(content);
			if (inList && key.endsWith("Tanks")) {
				tag.put("TankContent", fluid);
			} else {
				CompoundTag tank = new CompoundTag();
				ListTag stacks = new ListTag();
				stacks.add(fluid);
				tank.put("stacks", stacks);
				tag.put("TankContent", tank);
			}
		}

		switch (owner) {
		case "create:hose_pulley" -> convertHosePulley(tag);
		case "create:crushing_wheel_controller" -> tag.getIntArray("Entity")
			.filter(uuid -> uuid.length == 4)
			.ifPresent(uuid -> tag.putString("Entity", UUIDUtil.uuidFromIntArray(uuid)
				.toString()));
		case "create:crafting_blueprint" -> convertBlueprint(tag);
		case "create:weighted_ejector" -> convertEjector(tag);
		case "create:stock_ticker" -> convertHiddenCategories(tag);
		case "create:schematicannon" -> OldItemTags.convertCannonOptions(tag);
		default -> {
		}
		}

		if (key.equals("create:minecart_controller") && !tag.contains("Data")) {
			CompoundTag controller = new CompoundTag();
			if (tag.contains("Type"))
				controller.put("Type", tag.remove("Type"));
			controller.put("Data", tag);
			return controller;
		}

		if (tag.contains("Blocks") || key.equals("EntityPositioning"))
			OldContraptionStorage.convert(tag);

		if (key.equals("SubContraptions") && tag.get("Location") instanceof CompoundTag face && face.contains("Pos")) {
			CompoundTag location = new CompoundTag();
			location.put("pos", face.get("Pos"));
			location.putString("direction", face.getStringOr("Face", "up")
				.toLowerCase(Locale.ROOT));
			tag.put("Location", location);
		}
		return tag;
	}

	private static void convertHosePulley(CompoundTag tag) {
		if (!(tag.get("Tank") instanceof CompoundTag tank))
			return;
		CompoundTag fluid = unwrapFluid(tank);
		if (fluid.isEmpty())
			tag.remove("Tank");
		else
			tag.put("Tank", fluid);
	}

	private static void convertEjector(CompoundTag tag) {
		if (tag.get("Lid") instanceof CompoundTag lid)
			tag.put("Lid", FloatTag.valueOf(lid.getFloatOr("Value", 1)));

		if (!(tag.get("LaunchedItems") instanceof ListTag launched) || tag.contains("LaunchedTimes"))
			return;
		ListTag stacks = new ListTag();
		ListTag times = new ListTag();
		launched.compoundStream()
			.filter(entry -> entry.contains("Item"))
			.forEach(entry -> {
				stacks.add(entry.get("Item"));
				times.add(IntTag.valueOf(entry.getIntOr("Location", 0)));
			});
		tag.put("LaunchedItems", stacks);
		tag.put("LaunchedTimes", times);
	}

	private static void convertHiddenCategories(CompoundTag tag) {
		if (!(tag.get("HiddenCategories") instanceof ListTag hidden))
			return;
		CompoundTag byPlayer = new CompoundTag();
		hidden.compoundStream()
			.forEach(entry -> entry.getIntArray("Id")
				.filter(uuid -> uuid.length == 4)
				.ifPresent(uuid -> {
					ListTag indices = new ListTag();
					for (int index : entry.getIntArray("Indices")
						.orElse(new int[0]))
						indices.add(IntTag.valueOf(index));
					byPlayer.put(UUIDUtil.uuidFromIntArray(uuid)
						.toString(), indices);
				}));
		tag.put("HiddenCategories", byPlayer);
	}

	private static CompoundTag unwrapFluid(CompoundTag tank) {
		if (tank.contains("Fluid"))
			return tank.getCompoundOrEmpty("Fluid");
		return tank.contains("id") ? tank : new CompoundTag();
	}

	private static CompoundTag convertFluid(CompoundTag old) {
		CompoundTag fluid = new CompoundTag();
		String id = old.getStringOr("FluidName", "minecraft:empty");
		int amount = old.getIntOr("Amount", 0);
		if (id.equals("minecraft:empty") || amount <= 0)
			return fluid;

		fluid.putString("id", id);
		fluid.putInt("amount", amount);
		CompoundTag tag = old.getCompoundOrEmpty("Tag");
		CompoundTag components = new CompoundTag();
		tag.getString("Bottle")
			.ifPresent(bottle -> components.putString("create:potion_fluid_bottle_type", bottle.toLowerCase(Locale.ROOT)));
		tag.getString("Potion")
			.ifPresent(potion -> {
				CompoundTag contents = new CompoundTag();
				contents.putString("potion", potion);
				components.put("minecraft:potion_contents", contents);
			});
		if (!components.isEmpty())
			fluid.put("components", components);
		return fluid;
	}

	static Map<Integer, CompoundTag> slots(CompoundTag inventory) {
		Map<Integer, CompoundTag> slots = new TreeMap<>();
		if (inventory.get("stacks") instanceof ListTag stacks) {
			for (int i = 0; i < stacks.size(); i++)
				if (stacks.get(i) instanceof CompoundTag stack && !stack.isEmpty())
					slots.put(i, stack);
			return slots;
		}
		inventory.getListOrEmpty("Items")
			.compoundStream()
			.forEach(entry -> {
				CompoundTag stack = entry.copy();
				stack.remove("Slot");
				if (isItem(stack))
					slots.put(entry.getIntOr("Slot", 0), stack);
			});
		return slots;
	}

	private static ListTag toStackList(CompoundTag inventory, int size) {
		Map<Integer, CompoundTag> slots = slots(inventory);
		ListTag stacks = new ListTag();
		for (int i = 0; i < size; i++)
			stacks.add(slots.getOrDefault(i, new CompoundTag()));
		return stacks;
	}
}
