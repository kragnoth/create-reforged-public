package com.simibubi.create.foundation.advancement;

import com.simibubi.create.Create;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AllAdvancements {

	private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
		DeferredRegister.create(Registries.TRIGGER_TYPE, Create.ID);

	public static final CreateAdvancement ROOT = external("root");
	public static final CreateAdvancement ANDESITE = external("andesite_alloy");
	public static final CreateAdvancement ANDESITE_CASING = create("andesite_casing");
	public static final CreateAdvancement PRESS = create("mechanical_press");
	public static final CreateAdvancement ENCASED_FAN = create("encased_fan");
	public static final CreateAdvancement FAN_PROCESSING = create("fan_processing");
	public static final CreateAdvancement SAW_PROCESSING = create("saw_processing");
	public static final CreateAdvancement COMPACTING = create("compacting");
	public static final CreateAdvancement BELT = create("belt");
	public static final CreateAdvancement FUNNEL = create("funnel");
	public static final CreateAdvancement CHUTE = create("chute");
	public static final CreateAdvancement MIXER = create("mechanical_mixer");
	public static final CreateAdvancement BLAZE_BURNER = external("burner");
	public static final CreateAdvancement WATER_WHEEL = create("water_wheel");
	public static final CreateAdvancement WINDMILL = create("windmill");
	public static final CreateAdvancement COGS = create("shifting_gears");
	public static final CreateAdvancement MILLSTONE = create("millstone");
	public static final CreateAdvancement SUPER_GLUE = create("super_glue");
	public static final CreateAdvancement CONTRAPTION_ACTORS = create("contraption_actors");
	public static final CreateAdvancement PSI = create("portable_storage_interface");
	public static final CreateAdvancement WRENCH_GOGGLES = external("wrench_goggles");
	public static final CreateAdvancement STRESSOMETER = create("stressometer");
	public static final CreateAdvancement CUCKOO_CLOCK = create("cuckoo_clock");
	public static final CreateAdvancement WINDMILL_MAXED = create("windmill_maxed");
	public static final CreateAdvancement EJECTOR_MAXED = create("ejector_maxed");
	public static final CreateAdvancement PULLEY_MAXED = create("pulley_maxed");
	public static final CreateAdvancement CART_PICKUP = create("cart_pickup");
	public static final CreateAdvancement ANVIL_PLOUGH = create("anvil_plough");
	public static final CreateAdvancement LAVA_WHEEL = create("lava_wheel_00000");
	public static final CreateAdvancement HAND_CRANK = create("hand_crank_000");
	public static final CreateAdvancement FUNNEL_KISS = create("belt_funnel_kiss");
	public static final CreateAdvancement STRESSOMETER_MAXED = create("stressometer_maxed");
	public static final CreateAdvancement CARDBOARD = external("cardboard");
	public static final CreateAdvancement CARDBOARD_ARMOR = create("cardboard_armor");
	public static final CreateAdvancement PACKAGE_CHUTE_THROW = create("package_chute_throw");
	public static final CreateAdvancement CARDBOARD_ARMOR_TRIM = create("cardboard_armor_trim");
	public static final CreateAdvancement PACKAGER = create("packager");
	public static final CreateAdvancement COPPER = external("copper");
	public static final CreateAdvancement COPPER_CASING = create("copper_casing");
	public static final CreateAdvancement SPOUT = create("spout");
	public static final CreateAdvancement DRAIN = create("drain");
	public static final CreateAdvancement STEAM_ENGINE = create("steam_engine");
	public static final CreateAdvancement STEAM_WHISTLE = create("steam_whistle");
	public static final CreateAdvancement BACKTANK = create("backtank");
	public static final CreateAdvancement DIVING_SUIT = create("diving_suit");
	public static final CreateAdvancement PUMP = create("mechanical_pump_0");
	public static final CreateAdvancement GLASS_PIPE = create("glass_pipe");
	public static final CreateAdvancement WATER_SUPPLY = create("water_supply");
	public static final CreateAdvancement HOSE_PULLEY = create("hose_pulley");
	public static final CreateAdvancement CHOCOLATE_BUCKET = external("chocolate_bucket");
	public static final CreateAdvancement HONEY_DRAIN = create("honey_drain");
	public static final CreateAdvancement HOSE_PULLEY_LAVA = create("hose_pulley_lava");
	public static final CreateAdvancement STEAM_ENGINE_MAXED = create("steam_engine_maxed");
	public static final CreateAdvancement FOODS = create("foods");
	public static final CreateAdvancement DIVING_SUIT_LAVA = create("diving_suit_lava");
	public static final CreateAdvancement CHAINED_DRAIN = create("chained_drain");
	public static final CreateAdvancement CROSS_STREAMS = create("cross_streams");
	public static final CreateAdvancement PIPE_ORGAN = create("pipe_organ");
	public static final CreateAdvancement BRASS = external("brass");
	public static final CreateAdvancement BRASS_CASING = create("brass_casing");
	public static final CreateAdvancement ROSE_QUARTZ = external("rose_quartz");
	public static final CreateAdvancement DEPLOYER = create("deployer");
	public static final CreateAdvancement MECHANISM = external("precision_mechanism");
	public static final CreateAdvancement SPEED_CONTROLLER = create("speed_controller");
	public static final CreateAdvancement MECHANICAL_ARM = create("mechanical_arm");
	public static final CreateAdvancement CRAFTER = create("mechanical_crafter");
	public static final CreateAdvancement CRUSHING_WHEEL = create("crushing_wheel");
	public static final CreateAdvancement HAUNTED_BELL = create("haunted_bell");
	public static final CreateAdvancement CLOCKWORK_BEARING = create("clockwork_bearing");
	public static final CreateAdvancement FACTORY_GAUGE = create("factory_gauge");
	public static final CreateAdvancement DISPLAY_LINK = create("display_link");
	public static final CreateAdvancement POTATO_CANNON = create("potato_cannon");
	public static final CreateAdvancement EXTENDO_GRIP = create("extendo_grip");
	public static final CreateAdvancement LINKED_CONTROLLER = create("linked_controller");
	public static final CreateAdvancement ARM_BLAZE_BURNER = create("arm_blaze_burner");
	public static final CreateAdvancement CRUSHER_MAXED = create("crusher_maxed_0000");
	public static final CreateAdvancement ARM_MANY_TARGETS = create("arm_many_targets");
	public static final CreateAdvancement POTATO_CANNON_COLLIDE = create("potato_cannon_collide");
	public static final CreateAdvancement FIST_BUMP = create("fist_bump");
	public static final CreateAdvancement CRAFTER_LAZY = create("crafter_lazy_000");
	public static final CreateAdvancement EXTENDO_GRIP_DUAL = create("extendo_grip_dual");
	public static final CreateAdvancement MUSICAL_ARM = create("musical_arm");
	public static final CreateAdvancement STOCK_TICKER = create("stock_ticker");
	public static final CreateAdvancement FROGPORT = create("frogport");
	public static final CreateAdvancement STURDY_SHEET = external("sturdy_sheet");
	public static final CreateAdvancement TRAIN_CASING = create("train_casing_00");
	public static final CreateAdvancement TRAIN = create("train");
	public static final CreateAdvancement CONDUCTOR = create("conductor");
	public static final CreateAdvancement LONG_TRAIN = create("long_train");
	public static final CreateAdvancement DISPLAY_BOARD = create("display_board_0");

	public static final CreateAdvancement TABLE_CLOTH_SHOP = create("table_cloth_shop");
	public static final CreateAdvancement TRAIN_WHISTLE = create("train_whistle");
	public static final CreateAdvancement TRAIN_TRACK = external("track_0");
	public static final CreateAdvancement TRACK_CRAFTING = create("track_crafting_factory");
	public static final CreateAdvancement SIGNAL = create("track_signal");
	public static final CreateAdvancement TRAIN_PORTAL = create("train_portal");
	public static final CreateAdvancement LONG_TRAVEL = create("long_travel");
	public static final CreateAdvancement TRAIN_ROADKILL = create("train_roadkill");
	public static final CreateAdvancement RED_SIGNAL = create("red_signal");
	public static final CreateAdvancement TRAIN_CRASH = create("train_crash");
	public static final CreateAdvancement TRAIN_CRASH_BACKWARDS = create("train_crash_backwards");
	public static final CreateAdvancement SELF_DEPLOYING = create("self_deploying");
	private static CreateAdvancement create(String id) {
		return new CreateAdvancement(id, TRIGGERS.register(id + "_builtin", PlayerTrigger::new));
	}

	private static CreateAdvancement external(String id) {
		return new CreateAdvancement(id, null);
	}

	public static void register(IEventBus modEventBus) {
		TRIGGERS.register(modEventBus);
	}

}
