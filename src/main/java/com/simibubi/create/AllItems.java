package com.simibubi.create;

import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperItem;
import com.simibubi.create.content.equipment.blueprint.BlueprintItem;
import com.simibubi.create.foundation.item.UncontainableBlockItem;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryWandItem;
import net.minecraft.world.food.FoodProperties;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import com.simibubi.create.content.legacy.RefinedRadianceItem;
import com.simibubi.create.content.legacy.ShadowSteelItem;
import com.simibubi.create.content.legacy.ChromaticCompoundItem;
import com.simibubi.create.content.equipment.TreeFertilizerItem;
import com.simibubi.create.content.equipment.BuildersTeaItem;
import java.util.EnumMap;
import java.util.Map;

import com.simibubi.create.content.contraptions.actors.roller.RollerBlockItem;
import com.simibubi.create.content.contraptions.bearing.BlankSailBlockItem;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.simibubi.create.content.contraptions.minecart.MinecartCouplingItem;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockItem;
import com.simibubi.create.content.contraptions.mounted.MinecartContraptionItem;
import com.simibubi.create.content.equipment.BuildersTeaItem;
import com.simibubi.create.content.equipment.TreeFertilizerItem;
import com.simibubi.create.content.equipment.armor.AllArmorMaterials;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import com.simibubi.create.content.equipment.goggles.GogglesItem;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.fluids.tank.FluidTankItem;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem;
import com.simibubi.create.content.kinetics.gearbox.VerticalGearboxItem;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmItem;
import com.simibubi.create.content.kinetics.press.AssemblyOperatorBlockItem;
import com.simibubi.create.content.kinetics.simpleRelays.CogwheelBlockItem;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockItem;
import com.simibubi.create.content.legacy.ChromaticCompoundItem;
import com.simibubi.create.content.legacy.RefinedRadianceItem;
import com.simibubi.create.content.legacy.ShadowSteelItem;
import com.simibubi.create.content.logistics.chute.ChuteItem;
import com.simibubi.create.content.logistics.depot.EjectorItem;
import com.simibubi.create.content.logistics.filter.AttributeFilterItem;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.ListFilterItem;
import com.simibubi.create.content.logistics.funnel.FunnelItem;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelItem;
import com.simibubi.create.content.logistics.vault.ItemVaultItem;
import com.simibubi.create.content.materials.ExperienceNuggetItem;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockItem;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.content.redstone.contact.RedstoneContactItem;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.content.schematics.SchematicAndQuillItem;
import com.simibubi.create.content.schematics.SchematicItem;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.equipment.armor.AllArmorMaterials;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.DivingBootsItem;
import com.simibubi.create.content.equipment.armor.DivingHelmetItem;
import net.minecraft.world.item.equipment.ArmorType;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.content.logistics.depot.EjectorItem;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelItem;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockItem;
import com.simibubi.create.content.contraptions.mounted.MinecartContraptionItem;
import com.simibubi.create.content.contraptions.minecart.MinecartCouplingItem;
import com.simibubi.create.content.redstone.contact.RedstoneContactItem;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockItem;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockItem;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockItem;
import com.simibubi.create.content.equipment.armor.CardboardArmorItem;
import com.simibubi.create.content.equipment.tool.AllToolMaterials;
import com.simibubi.create.content.equipment.tool.CardboardSwordItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortItem;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockItem;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockItem;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockItem;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem;
import com.simibubi.create.content.trains.schedule.ScheduleItem;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem;
import com.simibubi.create.content.trains.graph.EdgePointType;
public class AllItems {

	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Create.ID);

	public static final DeferredItem<Item> ANDESITE_ALLOY = ITEMS.registerSimpleItem("andesite_alloy");

	public static final DeferredItem<BlockItem> SHAFT = ITEMS.registerSimpleBlockItem(AllBlocks.SHAFT);
	public static final DeferredItem<CogwheelBlockItem> COGWHEEL = ITEMS.registerItem("cogwheel",
		p -> new CogwheelBlockItem(AllBlocks.COGWHEEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<CogwheelBlockItem> LARGE_COGWHEEL = ITEMS.registerItem("large_cogwheel",
		p -> new CogwheelBlockItem(AllBlocks.LARGE_COGWHEEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> GEARSHIFT = ITEMS.registerSimpleBlockItem(AllBlocks.GEARSHIFT);
	public static final DeferredItem<BlockItem> CLUTCH = ITEMS.registerSimpleBlockItem(AllBlocks.CLUTCH);
	public static final DeferredItem<BlockItem> ENCASED_CHAIN_DRIVE = ITEMS.registerSimpleBlockItem(AllBlocks.ENCASED_CHAIN_DRIVE);
	public static final DeferredItem<BlockItem> CHAIN_CONVEYOR = ITEMS.registerSimpleBlockItem(AllBlocks.CHAIN_CONVEYOR);
	public static final DeferredItem<PackagePortItem> PACKAGE_FROGPORT = ITEMS.registerItem("package_frogport",
		p -> new PackagePortItem(AllBlocks.PACKAGE_FROGPORT.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final java.util.Map<net.minecraft.world.item.DyeColor, DeferredItem<PackagePortItem>> PACKAGE_POSTBOXES =
		new java.util.EnumMap<>(net.minecraft.world.item.DyeColor.class);
	static {
		AllBlocks.PACKAGE_POSTBOXES.forEach((colour, block) -> PACKAGE_POSTBOXES.put(colour,
			ITEMS.registerItem(colour.getSerializedName() + "_postbox", p -> new PackagePortItem(block.get(), p),
				p -> p.useBlockDescriptionPrefix())));
	}
	public static final DeferredItem<BlockItem> ADJUSTABLE_CHAIN_GEARSHIFT =
		ITEMS.registerSimpleBlockItem(AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT);
	public static final DeferredItem<BlockItem> GEARBOX = ITEMS.registerSimpleBlockItem(AllBlocks.GEARBOX);
	public static final DeferredItem<VerticalGearboxItem> VERTICAL_GEARBOX =
		ITEMS.registerItem("vertical_gearbox", VerticalGearboxItem::new);
	public static final DeferredItem<BlockItem> CREATIVE_MOTOR =
		ITEMS.registerSimpleBlockItem(AllBlocks.CREATIVE_MOTOR, p -> p.rarity(Rarity.EPIC));

	public static final DeferredItem<BlockItem> WATER_WHEEL = ITEMS.registerSimpleBlockItem(AllBlocks.WATER_WHEEL);
	public static final DeferredItem<LargeWaterWheelBlockItem> LARGE_WATER_WHEEL = ITEMS.registerItem("large_water_wheel",
		p -> new LargeWaterWheelBlockItem(AllBlocks.LARGE_WATER_WHEEL.get(), p), p -> p.useBlockDescriptionPrefix());

	public static final DeferredItem<BlockItem> ANDESITE_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.ANDESITE_CASING);
	public static final DeferredItem<BlockItem> COPPER_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.COPPER_CASING);
	public static final DeferredItem<BlockItem> BRASS_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.BRASS_CASING);
	public static final DeferredItem<BeltConnectorItem> BELT_CONNECTOR =
		ITEMS.registerItem("belt_connector", BeltConnectorItem::new);
	public static final DeferredItem<BlockItem> DEPOT = ITEMS.registerSimpleBlockItem(AllBlocks.DEPOT);
	public static final DeferredItem<EjectorItem> WEIGHTED_EJECTOR = ITEMS.registerItem("weighted_ejector",
		p -> new EjectorItem(AllBlocks.WEIGHTED_EJECTOR.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> BASIN = ITEMS.registerSimpleBlockItem(AllBlocks.BASIN);

	public static final DeferredItem<BlockItem> ENCASED_FAN = ITEMS.registerSimpleBlockItem(AllBlocks.ENCASED_FAN);
	public static final DeferredItem<BlockItem> NOZZLE = ITEMS.registerSimpleBlockItem(AllBlocks.NOZZLE);
	public static final DeferredItem<Item> PROPELLER = ITEMS.registerSimpleItem("propeller");
	public static final DeferredItem<BlockItem> MILLSTONE = ITEMS.registerSimpleBlockItem(AllBlocks.MILLSTONE);
	public static final DeferredItem<BlockItem> CRUSHING_WHEEL = ITEMS.registerSimpleBlockItem(AllBlocks.CRUSHING_WHEEL);
	public static final DeferredItem<BlockItem> SPEEDOMETER = ITEMS.registerSimpleBlockItem(AllBlocks.SPEEDOMETER);
	public static final DeferredItem<BlockItem> STRESSOMETER = ITEMS.registerSimpleBlockItem(AllBlocks.STRESSOMETER);

	public static final DeferredItem<AssemblyOperatorBlockItem> MECHANICAL_MIXER = ITEMS.registerItem("mechanical_mixer",
		p -> new AssemblyOperatorBlockItem(AllBlocks.MECHANICAL_MIXER.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> MECHANICAL_SAW = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_SAW);
	public static final DeferredItem<AssemblyOperatorBlockItem> DEPLOYER = ITEMS.registerItem("deployer",
		p -> new AssemblyOperatorBlockItem(AllBlocks.DEPLOYER.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<AssemblyOperatorBlockItem> MECHANICAL_PRESS = ITEMS.registerItem("mechanical_press",
		p -> new AssemblyOperatorBlockItem(AllBlocks.MECHANICAL_PRESS.get(), p), p -> p.useBlockDescriptionPrefix());

	public static final DeferredItem<ArmItem> MECHANICAL_ARM = ITEMS.registerItem("mechanical_arm",
		p -> new ArmItem(AllBlocks.MECHANICAL_ARM.get(), p), p -> p.useBlockDescriptionPrefix());

	public static final DeferredItem<BlockItem> ZINC_ORE = ITEMS.registerSimpleBlockItem(AllBlocks.ZINC_ORE);
	public static final DeferredItem<BlockItem> DEEPSLATE_ZINC_ORE =
		ITEMS.registerSimpleBlockItem(AllBlocks.DEEPSLATE_ZINC_ORE);
	public static final DeferredItem<BlockItem> RAW_ZINC_BLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.RAW_ZINC_BLOCK);
	public static final DeferredItem<BlockItem> ZINC_BLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.ZINC_BLOCK);
	public static final DeferredItem<Item> RAW_ZINC = ITEMS.registerSimpleItem("raw_zinc");
	public static final DeferredItem<Item> ZINC_INGOT = ITEMS.registerSimpleItem("zinc_ingot");
	public static final DeferredItem<Item> ZINC_NUGGET = ITEMS.registerSimpleItem("zinc_nugget");
	public static final DeferredItem<BlockItem> BRASS_BLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.BRASS_BLOCK);
	public static final DeferredItem<Item> BRASS_INGOT = ITEMS.registerSimpleItem("brass_ingot");
	public static final DeferredItem<Item> BRASS_NUGGET = ITEMS.registerSimpleItem("brass_nugget");
	public static final DeferredItem<Item> CRUSHED_ZINC = ITEMS.registerSimpleItem("crushed_raw_zinc");

	public static final DeferredItem<ExperienceNuggetItem> EXP_NUGGET =
		ITEMS.registerItem("experience_nugget", ExperienceNuggetItem::new, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<Item> CRUSHED_IRON = ITEMS.registerSimpleItem("crushed_raw_iron");
	public static final DeferredItem<Item> CRUSHED_COPPER = ITEMS.registerSimpleItem("crushed_raw_copper");
	public static final DeferredItem<Item> CRUSHED_GOLD = ITEMS.registerSimpleItem("crushed_raw_gold");
	public static final DeferredItem<Item> CINDER_FLOUR = ITEMS.registerSimpleItem("cinder_flour");
	public static final DeferredItem<Item> POWDERED_OBSIDIAN = ITEMS.registerSimpleItem("powdered_obsidian");

	public static final DeferredItem<AssemblyOperatorBlockItem> SPOUT = ITEMS.registerItem("spout",
		p -> new AssemblyOperatorBlockItem(AllBlocks.SPOUT.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> ITEM_DRAIN = ITEMS.registerSimpleBlockItem(AllBlocks.ITEM_DRAIN);

	public static final DeferredItem<BlockItem> FLUID_PIPE = ITEMS.registerSimpleBlockItem(AllBlocks.FLUID_PIPE);
	public static final DeferredItem<BlockItem> MECHANICAL_PUMP = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_PUMP);
	public static final DeferredItem<BlockItem> FLUID_VALVE = ITEMS.registerSimpleBlockItem(AllBlocks.FLUID_VALVE);
	public static final DeferredItem<BlockItem> SMART_FLUID_PIPE = ITEMS.registerSimpleBlockItem(AllBlocks.SMART_FLUID_PIPE);
	public static final DeferredItem<BlockItem> HOSE_PULLEY = ITEMS.registerSimpleBlockItem(AllBlocks.HOSE_PULLEY);
	public static final DeferredItem<FluidTankItem> FLUID_TANK = ITEMS.registerItem("fluid_tank",
		p -> new FluidTankItem(AllBlocks.FLUID_TANK.get(), p), p -> p.useBlockDescriptionPrefix());

	public static final DeferredItem<BlockItem> STEAM_ENGINE = ITEMS.registerSimpleBlockItem(AllBlocks.STEAM_ENGINE);

	public static final DeferredItem<FunnelItem> ANDESITE_FUNNEL = ITEMS.registerItem("andesite_funnel",
		p -> new FunnelItem(AllBlocks.ANDESITE_FUNNEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<FunnelItem> BRASS_FUNNEL = ITEMS.registerItem("brass_funnel",
		p -> new FunnelItem(AllBlocks.BRASS_FUNNEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BeltTunnelItem> ANDESITE_TUNNEL = ITEMS.registerItem("andesite_tunnel",
		p -> new BeltTunnelItem(AllBlocks.ANDESITE_TUNNEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BeltTunnelItem> BRASS_TUNNEL = ITEMS.registerItem("brass_tunnel",
		p -> new BeltTunnelItem(AllBlocks.BRASS_TUNNEL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<ItemVaultItem> ITEM_VAULT = ITEMS.registerItem("item_vault",
		p -> new ItemVaultItem(AllBlocks.ITEM_VAULT.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> REDSTONE_LINK = ITEMS.registerSimpleBlockItem(AllBlocks.REDSTONE_LINK);
	public static final DeferredItem<TrackTargetingBlockItem> TRACK_SIGNAL = ITEMS.registerItem("track_signal",
		p -> new TrackTargetingBlockItem(AllBlocks.TRACK_SIGNAL.get(), p, EdgePointType.SIGNAL), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<TrackTargetingBlockItem> TRACK_OBSERVER = ITEMS.registerItem("track_observer",
		p -> new TrackTargetingBlockItem(AllBlocks.TRACK_OBSERVER.get(), p, EdgePointType.OBSERVER), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> SMART_OBSERVER = ITEMS.registerSimpleBlockItem(AllBlocks.SMART_OBSERVER);
	public static final DeferredItem<FactoryPanelBlockItem> FACTORY_GAUGE = ITEMS.registerItem("factory_gauge",
		p -> new FactoryPanelBlockItem(AllBlocks.FACTORY_GAUGE.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> THRESHOLD_SWITCH =
		ITEMS.registerSimpleBlockItem(AllBlocks.THRESHOLD_SWITCH);
	public static final DeferredItem<BlockItem> ANALOG_LEVER = ITEMS.registerSimpleBlockItem(AllBlocks.ANALOG_LEVER);
	public static final DeferredItem<BlockItem> PULSE_REPEATER = ITEMS.registerSimpleBlockItem(AllBlocks.PULSE_REPEATER);
	public static final DeferredItem<BlockItem> PULSE_EXTENDER = ITEMS.registerSimpleBlockItem(AllBlocks.PULSE_EXTENDER);
	public static final DeferredItem<BlockItem> PULSE_TIMER = ITEMS.registerSimpleBlockItem(AllBlocks.PULSE_TIMER);
	public static final DeferredItem<BlockItem> POWERED_LATCH = ITEMS.registerSimpleBlockItem(AllBlocks.POWERED_LATCH);
	public static final DeferredItem<BlockItem> POWERED_TOGGLE_LATCH =
		ITEMS.registerSimpleBlockItem(AllBlocks.POWERED_TOGGLE_LATCH);
	public static final DeferredItem<ChuteItem> CHUTE = ITEMS.registerItem("chute",
		p -> new ChuteItem(AllBlocks.CHUTE.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> INDUSTRIAL_IRON_BLOCK =
		ITEMS.registerSimpleBlockItem(AllBlocks.INDUSTRIAL_IRON_BLOCK);

	public static final DeferredItem<BlazeBurnerBlockItem> EMPTY_BLAZE_BURNER =
		ITEMS.registerItem("empty_blaze_burner", BlazeBurnerBlockItem::empty);
	public static final DeferredItem<BlazeBurnerBlockItem> BLAZE_BURNER = ITEMS.registerItem("blaze_burner",
		p -> BlazeBurnerBlockItem.withBlaze(AllBlocks.BLAZE_BURNER.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<Item> BLAZE_CAKE_BASE = ITEMS.registerSimpleItem("blaze_cake_base");
	public static final DeferredItem<Item> BLAZE_CAKE = ITEMS.registerSimpleItem("blaze_cake");
	public static final DeferredItem<Item> CREATIVE_BLAZE_CAKE =
		ITEMS.registerItem("creative_blaze_cake", Item::new, p -> p.rarity(Rarity.EPIC));

	public static final DeferredItem<WrenchItem> WRENCH = ITEMS.registerItem("wrench", WrenchItem::new,
		p -> p.stacksTo(1));
	public static final DeferredItem<GogglesItem> GOGGLES = ITEMS.registerItem("goggles", GogglesItem::new,
		p -> p.stacksTo(1)
			.equippable(EquipmentSlot.HEAD));

	public static final DeferredItem<SandPaperItem> SAND_PAPER = ITEMS.registerItem("sand_paper", SandPaperItem::new);
	public static final DeferredItem<SandPaperItem> RED_SAND_PAPER =
		ITEMS.registerItem("red_sand_paper", SandPaperItem::new);

	public static final DeferredItem<Item> ROSE_QUARTZ = ITEMS.registerSimpleItem("rose_quartz");
	public static final DeferredItem<Item> POLISHED_ROSE_QUARTZ = ITEMS.registerSimpleItem("polished_rose_quartz");
	public static final DeferredItem<Item> ELECTRON_TUBE = ITEMS.registerSimpleItem("electron_tube");
	public static final DeferredItem<Item> TRANSMITTER = ITEMS.registerSimpleItem("transmitter");
	public static final DeferredItem<SymmetryWandItem> WAND_OF_SYMMETRY = ITEMS.registerItem("wand_of_symmetry",
		SymmetryWandItem::new, p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
	public static final DeferredItem<PotatoCannonItem> POTATO_CANNON = ITEMS.registerItem("potato_cannon",
		PotatoCannonItem::new, p -> p.durability(100).enchantable(1));
	public static final DeferredItem<ExtendoGripItem> EXTENDO_GRIP = ITEMS.registerItem("extendo_grip",
		ExtendoGripItem::new, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<LinkedControllerItem> LINKED_CONTROLLER = ITEMS.registerItem("linked_controller",
		LinkedControllerItem::new, p -> p.stacksTo(1));
	public static final DeferredItem<BlockItem> ROSE_QUARTZ_BLOCK =
		ITEMS.registerSimpleBlockItem(AllBlocks.ROSE_QUARTZ_BLOCK);
	public static final DeferredItem<BlockItem> ROSE_QUARTZ_TILES =
		ITEMS.registerSimpleBlockItem(AllBlocks.ROSE_QUARTZ_TILES);
	public static final DeferredItem<BlockItem> SMALL_ROSE_QUARTZ_TILES =
		ITEMS.registerSimpleBlockItem(AllBlocks.SMALL_ROSE_QUARTZ_TILES);

	public static final DeferredItem<Item> WHEAT_FLOUR = ITEMS.registerSimpleItem("wheat_flour");
	public static final DeferredItem<Item> COPPER_SHEET = ITEMS.registerSimpleItem("copper_sheet");
	public static final DeferredItem<Item> BRASS_SHEET = ITEMS.registerSimpleItem("brass_sheet");
	public static final DeferredItem<Item> IRON_SHEET = ITEMS.registerSimpleItem("iron_sheet");
	public static final DeferredItem<Item> WHISK = ITEMS.registerSimpleItem("whisk");
	public static final DeferredItem<Item> BRASS_HAND = ITEMS.registerSimpleItem("brass_hand");
	public static final DeferredItem<Item> GOLDEN_SHEET = ITEMS.registerSimpleItem("golden_sheet");
	public static final DeferredItem<Item> PRECISION_MECHANISM = ITEMS.registerSimpleItem("precision_mechanism");
	public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_PRECISION_MECHANISM =
		ITEMS.registerItem("incomplete_precision_mechanism", SequencedAssemblyItem::new);
	public static final DeferredItem<BlockItem> METAL_GIRDER = ITEMS.registerSimpleBlockItem(AllBlocks.METAL_GIRDER);
	public static final DeferredItem<BlockItem> MECHANICAL_DRILL = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_DRILL);

	public static final DeferredItem<BlockItem> HAND_CRANK = ITEMS.registerSimpleBlockItem(AllBlocks.HAND_CRANK);
	public static final DeferredItem<BlockItem> ROTATION_SPEED_CONTROLLER =
		ITEMS.registerSimpleBlockItem(AllBlocks.ROTATION_SPEED_CONTROLLER);
	public static final DeferredItem<BlockItem> SEQUENCED_GEARSHIFT =
		ITEMS.registerSimpleBlockItem(AllBlocks.SEQUENCED_GEARSHIFT);
	public static final DeferredItem<BlockItem> COPPER_VALVE_HANDLE =
		ITEMS.registerSimpleBlockItem(AllBlocks.COPPER_VALVE_HANDLE);
	public static final Map<DyeColor, DeferredItem<BlockItem>> DYED_VALVE_HANDLES = new EnumMap<>(DyeColor.class);

	static {
		AllBlocks.DYED_VALVE_HANDLES.forEach((colour, block) ->
			DYED_VALVE_HANDLES.put(colour, ITEMS.registerSimpleBlockItem(block)));
	}

	public static final Map<DyeColor, DeferredItem<UncontainableBlockItem>> TOOLBOXES = new EnumMap<>(DyeColor.class);

	static {
		AllBlocks.TOOLBOXES.forEach((colour, block) -> TOOLBOXES.put(colour,
			ITEMS.registerItem(colour.getSerializedName() + "_toolbox", p -> new UncontainableBlockItem(block.get(), p),
				p -> p.useBlockDescriptionPrefix())));
	}
	public static final Map<DyeColor, DeferredItem<BlockItem>> SEATS = new EnumMap<>(DyeColor.class);

	static {
		AllBlocks.SEATS.forEach((colour, block) -> SEATS.put(colour, ITEMS.registerSimpleBlockItem(block)));
	}
	public static final Map<String, DeferredItem<TableClothBlockItem>> TABLE_CLOTHS = new java.util.LinkedHashMap<>();

	static {
		AllBlocks.allTableCloths().forEach(block -> TABLE_CLOTHS.put(block.getId().getPath(),
			ITEMS.registerItem(block.getId().getPath(), p -> new TableClothBlockItem(block.get(), p),
				p -> p.useBlockDescriptionPrefix())));
	}

	public static final DeferredItem<ShoppingListItem> SHOPPING_LIST = ITEMS.registerItem("shopping_list",
		ShoppingListItem::new, p -> p.stacksTo(1));
	public static final DeferredItem<ListFilterItem> FILTER = ITEMS.registerItem("filter", FilterItem::regular);
	public static final DeferredItem<com.simibubi.create.content.logistics.filter.PackageFilterItem> PACKAGE_FILTER =
		ITEMS.registerItem("package_filter", com.simibubi.create.content.logistics.filter.PackageFilterItem::new);
	public static final DeferredItem<AttributeFilterItem> ATTRIBUTE_FILTER =
		ITEMS.registerItem("attribute_filter", FilterItem::attribute);
	public static final DeferredItem<BlockItem> LINEAR_CHASSIS = ITEMS.registerSimpleBlockItem(AllBlocks.LINEAR_CHASSIS);
	public static final DeferredItem<BlockItem> RADIAL_CHASSIS = ITEMS.registerSimpleBlockItem(AllBlocks.RADIAL_CHASSIS);
	public static final DeferredItem<BlankSailBlockItem> SAIL = ITEMS.registerItem("white_sail",
		p -> new BlankSailBlockItem(AllBlocks.SAIL.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> SAIL_FRAME = ITEMS.registerSimpleBlockItem(AllBlocks.SAIL_FRAME);
	public static final DeferredItem<BlockItem> SECONDARY_LINEAR_CHASSIS = ITEMS.registerSimpleBlockItem(AllBlocks.SECONDARY_LINEAR_CHASSIS);

	public static final DeferredItem<RedstoneContactItem> REDSTONE_CONTACT = ITEMS.registerItem("redstone_contact",
		p -> new RedstoneContactItem(AllBlocks.REDSTONE_CONTACT.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> STICKER = ITEMS.registerSimpleBlockItem(AllBlocks.STICKER);
	public static final DeferredItem<BlockItem> TRAIN_CONTROLS = ITEMS.registerSimpleBlockItem(AllBlocks.TRAIN_CONTROLS);
	public static final DeferredItem<BlockItem> CONTRAPTION_CONTROLS = ITEMS.registerSimpleBlockItem(AllBlocks.CONTRAPTION_CONTROLS);
	public static final DeferredItem<BlockItem> GANTRY_CARRIAGE = ITEMS.registerSimpleBlockItem(AllBlocks.GANTRY_CARRIAGE);
	public static final DeferredItem<BlockItem> GANTRY_SHAFT = ITEMS.registerSimpleBlockItem(AllBlocks.GANTRY_SHAFT);
	public static final DeferredItem<RollerBlockItem> MECHANICAL_ROLLER = ITEMS.registerItem("mechanical_roller",
		p -> new RollerBlockItem(AllBlocks.MECHANICAL_ROLLER.get(), p.useBlockDescriptionPrefix()));
	public static final DeferredItem<BlockItem> PORTABLE_STORAGE_INTERFACE = ITEMS.registerSimpleBlockItem(AllBlocks.PORTABLE_STORAGE_INTERFACE);
	public static final DeferredItem<BlockItem> PORTABLE_FLUID_INTERFACE = ITEMS.registerSimpleBlockItem(AllBlocks.PORTABLE_FLUID_INTERFACE);
	public static final DeferredItem<BlockItem> MECHANICAL_HARVESTER = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_HARVESTER);
	public static final DeferredItem<BlockItem> MECHANICAL_PLOUGH = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_PLOUGH);
	public static final DeferredItem<CartAssemblerBlockItem> CART_ASSEMBLER = ITEMS.registerItem("cart_assembler",
		p -> new CartAssemblerBlockItem(AllBlocks.CART_ASSEMBLER.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> CONTROLLER_RAIL = ITEMS.registerSimpleBlockItem(AllBlocks.CONTROLLER_RAIL);
	public static final DeferredItem<MinecartCouplingItem> MINECART_COUPLING =
		ITEMS.registerItem("minecart_coupling", MinecartCouplingItem::new);
	public static final DeferredItem<MinecartContraptionItem> MINECART_CONTRAPTION =
		ITEMS.registerItem("minecart_contraption", MinecartContraptionItem::rideable);
	public static final DeferredItem<MinecartContraptionItem> FURNACE_MINECART_CONTRAPTION =
		ITEMS.registerItem("furnace_minecart_contraption", MinecartContraptionItem::furnace);
	public static final DeferredItem<MinecartContraptionItem> CHEST_MINECART_CONTRAPTION =
		ITEMS.registerItem("chest_minecart_contraption", MinecartContraptionItem::chest);
	public static final DeferredItem<BlockItem> MECHANICAL_BEARING = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_BEARING);
	public static final DeferredItem<BlockItem> WINDMILL_BEARING = ITEMS.registerSimpleBlockItem(AllBlocks.WINDMILL_BEARING);
	public static final DeferredItem<BlockItem> CLOCKWORK_BEARING = ITEMS.registerSimpleBlockItem(AllBlocks.CLOCKWORK_BEARING);
	public static final DeferredItem<BlockItem> MECHANICAL_PISTON = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_PISTON);
	public static final DeferredItem<BlockItem> STICKY_MECHANICAL_PISTON = ITEMS.registerSimpleBlockItem(AllBlocks.STICKY_MECHANICAL_PISTON);
	public static final DeferredItem<BlockItem> PISTON_EXTENSION_POLE = ITEMS.registerSimpleBlockItem(AllBlocks.PISTON_EXTENSION_POLE);
	public static final DeferredItem<BlockItem> ROPE_PULLEY = ITEMS.registerSimpleBlockItem(AllBlocks.ROPE_PULLEY);
	public static final DeferredItem<BlockItem> ELEVATOR_PULLEY = ITEMS.registerSimpleBlockItem(AllBlocks.ELEVATOR_PULLEY);
	public static final DeferredItem<TrackTargetingBlockItem> TRACK_STATION = ITEMS.registerItem("track_station",
		p -> new TrackTargetingBlockItem(AllBlocks.TRACK_STATION.get(), p, EdgePointType.STATION),
		p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<ScheduleItem> SCHEDULE = ITEMS.registerItem("schedule", ScheduleItem::new);
	public static final DeferredItem<BlockItem> ELEVATOR_CONTACT = ITEMS.registerSimpleBlockItem(AllBlocks.ELEVATOR_CONTACT);

	public static final DeferredItem<DivingHelmetItem> COPPER_DIVING_HELMET = ITEMS.registerItem("copper_diving_helmet",
		DivingHelmetItem::new, p -> AllArmorMaterials.helmet(p, AllArmorMaterials.COPPER));
	public static final DeferredItem<BacktankItem> COPPER_BACKTANK = ITEMS.registerItem("copper_backtank",
		p -> new BacktankItem(AllBlocks.COPPER_BACKTANK.get(), p), p -> AllArmorMaterials.chest(p, AllArmorMaterials.COPPER));
	public static final DeferredItem<DivingBootsItem> COPPER_DIVING_BOOTS = ITEMS.registerItem("copper_diving_boots",
		DivingBootsItem::new, p -> p.humanoidArmor(AllArmorMaterials.COPPER, ArmorType.BOOTS));
	public static final DeferredItem<DivingHelmetItem> NETHERITE_DIVING_HELMET = ITEMS.registerItem("netherite_diving_helmet",
		DivingHelmetItem::new, p -> AllArmorMaterials.helmet(p, AllArmorMaterials.NETHERITE).fireResistant());
	public static final DeferredItem<BacktankItem> NETHERITE_BACKTANK = ITEMS.registerItem("netherite_backtank",
		p -> new BacktankItem(AllBlocks.NETHERITE_BACKTANK.get(), p),
		p -> AllArmorMaterials.chest(p, AllArmorMaterials.NETHERITE).fireResistant());
	public static final DeferredItem<DivingBootsItem> NETHERITE_DIVING_BOOTS = ITEMS.registerItem("netherite_diving_boots",
		DivingBootsItem::new, p -> p.humanoidArmor(AllArmorMaterials.NETHERITE, ArmorType.BOOTS).fireResistant());
	public static final DeferredItem<SuperGlueItem> SUPER_GLUE = ITEMS.registerItem("super_glue", SuperGlueItem::new,
		p -> p.stacksTo(1).durability(99));
	public static final DeferredItem<BlockItem> BOUND_CARDBOARD_BLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.BOUND_CARDBOARD_BLOCK);
	public static final DeferredItem<BlockItem> CARDBOARD_BLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.CARDBOARD_BLOCK);
	public static final DeferredItem<BlockItem> PACKAGER = ITEMS.registerSimpleBlockItem(AllBlocks.PACKAGER);
	public static final DeferredItem<BlockItem> REPACKAGER = ITEMS.registerSimpleBlockItem(AllBlocks.REPACKAGER);
	static {
		for (com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle style : com.simibubi.create.content.logistics.box.PackageStyles.STYLES)
			ITEMS.registerItem(style.getItemId().getPath(),
				p -> new com.simibubi.create.content.logistics.box.PackageItem(p, style), p -> p.stacksTo(1));
	}
	public static final DeferredItem<BlockItem> EXPERIENCE_BLOCK =
		ITEMS.registerSimpleBlockItem(AllBlocks.EXPERIENCE_BLOCK, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<BlockItem> PLACARD = ITEMS.registerSimpleBlockItem(AllBlocks.PLACARD);
	public static final DeferredItem<BlockItem> RAILWAY_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.RAILWAY_CASING);
	public static final DeferredItem<BlockItem> REFINED_RADIANCE_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.REFINED_RADIANCE_CASING);
	public static final DeferredItem<BlockItem> ROSE_QUARTZ_LAMP = ITEMS.registerSimpleBlockItem(AllBlocks.ROSE_QUARTZ_LAMP);
	public static final DeferredItem<BlockItem> SHADOW_STEEL_CASING = ITEMS.registerSimpleBlockItem(AllBlocks.SHADOW_STEEL_CASING);

	public static final DeferredItem<Item> STURDY_SHEET = ITEMS.registerSimpleItem("sturdy_sheet");
	public static final DeferredItem<Item> UNPROCESSED_OBSIDIAN_SHEET = ITEMS.registerSimpleItem("unprocessed_obsidian_sheet");
	public static final DeferredItem<Item> PULP = ITEMS.registerSimpleItem("pulp");
	public static final DeferredItem<Item> DOUGH = ITEMS.registerSimpleItem("dough");
	public static final DeferredItem<Item> CARDBOARD = ITEMS.registerSimpleItem("cardboard");
	public static final DeferredItem<CardboardArmorItem> CARDBOARD_HELMET = ITEMS.registerItem("cardboard_helmet",
		CardboardArmorItem::new, p -> p.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.HELMET));
	public static final DeferredItem<CardboardArmorItem> CARDBOARD_CHESTPLATE = ITEMS.registerItem("cardboard_chestplate",
		CardboardArmorItem::new, p -> p.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.CHESTPLATE));
	public static final DeferredItem<CardboardArmorItem> CARDBOARD_LEGGINGS = ITEMS.registerItem("cardboard_leggings",
		CardboardArmorItem::new, p -> p.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.LEGGINGS));
	public static final DeferredItem<CardboardArmorItem> CARDBOARD_BOOTS = ITEMS.registerItem("cardboard_boots",
		CardboardArmorItem::new, p -> p.humanoidArmor(AllArmorMaterials.CARDBOARD, ArmorType.BOOTS));
	public static final DeferredItem<CardboardSwordItem> CARDBOARD_SWORD = ITEMS.registerItem("cardboard_sword",
		CardboardSwordItem::new, p -> p.sword(AllToolMaterials.CARDBOARD, 3, 1)
			.component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
	public static final DeferredItem<Item> CRUSHED_OSMIUM = ITEMS.registerSimpleItem("crushed_raw_osmium");
	public static final DeferredItem<Item> CRUSHED_PLATINUM = ITEMS.registerSimpleItem("crushed_raw_platinum");
	public static final DeferredItem<Item> CRUSHED_SILVER = ITEMS.registerSimpleItem("crushed_raw_silver");
	public static final DeferredItem<Item> CRUSHED_TIN = ITEMS.registerSimpleItem("crushed_raw_tin");
	public static final DeferredItem<Item> CRUSHED_LEAD = ITEMS.registerSimpleItem("crushed_raw_lead");
	public static final DeferredItem<Item> CRUSHED_QUICKSILVER = ITEMS.registerSimpleItem("crushed_raw_quicksilver");
	public static final DeferredItem<Item> CRUSHED_ALUMINUM = ITEMS.registerSimpleItem("crushed_raw_aluminum");
	public static final DeferredItem<Item> CRUSHED_URANIUM = ITEMS.registerSimpleItem("crushed_raw_uranium");
	public static final DeferredItem<Item> CRUSHED_NICKEL = ITEMS.registerSimpleItem("crushed_raw_nickel");
	public static final DeferredItem<Item> BAR_OF_CHOCOLATE = food("bar_of_chocolate", 6, .3f);
	public static final DeferredItem<Item> SWEET_ROLL = food("sweet_roll", 6, .8f);
	public static final DeferredItem<Item> CHOCOLATE_BERRIES = food("chocolate_glazed_berries", 7, .8f);
	public static final DeferredItem<Item> HONEYED_APPLE = food("honeyed_apple", 8, .8f);
	public static final DeferredItem<WorldshaperItem> WORLDSHAPER = ITEMS.registerItem("handheld_worldshaper",
		WorldshaperItem::new, p -> p.rarity(Rarity.EPIC));
	public static final DeferredItem<BlueprintItem> CRAFTING_BLUEPRINT =
		ITEMS.registerItem("crafting_blueprint", BlueprintItem::new);
	public static final DeferredItem<BuildersTeaItem> BUILDERS_TEA =
		ITEMS.registerItem("builders_tea", BuildersTeaItem::new, BuildersTeaItem::properties);
	public static final DeferredItem<TreeFertilizerItem> TREE_FERTILIZER =
		ITEMS.registerItem("tree_fertilizer", TreeFertilizerItem::new);
	public static final DeferredItem<ChromaticCompoundItem> CHROMATIC_COMPOUND =
		ITEMS.registerItem("chromatic_compound", ChromaticCompoundItem::new, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<ShadowSteelItem> SHADOW_STEEL =
		ITEMS.registerItem("shadow_steel", ShadowSteelItem::new, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<RefinedRadianceItem> REFINED_RADIANCE =
		ITEMS.registerItem("refined_radiance", RefinedRadianceItem::new, p -> p.rarity(Rarity.UNCOMMON));
	public static final DeferredItem<ClipboardBlockItem> CLIPBOARD = ITEMS.registerItem("clipboard",
		p -> new ClipboardBlockItem(AllBlocks.CLIPBOARD.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> COPYCAT_PANEL = ITEMS.registerSimpleBlockItem(AllBlocks.COPYCAT_PANEL);
	public static final DeferredItem<BlockItem> COPYCAT_STEP = ITEMS.registerSimpleBlockItem(AllBlocks.COPYCAT_STEP);
	public static final DeferredItem<Item> EMPTY_SCHEMATIC =
		ITEMS.registerItem("empty_schematic", Item::new, p -> p.stacksTo(1));
	public static final DeferredItem<SchematicAndQuillItem> SCHEMATIC_AND_QUILL =
		ITEMS.registerItem("schematic_and_quill", SchematicAndQuillItem::new, p -> p.stacksTo(1));
	public static final DeferredItem<SchematicItem> SCHEMATIC =
		ITEMS.registerItem("schematic", SchematicItem::new, p -> p.stacksTo(1));
	public static final DeferredItem<BlockItem> SCHEMATIC_TABLE = ITEMS.registerSimpleBlockItem(AllBlocks.SCHEMATIC_TABLE);
	public static final DeferredItem<BlockItem> SCHEMATICANNON = ITEMS.registerSimpleBlockItem(AllBlocks.SCHEMATICANNON);
	public static final DeferredItem<BlockItem> DESK_BELL = ITEMS.registerSimpleBlockItem(AllBlocks.DESK_BELL);
	public static final DeferredItem<BlockItem> HAUNTED_BELL = ITEMS.registerSimpleBlockItem(AllBlocks.HAUNTED_BELL);
	public static final DeferredItem<BlockItem> PECULIAR_BELL = ITEMS.registerSimpleBlockItem(AllBlocks.PECULIAR_BELL);
	public static final DeferredItem<Item> CRAFTER_SLOT_COVER = ITEMS.registerSimpleItem("crafter_slot_cover");
	public static final DeferredItem<BlockItem> MECHANICAL_CRAFTER = ITEMS.registerSimpleBlockItem(AllBlocks.MECHANICAL_CRAFTER);
	public static final DeferredItem<BlockItem> CUCKOO_CLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.CUCKOO_CLOCK);
	public static final DeferredItem<BlockItem> FLYWHEEL = ITEMS.registerSimpleBlockItem(AllBlocks.FLYWHEEL);
	public static final DeferredItem<BlockItem> MYSTERIOUS_CUCKOO_CLOCK = ITEMS.registerSimpleBlockItem(AllBlocks.MYSTERIOUS_CUCKOO_CLOCK);
	public static final DeferredItem<BlockItem> TURNTABLE = ITEMS.registerSimpleBlockItem(AllBlocks.TURNTABLE);
	public static final DeferredItem<BlockItem> STEAM_WHISTLE = ITEMS.registerSimpleBlockItem(AllBlocks.STEAM_WHISTLE);
	public static final DeferredItem<FluidTankItem> CREATIVE_FLUID_TANK = ITEMS.registerItem("creative_fluid_tank",
		p -> new FluidTankItem(AllBlocks.CREATIVE_FLUID_TANK.get(), p), p -> p.useBlockDescriptionPrefix()
			.rarity(Rarity.EPIC));
	public static final DeferredItem<BlockItem> DISPLAY_BOARD = ITEMS.registerSimpleBlockItem(AllBlocks.DISPLAY_BOARD);
	public static final DeferredItem<com.simibubi.create.content.trains.track.TrackBlockItem> TRACK =
		ITEMS.registerItem("track", p -> new com.simibubi.create.content.trains.track.TrackBlockItem(AllBlocks.TRACK.get(), p.useBlockDescriptionPrefix()));
	public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_TRACK =
		ITEMS.registerItem("incomplete_track", SequencedAssemblyItem::new);
	public static final DeferredItem<RedstoneRequesterBlockItem> REDSTONE_REQUESTER = ITEMS.registerItem(
		"redstone_requester", p -> new RedstoneRequesterBlockItem(AllBlocks.REDSTONE_REQUESTER.get(), p),
		p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<DisplayLinkBlockItem> DISPLAY_LINK = ITEMS.registerItem("display_link",
		p -> new DisplayLinkBlockItem(AllBlocks.DISPLAY_LINK.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<LogisticallyLinkedBlockItem> STOCK_LINK = ITEMS.registerItem("stock_link",
		p -> new LogisticallyLinkedBlockItem(AllBlocks.STOCK_LINK.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<LogisticallyLinkedBlockItem> STOCK_TICKER = ITEMS.registerItem("stock_ticker",
		p -> new LogisticallyLinkedBlockItem(AllBlocks.STOCK_TICKER.get(), p), p -> p.useBlockDescriptionPrefix());
	public static final DeferredItem<BlockItem> ORANGE_NIXIE_TUBE = ITEMS.registerSimpleBlockItem(AllBlocks.ORANGE_NIXIE_TUBE);
	public static final DeferredItem<BlockItem> CREATIVE_CRATE = ITEMS.registerSimpleBlockItem(AllBlocks.CREATIVE_CRATE);
	public static final DeferredItem<BlockItem> ITEM_HATCH = ITEMS.registerSimpleBlockItem(AllBlocks.ITEM_HATCH);
	public static final DeferredItem<BlockItem> SMART_CHUTE = ITEMS.registerSimpleBlockItem(AllBlocks.SMART_CHUTE);

	private static DeferredItem<Item> food(String name, int nutrition, float saturation) {
		return ITEMS.registerItem(name, Item::new, p -> p.food(new FoodProperties.Builder().nutrition(nutrition)
			.saturationModifier(saturation)
			.build()));
	}

	public static final DeferredItem<BlockItem> ANDESITE_ALLOY_BLOCK =
		ITEMS.registerSimpleBlockItem(AllBlocks.ANDESITE_ALLOY_BLOCK);

	public static void register(IEventBus modEventBus) {
		ITEMS.register(modEventBus);
	}

}
