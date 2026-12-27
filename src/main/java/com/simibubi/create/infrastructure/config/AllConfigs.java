package com.simibubi.create.infrastructure.config;

import java.util.LinkedHashMap;
import java.util.Map;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.ContraptionMovementSetting;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

import com.simibubi.create.content.fluids.transfer.FluidManipulationBehaviour.BottomlessFluidMode;
public class AllConfigs {

	private static final Map<String, Double> DEFAULT_IMPACTS = new LinkedHashMap<>();
	private static final Map<String, Double> DEFAULT_CAPACITIES = new LinkedHashMap<>();

	static {
		DEFAULT_IMPACTS.put("shaft", 0d);
		DEFAULT_IMPACTS.put("cogwheel", 0d);
		DEFAULT_IMPACTS.put("large_cogwheel", 0d);
		DEFAULT_IMPACTS.put("gearbox", 0d);
		DEFAULT_IMPACTS.put("gearshift", 0d);
		DEFAULT_IMPACTS.put("clutch", 0d);
		DEFAULT_IMPACTS.put("encased_chain_drive", 0d);
		DEFAULT_IMPACTS.put("adjustable_chain_gearshift", 0d);
		DEFAULT_IMPACTS.put("chain_conveyor", 1d);
		DEFAULT_IMPACTS.put("mechanical_press", 8d);
		DEFAULT_IMPACTS.put("weighted_ejector", 2d);
		DEFAULT_IMPACTS.put("millstone", 4d);
		DEFAULT_IMPACTS.put("crushing_wheel", 8d);
		DEFAULT_IMPACTS.put("mechanical_mixer", 4d);
		DEFAULT_IMPACTS.put("mechanical_pump", 4d);
		DEFAULT_IMPACTS.put("encased_fan", 2d);
		DEFAULT_IMPACTS.put("deployer", 4d);
		DEFAULT_IMPACTS.put("mechanical_arm", 2d);
		DEFAULT_IMPACTS.put("mechanical_saw", 4d);
		DEFAULT_IMPACTS.put("mechanical_drill", 4.0d);
		DEFAULT_IMPACTS.put("mechanical_bearing", 4.0d);
		DEFAULT_IMPACTS.put("elevator_pulley", 4.0d);
		DEFAULT_IMPACTS.put("gantry_shaft", 0d);
		DEFAULT_IMPACTS.put("clockwork_bearing", 4.0d);
		DEFAULT_IMPACTS.put("mechanical_piston", 4.0d);
		DEFAULT_IMPACTS.put("sticky_mechanical_piston", 4.0d);
		DEFAULT_IMPACTS.put("rope_pulley", 4.0d);
		DEFAULT_IMPACTS.put("hose_pulley", 4.0d);
		DEFAULT_IMPACTS.put("copper_backtank", 4.0d);
		DEFAULT_IMPACTS.put("netherite_backtank", 4.0d);
		DEFAULT_IMPACTS.put("mechanical_crafter", 2.0d);
		DEFAULT_IMPACTS.put("cuckoo_clock", 1d);
		DEFAULT_IMPACTS.put("mysterious_cuckoo_clock", 1d);
		DEFAULT_IMPACTS.put("turntable", 4.0d);

		DEFAULT_CAPACITIES.put("creative_motor", 16384d);
		DEFAULT_CAPACITIES.put("water_wheel", 32d);
		DEFAULT_CAPACITIES.put("large_water_wheel", 128d);
		DEFAULT_CAPACITIES.put("steam_engine", 1024d);
		DEFAULT_CAPACITIES.put("copper_valve_handle", 8.0d);
		DEFAULT_CAPACITIES.put("hand_crank", 8.0d);
		DEFAULT_CAPACITIES.put("windmill_bearing", 512.0d);
	}

	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

	static {
		BUILDER.push("kinetics");
	}

	public static final ModConfigSpec.BooleanValue DISABLE_STRESS = BUILDER
		.comment("Disable the Stress mechanic altogether.")
		.define("disableStress", false);

	public static final ModConfigSpec.IntValue MAX_CHAIN_CONVEYOR_LENGTH = BUILDER
		.comment("Maximum length in blocks of chain conveyor connections.")
		.defineInRange("maxChainConveyorLength", 32, 5, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_CHAIN_CONVEYOR_CONNECTIONS = BUILDER
		.comment("Maximum amount of connections each chain conveyor can have.")
		.defineInRange("maxChainConveyorConnections", 4, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue CHAIN_CONVEYOR_CAPACITY = BUILDER
		.comment("The amount of packages a chain conveyor can carry at a time.")
		.defineInRange("chainConveyorCapacity", 20, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue PACKAGE_PORT_RANGE = BUILDER
		.comment("Maximum distance in blocks a Package Port can be placed at from its target.")
		.defineInRange("packagePortRange", 5, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue TOOLBOX_RANGE = BUILDER
		.comment("The maximum distance at which a Toolbox can interact with Players' Inventories.")
		.defineInRange("toolboxRange", 10, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_CART_COUPLING_LENGTH = BUILDER
		.comment("Maximum allowed distance of two coupled minecarts.")
		.defineInRange("maxCartCouplingLength", 32, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue SURVIVAL_CONTRAPTION_PICKUP = BUILDER
		.comment("Whether minecart contraptions can be picked up in survival mode.")
		.define("survivalContraptionPickup", true);
	public static final ModConfigSpec.BooleanValue MINECART_CONTRAPTION_IN_CONTAINERS = BUILDER
		.comment("Whether minecart contraptions can be placed into container items.")
		.define("minecartContraptionInContainers", false);
	public static final ModConfigSpec.BooleanValue HARVEST_PARTIALLY_GROWN = BUILDER
		.comment("Whether harvesters should break crops that aren't fully grown.")
		.define("harvestPartiallyGrown", false);
	public static final ModConfigSpec.BooleanValue HARVESTER_REPLANTS = BUILDER
		.comment("Whether harvesters should replant crops after harvesting.")
		.define("harvesterReplants", true);
	public static final ModConfigSpec.IntValue ROLLER_FILL_DEPTH = BUILDER
		.comment("Maximum depth of blocks filled in using a Mechanical Roller.")
		.defineInRange("rollerFillDepth", 12, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue PSI_TIMEOUT = BUILDER
		.comment("The amount of ticks a portable storage interface waits for transfers until letting contraptions move along.")
		.defineInRange("psiTimeout", 60, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue SEAT_HOSTILE_MOBS = BUILDER
		.comment("Whether hostile mobs walking near a seat will start riding it.")
		.define("seatHostileMobs", true);
	public static final ModConfigSpec.IntValue MAX_ROTATION_SPEED = BUILDER
		.comment("Maximum allowed rotation speed for any kinetic block (RPM).")
		.defineInRange("maxRotationSpeed", 256, 64, 4096);

	public static final ModConfigSpec.IntValue CRUSHING_DAMAGE = BUILDER
		.comment("Damage dealt per hit to a mob caught between two crushing wheels.")
		.defineInRange("crushingDamage", 4, 0, 10);

	public static final ModConfigSpec.IntValue KINETIC_VALIDATION_FREQUENCY = BUILDER
		.comment("Ticks between validation checks of kinetic sources.")
		.defineInRange("kineticValidationFrequency", 60, 5, 1200);

	public static final ModConfigSpec.IntValue MEDIUM_SPEED = BUILDER
		.comment("Minimum speed of rotation to be considered 'medium' (RPM).")
		.defineInRange("mediumSpeed", 30, 1, 4096);

	public static final ModConfigSpec.IntValue FAST_SPEED = BUILDER
		.comment("Minimum speed of rotation to be considered 'fast' (RPM).")
		.defineInRange("fastSpeed", 100, 1, 65535);

	public static final ModConfigSpec.DoubleValue MEDIUM_STRESS_IMPACT = BUILDER
		.comment("[in Stress Units] Minimum stress impact to be considered 'medium'")
		.defineInRange("mediumStressImpact", 4d, 0, 4096);

	public static final ModConfigSpec.DoubleValue HIGH_STRESS_IMPACT = BUILDER
		.comment("[in Stress Units] Minimum stress impact to be considered 'high'")
		.defineInRange("highStressImpact", 8d, 0, 65535);

	public static final ModConfigSpec.DoubleValue MEDIUM_CAPACITY = BUILDER
		.comment("[in Stress Units] Minimum added Capacity by sources to be considered 'medium'")
		.defineInRange("mediumCapacity", 256d, 0, 4096);

	public static final ModConfigSpec.DoubleValue HIGH_CAPACITY = BUILDER
		.comment("[in Stress Units] Minimum added Capacity by sources to be considered 'high'")
		.defineInRange("highCapacity", 1024d, 0, 65535);

	public static final ModConfigSpec.BooleanValue ALLOW_SHAPELESS_IN_MIXER = BUILDER
		.comment("When true, allows any shapeless crafting recipes to be processed by a Mechanical Mixer + Basin.")
		.define("allowShapelessInMixer", true);

	public static final ModConfigSpec.BooleanValue ALLOW_SHAPED_SQUARE_IN_PRESS = BUILDER
		.comment("When true, allows any shaped crafting recipes with 2x2 or 3x3 squares of one item to be processed by a Mechanical Press + Basin.")
		.define("allowShapedSquareInPress", true);

	public static final ModConfigSpec.BooleanValue DISPLAY_LOG_STRIPPING_RECIPES = BUILDER
		.comment("Display vanilla Log-stripping interactions in JEI.")
		.define("displayLogStrippingRecipes", true);

	public static final ModConfigSpec.IntValue MAX_BELT_LENGTH = BUILDER
		.comment("Maximum length in blocks of mechanical belts.")
		.defineInRange("maxBeltLength", 20, 5, Integer.MAX_VALUE);

	public enum DeployerAggroSetting {
		ALL, CREEPERS, NONE
	}

	public static final ModConfigSpec.EnumValue<DeployerAggroSetting> IGNORE_DEPLOYER_ATTACKS = BUILDER
		.comment("Select what mobs should ignore Deployers when attacked by them.")
		.defineEnum("ignoreDeployerAttacks", DeployerAggroSetting.CREEPERS);
	public static final ModConfigSpec.DoubleValue CRANK_HUNGER_MULTIPLIER = BUILDER
		.comment("multiplier used for calculating exhaustion from speed when a crank is turned.")
		.defineInRange("crankHungerMultiplier", .01d, 0, 1);
	public static final ModConfigSpec.IntValue MAX_CHASSIS_RANGE = BUILDER
		.comment("Maximum value of a chassis attachment range.")
		.defineInRange("maxChassisRange", 16, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_BLOCKS_MOVED = BUILDER
		.comment("Maximum amount of blocks in a structure movable by Pistons, Bearings or other means.")
		.defineInRange("maxBlocksMoved", 2048, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.EnumValue<ContraptionMovementSetting> SPAWNER_MOVEMENT = BUILDER
		.comment("Configure how Spawner blocks can be moved by contraptions.")
		.defineEnum("movableSpawners", ContraptionMovementSetting.NO_PICKUP);
	public static final ModConfigSpec.EnumValue<ContraptionMovementSetting> AMETHYST_MOVEMENT = BUILDER
		.comment("Configure how Budding Amethyst can be moved by contraptions.")
		.defineEnum("amethystMovement", ContraptionMovementSetting.NO_PICKUP);
	public static final ModConfigSpec.EnumValue<ContraptionMovementSetting> OBSIDIAN_MOVEMENT = BUILDER
		.comment("Configure how Obsidian blocks can be moved by contraptions.")
		.defineEnum("movableObsidian", ContraptionMovementSetting.UNMOVABLE);
	public static final ModConfigSpec.EnumValue<ContraptionMovementSetting> REINFORCED_DEEPSLATE_MOVEMENT = BUILDER
		.comment("Configure how Reinforced Deepslate blocks can be moved by contraptions.")
		.defineEnum("movableReinforcedDeepslate", ContraptionMovementSetting.UNMOVABLE);
	public static final ModConfigSpec.BooleanValue MOVE_ITEMS_TO_STORAGE = BUILDER
		.comment("Whether items mined or harvested by contraptions should be placed in their mounted storage.")
		.define("moveItemsToStorage", true);
	public static final ModConfigSpec.IntValue AIR_IN_BACKTANK = BUILDER
		.comment("The total amount of air a backtank can hold (seconds of breathing underwater).")
		.defineInRange("airInBacktank", 900, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue ENCHANTED_BACKTANK_CAPACITY = BUILDER
		.comment("The volume of air added by each level of the backtank's Capacity enchantment.")
		.defineInRange("enchantedBacktankCapacity", 300, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue STABILISE_STABLE_CONTRAPTIONS = BUILDER
		.comment("Whether stabilised bearings create a separated entity even on non-rotating contraptions.")
		.define("stabiliseStableContraptions", false);
	public static final ModConfigSpec.IntValue MAX_ROPE_LENGTH = BUILDER
		.comment("Max length of rope available off a Rope Pulley.")
		.defineInRange("maxRopeLength", 384, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_PISTON_POLES = BUILDER
		.comment("Maximum amount of extension poles behind a Mechanical Piston.")
		.defineInRange("maxPistonPoles", 64, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MINIMUM_WINDMILL_SAILS = BUILDER
		.comment("Amount of sail-type blocks required for a windmill to assemble successfully.")
		.defineInRange("minimumWindmillSails", 8, 0, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue NO_DROP_WHEN_CONTRAPTION_REPLACE_BLOCKS = BUILDER
		.comment("Whether to prevent block dropping when contraption is placed inside in-world blocks.")
		.define("noDropWhenContraptionReplaceBlocks", false);
	public static final ModConfigSpec.IntValue MAX_EJECTOR_DISTANCE = BUILDER
		.comment("Max Distance in blocks a Weighted Ejector can throw")
		.defineInRange("maxEjectorDistance", 32, 0, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue EJECTOR_SCAN_INTERVAL = BUILDER
		.comment("Time in ticks until the next item launched by an ejector scans blocks for potential collisions")
		.defineInRange("ejectorScanInterval", 120, 10, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue BRASS_TUNNEL_TIMER = BUILDER
		.comment("The amount of ticks a brass tunnel waits between distributions.")
		.defineInRange("brassTunnelTimer", 10, 1, 10);
	public static final ModConfigSpec.IntValue WINDMILL_SAILS_PER_RPM = BUILDER
		.comment("Number of sail-type blocks required to increase windmill speed by 1RPM.")
		.defineInRange("windmillSailsPerRPM", 8, 1, Integer.MAX_VALUE);

	private static final Map<String, ModConfigSpec.DoubleValue> IMPACTS = new LinkedHashMap<>();
	private static final Map<String, ModConfigSpec.DoubleValue> CAPACITIES = new LinkedHashMap<>();

	static {
		BUILDER.comment("[in Stress Units]",
				"Configure the individual stress impact of mechanical blocks. Note that this cost is doubled for every speed increase it receives.")
			.push("stressImpact");
		DEFAULT_IMPACTS.forEach((id, value) -> IMPACTS.put(id, BUILDER.defineInRange(id, value, 0, Double.MAX_VALUE)));
		BUILDER.pop();

		BUILDER.comment("[in Stress Units]", "Configure how much stress a source can accommodate for.")
			.push("stressCapacity");
		DEFAULT_CAPACITIES.forEach((id, value) -> CAPACITIES.put(id, BUILDER.defineInRange(id, value, 0, Double.MAX_VALUE)));
		BUILDER.pop();

		BUILDER.pop();
	}

	static {
		BUILDER.push("recipes");
	}

	public static final ModConfigSpec.BooleanValue BULK_PRESSING = BUILDER
		.comment("Allow the Mechanical Press to process entire stacks at a time.")
		.define("bulkPressing", false);
	public static final ModConfigSpec.BooleanValue BULK_CUTTING = BUILDER
		.comment("Allow the Mechanical Saw to process entire stacks at a time.")
		.define("bulkCutting", false);
	public static final ModConfigSpec.BooleanValue ALLOW_STONECUTTING_ON_SAW = BUILDER
		.comment("Allow any stonecutting recipes to be processed by a Mechanical Saw.")
		.define("allowStonecuttingOnSaw", true);
	public static final ModConfigSpec.IntValue LIGHT_SOURCE_COUNT_FOR_REFINED_RADIANCE = BUILDER
		.comment("The amount of Light sources destroyed before Chromatic Compound turns into Refined Radiance.")
		.defineInRange("lightSourceCountForRefinedRadiance", 10, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.BooleanValue ENABLE_REFINED_RADIANCE_RECIPE = BUILDER
		.comment("Allow the standard in-world Refined Radiance recipes.")
		.define("enableRefinedRadianceRecipe", true);

	public static final ModConfigSpec.BooleanValue ENABLE_SHADOW_STEEL_RECIPE = BUILDER
		.comment("Allow the standard in-world Shadow Steel recipe.")
		.define("enableShadowSteelRecipe", true);
	public static final ModConfigSpec.BooleanValue ALLOW_BREWING_IN_MIXER = BUILDER
		.comment("Allow supported potions to be brewed by a Mechanical Mixer + Basin.")
		.define("allowBrewingInMixer", true);
	public static final ModConfigSpec.BooleanValue ALLOW_REGULAR_CRAFTING_IN_CRAFTER = BUILDER
		.comment("Allow any standard crafting recipes to be processed by Mechanical Crafters.")
		.define("allowRegularCraftingInCrafter", true);
	public static final ModConfigSpec.IntValue MAX_FIREWORK_INGREDIENTS_IN_CRAFTER = BUILDER
		.comment("The Maximum amount of ingredients that can be used to craft Firework Rockets using Mechanical Crafters.")
		.defineInRange("maxFireworkIngredientsInCrafter", 9, 1, Integer.MAX_VALUE);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("fluids");
	}

	public static final ModConfigSpec.IntValue FLUID_TANK_CAPACITY = BUILDER
		.comment("[in Buckets]", "The amount of liquid a tank can hold per block.")
		.defineInRange("fluidTankCapacity", 8, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue FLUID_TANK_MAX_HEIGHT = BUILDER
		.comment("[in Blocks]", "The maximum height a fluid tank can reach.")
		.defineInRange("fluidTankMaxHeight", 32, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue MECHANICAL_PUMP_RANGE = BUILDER
		.comment("[in Blocks]", "The maximum distance a mechanical pump can push or pull liquids on either side.")
		.defineInRange("mechanicalPumpRange", 16, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue HOSE_PULLEY_RANGE = BUILDER
		.comment("[in Blocks]", "The maximum distance a hose pulley can draw fluid blocks from.")
		.defineInRange("hosePulleyRange", 128, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue HOSE_PULLEY_BLOCK_THRESHOLD = BUILDER
		.comment("[in Blocks]", "[-1 to disable this behaviour]",
			"The minimum amount of fluid blocks the hose pulley needs to find before deeming it an infinite source.")
		.defineInRange("hosePulleyBlockThreshold", 10000, -1, Integer.MAX_VALUE);

	public static final ModConfigSpec.BooleanValue FILL_INFINITE = BUILDER
		.comment("Whether hose pulleys should continue filling up above-threshold sources.")
		.define("fillInfinite", false);

	public static final ModConfigSpec.EnumValue<BottomlessFluidMode> BOTTOMLESS_FLUID_MODE = BUILDER
		.comment("Configure which fluids can be drained infinitely.")
		.defineEnum("bottomlessFluidMode", BottomlessFluidMode.ALLOW_BY_TAG);

	public static final ModConfigSpec.BooleanValue FLUID_FILL_PLACE_FLUID_SOURCE_BLOCKS = BUILDER
		.comment("Whether hose pulleys should be allowed to place fluid sources.")
		.define("fluidFillPlaceFluidSourceBlocks", true);
	public static final ModConfigSpec.BooleanValue PIPES_PLACE_FLUID_SOURCE_BLOCKS = BUILDER
		.comment("Whether open-ended pipes should be allowed to place fluid sources.")
		.define("pipesPlaceFluidSourceBlocks", true);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("logistics");
	}

	public static final ModConfigSpec.IntValue DEFAULT_EXTRACTION_TIMER = BUILDER
		.comment("The amount of ticks a funnel waits between item transferrals, when it is not re-activated by redstone.")
		.defineInRange("defaultExtractionTimer", 8, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue MECHANICAL_ARM_RANGE = BUILDER
		.comment("Maximum distance in blocks a Mechanical Arm can reach across.")
		.defineInRange("mechanicalArmRange", 5, 1, Integer.MAX_VALUE);

	public static final ModConfigSpec.IntValue LINK_RANGE = BUILDER
		.comment("Maximum possible range in blocks of redstone link connections.")
		.defineInRange("linkRange", 256, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue VAULT_CAPACITY = BUILDER
		.comment("The total amount of stacks an item vault can hold per block in size.")
		.defineInRange("vaultCapacity", 20, 1, 2048);
	public static final ModConfigSpec.IntValue MAX_TRACK_PLACEMENT_LENGTH = BUILDER
		.comment("Maximum length of track that can be placed as one batch or turn.")
		.defineInRange("maxTrackPlacementLength", 32, 16, 128);
	public static final ModConfigSpec.IntValue FACTORY_GAUGE_TIMER = BUILDER
		.comment("The amount of ticks a factory gauge waits between requests.")
		.defineInRange("factoryGaugeTimer", 100, 5, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue DISPLAY_LINK_RANGE = BUILDER
		.comment("Maximum possible distance in blocks between display links and their target.")
		.defineInRange("displayLinkRange", 64, 1, Integer.MAX_VALUE);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("encasedFan");
	}

	public static final ModConfigSpec.IntValue FAN_PUSH_DISTANCE = BUILDER
		.comment("Maximum distance in blocks Fans can push entities.")
		.defineInRange("fanPushDistance", 20, 5, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue FAN_PULL_DISTANCE = BUILDER
		.comment("Maximum distance in blocks from where Fans can pull entities.")
		.defineInRange("fanPullDistance", 20, 5, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue FAN_BLOCK_CHECK_RATE = BUILDER
		.comment("Game ticks between Fans checking for anything blocking their air flow.")
		.defineInRange("fanBlockCheckRate", 30, 10, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue FAN_ROTATION_ARGMAX = BUILDER
		.comment("[in Revolutions per Minute]", "Rotation speed at which the maximum stats of fans are reached.")
		.defineInRange("fanRotationArgmax", 256, 64, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue FAN_PROCESSING_TIME = BUILDER
		.comment("Game ticks required for a Fan-based processing recipe to take effect.")
		.defineInRange("fanProcessingTime", 150, 0, Integer.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue FAN_PARTICLE_DENSITY = BUILDER
		.comment("Higher density means more spawned air flow particles.")
		.defineInRange("fanParticleDensity", .5, 0, 1);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("equipment");
	}

	public static final ModConfigSpec.IntValue PLACEMENT_ASSIST_RANGE = BUILDER
		.comment("The maximum amount of blocks a shaft can be extended by placement assist (placing a shaft on a shaft).")
		.defineInRange("placementAssistRange", 12, 3, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_EXTENDO_GRIP_ACTIONS = BUILDER
		.comment("Amount of free Extendo Grip actions provided by one filled Copper Backtank. Set to 0 makes Extendo Grips unbreakable")
		.defineInRange("maxExtendoGripActions", 1000, 0, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_SYMMETRY_WAND_RANGE = BUILDER
		.comment("Maximum distance between the player's block and the mirror of a Wand of Symmetry")
		.defineInRange("maxSymmetryWandRange", 50, 10, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_POTATO_CANNON_SHOTS = BUILDER
		.comment("Amount of free Potato Cannon shots provided by one filled Copper Backtank. Set to 0 makes Potato Cannons unbreakable")
		.defineInRange("maxPotatoCannonShots", 200, 0, Integer.MAX_VALUE);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("trains");
	}

	public static final ModConfigSpec.BooleanValue TRAINS_CAUSE_DAMAGE = BUILDER
		.comment("Whether moving Trains can hurt colliding mobs and players.")
		.define("trainsCauseDamage", true);
	public static final ModConfigSpec.IntValue MAX_ASSEMBLY_LENGTH = BUILDER
		.comment("Maximum length of a Train Stations' assembly track.")
		.defineInRange("maxAssemblyLength", 128, 5, 512);
	public static final ModConfigSpec.IntValue MAX_BOGEY_COUNT = BUILDER
		.comment("Maximum amount of bogeys assembled as a single Train.")
		.defineInRange("maxBogeyCount", 20, 1, 200);
	public static final ModConfigSpec.DoubleValue MANUAL_TRAIN_SPEED_MODIFIER = BUILDER
		.comment("Relative speed of a manually controlled Train compared to a Scheduled one.")
		.defineInRange("manualTrainSpeedModifier", .75, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue TRAIN_TOP_SPEED = BUILDER
		.comment("[in Blocks/Second]", "The top speed of any assembled Train.")
		.defineInRange("trainTopSpeed", 28d, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue TRAIN_TURNING_TOP_SPEED = BUILDER
		.comment("[in Blocks/Second]", "The top speed of Trains during a turn.")
		.defineInRange("trainTurningTopSpeed", 14d, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue TRAIN_ACCELERATION = BUILDER
		.comment("[in Blocks/Second²]", "The acceleration of any assembled Train.")
		.defineInRange("trainAcceleration", 3d, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue POWERED_TRAIN_TOP_SPEED = BUILDER
		.comment("[in Blocks/Second]", "The top speed of powered Trains.")
		.defineInRange("poweredTrainTopSpeed", 40d, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue POWERED_TRAIN_TURNING_TOP_SPEED = BUILDER
		.comment("[in Blocks/Second]", "The top speed of powered Trains during a turn.")
		.defineInRange("poweredTrainTurningTopSpeed", 20d, 0, Float.MAX_VALUE);
	public static final ModConfigSpec.DoubleValue POWERED_TRAIN_ACCELERATION = BUILDER
		.comment("[in Blocks/Second²]", "The acceleration of powered Trains.")
		.defineInRange("poweredTrainAcceleration", 3d, 0, Float.MAX_VALUE);

	static {
		BUILDER.pop();
	}
	private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

	static {
		COMMON_BUILDER.push("worldgen");
	}

	public static final ModConfigSpec.BooleanValue DISABLE_WORLDGEN = COMMON_BUILDER
		.comment("Prevents all worldgen added by Create from taking effect (zinc ore and the striated stone blobs).")
		.define("disableWorldGen", false);

	static {
		COMMON_BUILDER.pop();
	}

	static {
		BUILDER.push("server");
	}

	public static final ModConfigSpec.IntValue TICKRATE_SYNC_TIMER = BUILDER
		.comment("[in Ticks] The amount of time a server waits before sending out tickrate synchronization packets.",
			"These packets help animations to be more accurate when tps is below 20.")
		.defineInRange("tickrateSyncTimer", 20, 5, Integer.MAX_VALUE);

	static {
		BUILDER.pop();
	}

	static {
		BUILDER.push("schematics");
	}
	public static final ModConfigSpec.BooleanValue CREATIVE_PRINT_INCLUDES_AIR = BUILDER
		.comment("Whether placing a Schematic directly in Creative Mode should replace world blocks with Air")
		.define("creativePrintIncludesAir", false);
	public static final ModConfigSpec.IntValue MAX_SCHEMATICS = BUILDER
		.comment("The amount of Schematics a player can upload until previous ones are overwritten.")
		.defineInRange("maxSchematics", 10, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_TOTAL_SCHEMATIC_SIZE = BUILDER
		.comment("[in KiloBytes]", "The maximum allowed file size of uploaded Schematics.")
		.defineInRange("maxTotalSchematicSize", 256, 16, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue MAX_SCHEMATIC_PACKET_SIZE = BUILDER
		.comment("[in Bytes]", "The maximum packet size uploaded Schematics are split into.")
		.defineInRange("maxSchematicPacketSize", 1024, 256, 32767);
	public static final ModConfigSpec.IntValue SCHEMATIC_IDLE_TIMEOUT = BUILDER
		.comment("Amount of game ticks without new packets arriving until an active schematic upload process is discarded.")
		.defineInRange("schematicIdleTimeout", 600, 100, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue SCHEMATICANNON_DELAY = BUILDER
		.comment("Amount of game ticks between shots of the cannon. Higher => Slower")
		.defineInRange("schematicannonDelay", 10, 1, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue SCHEMATICANNON_SHOTS_PER_GUNPOWDER = BUILDER
		.comment("Amount of blocks a Schematicannon can print per Gunpowder item provided.")
		.defineInRange("schematicannonShotsPerGunpowder", 400, 1, Integer.MAX_VALUE);

	static {
		BUILDER.pop();
	}

	public static final ModConfigSpec SPEC = BUILDER.build();
	public static final ModConfigSpec COMMON_SPEC = COMMON_BUILDER.build();

	private static <T> T get(ModConfigSpec.ConfigValue<T> value) {
		return SPEC.isLoaded() ? value.get() : value.getDefault();
	}

	public static boolean trainsCauseDamage() {
		return get(TRAINS_CAUSE_DAMAGE);
	}
	public static int maxAssemblyLength() {
		return get(MAX_ASSEMBLY_LENGTH);
	}
	public static int maxBogeyCount() {
		return get(MAX_BOGEY_COUNT);
	}
	public static float manualTrainSpeedModifier() {
		return get(MANUAL_TRAIN_SPEED_MODIFIER).floatValue();
	}
	public static float trainTopSpeed() {
		return get(TRAIN_TOP_SPEED).floatValue();
	}
	public static float trainTurningTopSpeed() {
		return get(TRAIN_TURNING_TOP_SPEED).floatValue();
	}
	public static float trainAcceleration() {
		return get(TRAIN_ACCELERATION).floatValue();
	}
	public static float poweredTrainTopSpeed() {
		return get(POWERED_TRAIN_TOP_SPEED).floatValue();
	}
	public static float poweredTrainTurningTopSpeed() {
		return get(POWERED_TRAIN_TURNING_TOP_SPEED).floatValue();
	}
	public static float poweredTrainAcceleration() {
		return get(POWERED_TRAIN_ACCELERATION).floatValue();
	}
	public static boolean disableWorldGen() {
		return COMMON_SPEC.isLoaded() ? DISABLE_WORLDGEN.get() : DISABLE_WORLDGEN.getDefault();
	}

	public static boolean creativePrintIncludesAir() {
		return get(CREATIVE_PRINT_INCLUDES_AIR);
	}
	public static int maxSchematics() {
		return get(MAX_SCHEMATICS);
	}
	public static int maxTotalSchematicSize() {
		return get(MAX_TOTAL_SCHEMATIC_SIZE);
	}
	public static int maxSchematicPacketSize() {
		return get(MAX_SCHEMATIC_PACKET_SIZE);
	}
	public static int schematicIdleTimeout() {
		return get(SCHEMATIC_IDLE_TIMEOUT);
	}
	public static int schematicannonDelay() {
		return get(SCHEMATICANNON_DELAY);
	}
	public static int schematicannonShotsPerGunpowder() {
		return get(SCHEMATICANNON_SHOTS_PER_GUNPOWDER);
	}

	public static int tickrateSyncTimer() {
		return get(TICKRATE_SYNC_TIMER);
	}

	public static int placementAssistRange() {
		return get(PLACEMENT_ASSIST_RANGE);
	}

	public static int maxChainConveyorLength() {
		return get(MAX_CHAIN_CONVEYOR_LENGTH);
	}
	public static int maxChainConveyorConnections() {
		return get(MAX_CHAIN_CONVEYOR_CONNECTIONS);
	}
	public static int chainConveyorCapacity() {
		return get(CHAIN_CONVEYOR_CAPACITY);
	}
	public static ContraptionMovementSetting spawnerMovement() {
		return get(SPAWNER_MOVEMENT);
	}
	public static ContraptionMovementSetting amethystMovement() {
		return get(AMETHYST_MOVEMENT);
	}
	public static ContraptionMovementSetting obsidianMovement() {
		return get(OBSIDIAN_MOVEMENT);
	}
	public static ContraptionMovementSetting reinforcedDeepslateMovement() {
		return get(REINFORCED_DEEPSLATE_MOVEMENT);
	}
	public static int maxCartCouplingLength() {
		return get(MAX_CART_COUPLING_LENGTH);
	}
	public static boolean survivalContraptionPickup() {
		return get(SURVIVAL_CONTRAPTION_PICKUP);
	}
	public static boolean minecartContraptionInContainers() {
		return get(MINECART_CONTRAPTION_IN_CONTAINERS);
	}
	public static boolean harvestPartiallyGrown() {
		return get(HARVEST_PARTIALLY_GROWN);
	}
	public static boolean harvesterReplants() {
		return get(HARVESTER_REPLANTS);
	}
	public static boolean seatHostileMobs() {
		return get(SEAT_HOSTILE_MOBS);
	}
	public static int psiTimeout() {
		return get(PSI_TIMEOUT);
	}
	public static int rollerFillDepth() {
		return get(ROLLER_FILL_DEPTH);
	}
	public static boolean disableStress() {
		return get(DISABLE_STRESS);
	}

	public static int maxRotationSpeed() {
		return get(MAX_ROTATION_SPEED);
	}

	public static int vaultCapacity() {
		return get(VAULT_CAPACITY);
	}

	public static int fluidTankCapacity() {
		return get(FLUID_TANK_CAPACITY);
	}

	public static int fluidTankMaxHeight() {
		return get(FLUID_TANK_MAX_HEIGHT);
	}

	public static int mechanicalPumpRange() {
		return get(MECHANICAL_PUMP_RANGE);
	}

	public static int linkRange() {
		return get(LINK_RANGE);
	}
	public static int defaultExtractionTimer() {
		return get(DEFAULT_EXTRACTION_TIMER);
	}

	public static int hosePulleyRange() {
		return get(HOSE_PULLEY_RANGE);
	}

	public static int hosePulleyBlockThreshold() {
		return get(HOSE_PULLEY_BLOCK_THRESHOLD);
	}

	public static boolean fillInfinite() {
		return get(FILL_INFINITE);
	}

	public static BottomlessFluidMode bottomlessFluidMode() {
		return get(BOTTOMLESS_FLUID_MODE);
	}

	public static boolean fluidFillPlaceFluidSourceBlocks() {
		return get(FLUID_FILL_PLACE_FLUID_SOURCE_BLOCKS);
	}
	public static boolean pipesPlaceFluidSourceBlocks() {
		return get(PIPES_PLACE_FLUID_SOURCE_BLOCKS);
	}

	public static int crushingDamage() {
		return get(CRUSHING_DAMAGE);
	}

	public static int kineticValidationFrequency() {
		return get(KINETIC_VALIDATION_FREQUENCY);
	}

	public static int mediumSpeed() {
		return get(MEDIUM_SPEED);
	}

	public static int fastSpeed() {
		return get(FAST_SPEED);
	}

	public static double mediumStressImpact() {
		return get(MEDIUM_STRESS_IMPACT);
	}

	public static double highStressImpact() {
		return get(HIGH_STRESS_IMPACT);
	}

	public static double mediumCapacity() {
		return get(MEDIUM_CAPACITY);
	}

	public static double highCapacity() {
		return get(HIGH_CAPACITY);
	}

	public static int fanPushDistance() {
		return get(FAN_PUSH_DISTANCE);
	}

	public static int fanPullDistance() {
		return get(FAN_PULL_DISTANCE);
	}

	public static int fanBlockCheckRate() {
		return get(FAN_BLOCK_CHECK_RATE);
	}

	public static int fanRotationArgmax() {
		return get(FAN_ROTATION_ARGMAX);
	}

	public static int fanProcessingTime() {
		return get(FAN_PROCESSING_TIME);
	}

	public static double fanParticleDensity() {
		return get(FAN_PARTICLE_DENSITY);
	}

	public static boolean bulkPressing() {
		return get(BULK_PRESSING);
	}

	public static boolean bulkCutting() {
		return get(BULK_CUTTING);
	}

	public static boolean allowStonecuttingOnSaw() {
		return get(ALLOW_STONECUTTING_ON_SAW);
	}

	public static float crankHungerMultiplier() {
		return get(CRANK_HUNGER_MULTIPLIER).floatValue();
	}

	public static int maxChassisRange() {
		return get(MAX_CHASSIS_RANGE);
	}

	public static int maxBlocksMoved() {
		return get(MAX_BLOCKS_MOVED);
	}

	public static Integer toolboxRange() {
		return get(TOOLBOX_RANGE);
	}

	public static int airInBacktank() {
		return get(AIR_IN_BACKTANK);
	}

	public static int enchantedBacktankCapacity() {
		return get(ENCHANTED_BACKTANK_CAPACITY);
	}
	public static boolean moveItemsToStorage() {
		return get(MOVE_ITEMS_TO_STORAGE);
	}

	public static boolean stabiliseStableContraptions() {
		return get(STABILISE_STABLE_CONTRAPTIONS);
	}
	public static int maxRopeLength() {
		return get(MAX_ROPE_LENGTH);
	}
	public static int maxPistonPoles() {
		return get(MAX_PISTON_POLES);
	}

	public static int minimumWindmillSails() {
		return get(MINIMUM_WINDMILL_SAILS);
	}

	public static boolean noDropWhenContraptionReplaceBlocks() {
		return get(NO_DROP_WHEN_CONTRAPTION_REPLACE_BLOCKS);
	}

	public static int brassTunnelTimer() {
		return get(BRASS_TUNNEL_TIMER);
	}

	public static int maxEjectorDistance() {
		return get(MAX_EJECTOR_DISTANCE);
	}

	public static int ejectorScanInterval() {
		return get(EJECTOR_SCAN_INTERVAL);
	}

	public static int windmillSailsPerRPM() {
		return get(WINDMILL_SAILS_PER_RPM);
	}

	public static boolean enableRefinedRadianceRecipe() {
		return get(ENABLE_REFINED_RADIANCE_RECIPE);
	}

	public static boolean enableShadowSteelRecipe() {
		return get(ENABLE_SHADOW_STEEL_RECIPE);
	}

	public static int lightSourceCountForRefinedRadiance() {
		return get(LIGHT_SOURCE_COUNT_FOR_REFINED_RADIANCE);
	}

	public static int maxExtendoGripActions() {
		return get(MAX_EXTENDO_GRIP_ACTIONS);
	}

	public static int maxSymmetryWandRange() {
		return get(MAX_SYMMETRY_WAND_RANGE);
	}

	public static int maxPotatoCannonShots() {
		return get(MAX_POTATO_CANNON_SHOTS);
	}

	public static boolean allowRegularCraftingInCrafter() {
		return get(ALLOW_REGULAR_CRAFTING_IN_CRAFTER);
	}

	public static int maxFireworkIngredientsInCrafter() {
		return get(MAX_FIREWORK_INGREDIENTS_IN_CRAFTER);
	}

	public static int maxTrackPlacementLength() {
		return get(MAX_TRACK_PLACEMENT_LENGTH);
	}
	public static int factoryGaugeTimer() {
		return get(FACTORY_GAUGE_TIMER);
	}
	public static int displayLinkRange() {
		return get(DISPLAY_LINK_RANGE);
	}

	public static double getStressImpact(Identifier blockId) {
		return lookup(IMPACTS, blockId);
	}

	public static double getStressCapacity(Identifier blockId) {
		return lookup(CAPACITIES, blockId);
	}

	private static double lookup(Map<String, ModConfigSpec.DoubleValue> values, Identifier blockId) {
		if (blockId == null || !Create.ID.equals(blockId.getNamespace()))
			return 0;
		ModConfigSpec.DoubleValue value = values.get(blockId.getPath());
		return value == null ? 0 : get(value);
	}

}
