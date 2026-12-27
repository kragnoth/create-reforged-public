package com.simibubi.create;

import net.minecraft.world.item.DyeColor;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.api.model.Model;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.mojang.math.Quadrant;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public class AllPartialModels {

	private static final List<Partial> ALL = new ArrayList<>();
	private static final List<DirectionalPartial> ALL_DIRECTIONAL = new ArrayList<>();

	public static final Partial SHAFT = block("shaft"), SHAFT_HALF = block("shaft_half"),
		POWERED_SHAFT = block("powered_shaft"), COGWHEEL = block("cogwheel");

	public static final Partial BELT_PULLEY = block("belt_pulley"), BELT_START = block("belt/start"),
		ROPE_COIL = block("rope_pulley/rope_coil"), ROPE_HALF = block("rope_pulley/rope_half"),
		ROPE_HALF_MAGNET = block("rope_pulley/rope_half_magnet"),
		HOSE_COIL = block("hose_pulley/hose_coil"), HOSE = block("hose_pulley/rope"),
		HOSE_MAGNET = block("hose_pulley/pulley_magnet"), HOSE_HALF = block("hose_pulley/rope_half"),
		HOSE_HALF_MAGNET = block("hose_pulley/rope_half_magnet"),
		BELT_MIDDLE = block("belt/middle"), BELT_END = block("belt/end"), BELT_START_BOTTOM = block("belt/start_bottom"),
		BELT_MIDDLE_BOTTOM = block("belt/middle_bottom"), BELT_END_BOTTOM = block("belt/end_bottom"),
		BELT_DIAGONAL_START = block("belt/diagonal_start"), BELT_DIAGONAL_MIDDLE = block("belt/diagonal_middle"),
		BELT_DIAGONAL_END = block("belt/diagonal_end"),
		ANDESITE_BELT_COVER_X = block("belt_cover/andesite_belt_cover_x"),
		ANDESITE_BELT_COVER_Z = block("belt_cover/andesite_belt_cover_z");
	public static final Partial GAUGE_DIAL = block("gauge/dial");
	public static final Partial TRACK_SEGMENT_LEFT = block("track/segment_left"),
		TRACK_SEGMENT_RIGHT = block("track/segment_right"), TRACK_TIE = block("track/tie"),
		GIRDER_SEGMENT_TOP = block("metal_girder/segment_top"),
		GIRDER_SEGMENT_MIDDLE = block("metal_girder/segment_middle"),
		GIRDER_SEGMENT_BOTTOM = block("metal_girder/segment_bottom"),
		TRACK_STATION_OVERLAY = block("track_overlay/station"), TRACK_SIGNAL_OVERLAY = block("track_overlay/signal"),
		TRACK_ASSEMBLING_OVERLAY = block("track_overlay/assembling"),
		TRACK_SIGNAL_DUAL_OVERLAY = block("track_overlay/signal_dual"),
		TRACK_OBSERVER_OVERLAY = block("track_overlay/observer");
	public static final Partial MILLSTONE_COG = block("millstone/inner");
	public static final Partial ENCASED_FAN_INNER = block("encased_fan/propeller");
	public static final Partial GAUGE_HEAD_SPEED = block("gauge/speedometer/head");
	public static final Partial GAUGE_HEAD_STRESS = block("gauge/stressometer/head");

	public static final DirectionalPartial
		SHAFTLESS_LARGE_COGWHEEL = directionalBlock("large_cogwheel_shaftless"),
		SHAFTLESS_COGWHEEL = directionalBlock("cogwheel_shaftless"),
		COGWHEEL_SHAFT = directionalBlock("cogwheel_shaft"),
		WATER_WHEEL = directionalBlock("water_wheel/wheel");

	public static final DirectionalPartial MECHANICAL_PRESS_HEAD = horizontalBlock("mechanical_press/head");
	public static final Partial MECHANICAL_MIXER_POLE = block("mechanical_mixer/pole"),
		MECHANICAL_MIXER_HEAD = block("mechanical_mixer/head");

	public static final Partial DRILL_HEAD = block("mechanical_drill/head");

	public static final Partial MECHANICAL_PUMP_COG = block("mechanical_pump/cog"),
		FLUID_PIPE_CASING = block("fluid_pipe/casing");
	public static final Partial FROGPORT_BODY = block("package_frogport/body"),
		FROGPORT_HEAD = block("package_frogport/head"), FROGPORT_HEAD_GOGGLES = block("package_frogport/head_goggles"),
		FROGPORT_TONGUE = block("package_frogport/tongue"), POSTBOX_FLAG = block("package_postbox/flag");
	public static final Partial CHAIN_CONVEYOR_SHAFT = block("chain_conveyor/shaft"),
		CHAIN_CONVEYOR_WHEEL = block("chain_conveyor/wheel"), CHAIN_CONVEYOR_GUARD = block("chain_conveyor/guard");
	public static final Partial FLUID_VALVE_POINTER = block("fluid_valve/pointer");
	public static final Partial STATION_ON = block("track_station/flag_on"),
		STATION_OFF = block("track_station/flag_off"), STATION_ASSEMBLE = block("track_station/flag_assemble");

	public static final Partial FUNNEL_FLAP = block("funnel/flap"), BELT_FUNNEL_FLAP = block("belt_funnel/flap"),
		BELT_TUNNEL_FLAP = block("belt_tunnel/flap");
	public static final Partial DEPLOYER_POLE = block("deployer/pole"),
		DEPLOYER_HAND_POINTING = block("deployer/hand_pointing"),
		DEPLOYER_HAND_PUNCHING = block("deployer/hand_punching"),
		DEPLOYER_HAND_HOLDING = block("deployer/hand_holding");

	public static final Partial SAW_BLADE_HORIZONTAL_ACTIVE = block("mechanical_saw/blade_horizontal_active"),
		SAW_BLADE_HORIZONTAL_INACTIVE = block("mechanical_saw/blade_horizontal_inactive"),
		SAW_BLADE_HORIZONTAL_REVERSED = block("mechanical_saw/blade_horizontal_reversed"),
		SAW_BLADE_VERTICAL_ACTIVE = block("mechanical_saw/blade_vertical_active"),
		SAW_BLADE_VERTICAL_INACTIVE = block("mechanical_saw/blade_vertical_inactive"),
		SAW_BLADE_VERTICAL_REVERSED = block("mechanical_saw/blade_vertical_reversed");

	public static final Map<FluidTransportBehaviour.AttachmentTypes.ComponentPartials, Map<Direction, Partial>> PIPE_ATTACHMENTS =
		new EnumMap<>(FluidTransportBehaviour.AttachmentTypes.ComponentPartials.class);

	public static final Partial WORLDSHAPER_CORE = Partial.of(Create.asResource("item/handheld_worldshaper/core"));
	public static final Partial WORLDSHAPER_CORE_GLOW = Partial.of(Create.asResource("item/handheld_worldshaper/core_glow"));
	public static final Partial WORLDSHAPER_ACCELERATOR = Partial.of(Create.asResource("item/handheld_worldshaper/accelerator"));

	public static final Partial CRAFTING_BLUEPRINT_1x1 = Partial.of(Create.asResource("entity/crafting_blueprint_small"));
	public static final Partial CRAFTING_BLUEPRINT_2x2 = Partial.of(Create.asResource("entity/crafting_blueprint_medium"));
	public static final Partial CRAFTING_BLUEPRINT_3x3 = Partial.of(Create.asResource("entity/crafting_blueprint_large"));
	public static final Partial TRAIN_HAT = Partial.of(Create.asResource("entity/train_hat"));
	public static final Partial LOGISTICS_HAT = Partial.of(Create.asResource("entity/logistics_hat"));

	public static final Partial TOOLBOX_DRAWER = block("toolbox/drawer");
	public static final Map<DyeColor, Partial> TOOLBOX_LIDS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			TOOLBOX_LIDS.put(colour, block("toolbox/lid/" + colour.getSerializedName()));
	}

	public static final Partial PACKAGER_TRAY_REGULAR = block("packager/tray"), PACKAGER_TRAY_DEFRAG = block("repackager/tray"),
		PACKAGER_HATCH_OPEN = block("packager/hatch_open"), PACKAGER_HATCH_CLOSED = block("packager/hatch_closed");
	public static final Map<Identifier, Partial> PACKAGES = new java.util.HashMap<>();
	public static final List<Partial> PACKAGES_TO_HIDE_AS = new ArrayList<>();
	public static final Map<Identifier, Partial> PACKAGE_RIGGING = new java.util.HashMap<>();

	static {
		for (com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle style : com.simibubi.create.content.logistics.box.PackageStyles.STYLES) {
			Identifier key = style.getItemId();
			Partial model = Partial.of(Create.asResource("item/" + key.getPath()));
			PACKAGES.put(key, model);
			if (!style.rare())
				PACKAGES_TO_HIDE_AS.add(model);
			PACKAGE_RIGGING.put(key, Partial.of(style.getRiggingModel()));
		}
	}
	public static final Map<Direction, Partial> FACTORY_PANEL_ARROWS = new EnumMap<>(Direction.class);
	public static final Map<Direction, Partial> FACTORY_PANEL_LINES = new EnumMap<>(Direction.class);
	public static final Map<Direction, Partial> FACTORY_PANEL_DOTTED = new EnumMap<>(Direction.class);

	static {
		for (Direction d : Iterate.horizontalDirections) {
			FACTORY_PANEL_ARROWS.put(d, block("factory_gauge/connections/arrow_" + d.getSerializedName()));
			FACTORY_PANEL_LINES.put(d, block("factory_gauge/connections/line_" + d.getSerializedName()));
			FACTORY_PANEL_DOTTED.put(d, block("factory_gauge/connections/dotted_" + d.getSerializedName()));
		}
	}
	public static final Map<Direction, Partial> METAL_GIRDER_BRACKETS = new EnumMap<>(Direction.class);

	static {
		for (Direction d : Iterate.horizontalDirections)
			METAL_GIRDER_BRACKETS.put(d, block("metal_girder/bracket_" + d.getSerializedName()));
		for (FluidTransportBehaviour.AttachmentTypes.ComponentPartials type : FluidTransportBehaviour.AttachmentTypes.ComponentPartials
			.values()) {
			Map<Direction, Partial> map = new EnumMap<>(Direction.class);
			for (Direction d : Direction.values())
				map.put(d, block("fluid_pipe/" + type.name()
					.toLowerCase(Locale.ROOT) + "/" + d.getSerializedName()));
			PIPE_ATTACHMENTS.put(type, map);
		}
	}

	public static final Partial SPOUT_TOP = block("spout/top"), SPOUT_MIDDLE = block("spout/middle"),
		SPOUT_BOTTOM = block("spout/bottom");

	public static final Partial BLAZE_INERT = block("blaze_burner/blaze/inert"),
		BLAZE_SUPER_ACTIVE = block("blaze_burner/blaze/super_active"),
		BLAZE_GOGGLES = block("blaze_burner/goggles"), BLAZE_GOGGLES_SMALL = block("blaze_burner/goggles_small"),
		BLAZE_IDLE = block("blaze_burner/blaze/idle"), BLAZE_ACTIVE = block("blaze_burner/blaze/active"),
		BLAZE_SUPER = block("blaze_burner/blaze/super"), BLAZE_BURNER_FLAME = block("blaze_burner/flame"),
		BLAZE_BURNER_RODS = block("blaze_burner/rods_small"), BLAZE_BURNER_RODS_2 = block("blaze_burner/rods_large"),
		BLAZE_BURNER_SUPER_RODS = block("blaze_burner/superheated_rods_small"),
		BLAZE_BURNER_SUPER_RODS_2 = block("blaze_burner/superheated_rods_large");

	public static final Partial ARM_COG = block("mechanical_arm/cog"), ARM_BASE = block("mechanical_arm/base"),
		ARM_LOWER_BODY = block("mechanical_arm/lower_body"), ARM_UPPER_BODY = block("mechanical_arm/upper_body"),
		ARM_CLAW_BASE = block("mechanical_arm/claw_base"),
		ARM_CLAW_BASE_GOGGLES = block("mechanical_arm/claw_base_goggles"),
		ARM_CLAW_GRIP_UPPER = block("mechanical_arm/upper_claw_grip"),
		ARM_CLAW_GRIP_LOWER = block("mechanical_arm/lower_claw_grip");

	public static final Partial ENGINE_PISTON = block("steam_engine/piston"), ENGINE_LINKAGE = block("steam_engine/linkage"),
		ENGINE_CONNECTOR = block("steam_engine/shaft_connector"), BOILER_GAUGE = block("steam_engine/gauge"),
		BOILER_GAUGE_DIAL = block("steam_engine/gauge_dial");

	public static final Partial HAND_CRANK_HANDLE = block("hand_crank/handle"),
		SPEED_CONTROLLER_BRACKET = block("rotation_speed_controller/bracket");

	public static final Partial ANALOG_LEVER_HANDLE = block("analog_lever/handle"),
		ANALOG_LEVER_INDICATOR = block("analog_lever/indicator"), FLEXPEATER_INDICATOR = block("diodes/indicator");
	public static final Partial EJECTOR_TOP = block("weighted_ejector/top");

	public static final Partial BEARING_TOP = block("bearing/top"),
		COPPER_BACKTANK_SHAFT = block("copper_backtank/block_shaft_input"),
		COPPER_BACKTANK_COGS = block("copper_backtank/block_cogs"),
		NETHERITE_BACKTANK_SHAFT = block("netherite_backtank/block_shaft_input"),
		NETHERITE_BACKTANK_COGS = block("netherite_backtank/block_cogs"),
		COPPER_BACKTANK_BODY = block("copper_backtank/block"),
		NETHERITE_BACKTANK_BODY = block("netherite_backtank/block"),
		BEARING_TOP_WOODEN = block("bearing/top_wooden");

	public static final Partial COUPLING_ATTACHMENT = Partial.of(Create.asResource("entity/minecart_coupling/attachment")),
		COUPLING_RING = Partial.of(Create.asResource("entity/minecart_coupling/ring")),
		COUPLING_CONNECTOR = Partial.of(Create.asResource("entity/minecart_coupling/connector"));
	public static final Partial HARVESTER_BLADE = block("mechanical_harvester/blade");
	public static final Partial STICKER_HEAD = block("sticker/head");
	public static final Partial CONTRAPTION_CONTROLS_BUTTON = block("contraption_controls/button");
	public static final Partial TRAIN_CONTROLS_COVER = block("controls/train/cover"), TRAIN_CONTROLS_LEVER = block("controls/train/lever");
	public static final Partial ELEVATOR_COIL = block("elevator_pulley/rope_coil"),
		ELEVATOR_MAGNET = block("elevator_pulley/pulley_magnet"), ELEVATOR_BELT = block("elevator_pulley/rope"),
		ELEVATOR_BELT_HALF = block("elevator_pulley/rope_half");
	public static final Partial GANTRY_COGS = block("gantry_carriage/wheels");
	public static final Partial ROLLER_WHEEL = block("mechanical_roller/wheel"),
		ROLLER_FRAME = block("mechanical_roller/frame");
	public static final Partial PORTABLE_STORAGE_INTERFACE_MIDDLE = block("portable_storage_interface/block_middle"),
		PORTABLE_STORAGE_INTERFACE_MIDDLE_POWERED = block("portable_storage_interface/block_middle_powered"),
		PORTABLE_STORAGE_INTERFACE_TOP = block("portable_storage_interface/block_top"),
		PORTABLE_FLUID_INTERFACE_MIDDLE = block("portable_fluid_interface/block_middle"),
		PORTABLE_FLUID_INTERFACE_MIDDLE_POWERED = block("portable_fluid_interface/block_middle_powered"),
		PORTABLE_FLUID_INTERFACE_TOP = block("portable_fluid_interface/block_top");

	public static final Partial SCHEMATICANNON_CONNECTOR = block("schematicannon/connector"),
		SCHEMATICANNON_PIPE = block("schematicannon/pipe");
	public static final Partial MECHANICAL_CRAFTER_ARROW = block("mechanical_crafter/arrow"),
		MECHANICAL_CRAFTER_BELT = block("mechanical_crafter/belt_animated"),
		MECHANICAL_CRAFTER_BELT_FRAME = block("mechanical_crafter/belt"),
		MECHANICAL_CRAFTER_LID = block("mechanical_crafter/lid");

	public static final Partial CUCKOO_CREEPER = block("cuckoo_clock/creeper"),
		CUCKOO_HOUR_HAND = block("cuckoo_clock/hour_hand"),
		CUCKOO_LEFT_DOOR = block("cuckoo_clock/left_door"),
		CUCKOO_MINUTE_HAND = block("cuckoo_clock/minute_hand"),
		CUCKOO_PIG = block("cuckoo_clock/pig"),
		CUCKOO_RIGHT_DOOR = block("cuckoo_clock/right_door"),
		WHISTLE_MOUTH_LARGE = block("steam_whistle/large_mouth"),
		WHISTLE_MOUTH_MEDIUM = block("steam_whistle/medium_mouth"),
		WHISTLE_MOUTH_SMALL = block("steam_whistle/small_mouth");
	public static final Partial FACTORY_PANEL = block("factory_gauge/panel"),
		FACTORY_PANEL_WITH_BULB = block("factory_gauge/panel_with_bulb"),
		FACTORY_PANEL_RESTOCKER = block("factory_gauge/panel_restocker"),
		FACTORY_PANEL_RESTOCKER_WITH_BULB = block("factory_gauge/panel_restocker_with_bulb"),
		FACTORY_PANEL_LIGHT = block("factory_gauge/bulb_light"),
		FACTORY_PANEL_RED_LIGHT = block("factory_gauge/bulb_red");
	public static final Partial DISPLAY_LINK_GLOW = block("display_link/glow"),
		DISPLAY_LINK_TUBE = block("display_link/tube");
	public static final java.util.List<Partial> CONTRAPTION_CONTROLS_INDICATOR = java.util.stream.IntStream.range(0, 8)
		.mapToObj(i -> block("contraption_controls/indicator_" + i)).toList();
	public static final Partial EXTENDO_COG = Partial.of(Create.asResource("item/extendo_grip/cog")),
		EXTENDO_THIN_SHORT = Partial.of(Create.asResource("item/extendo_grip/thin_short")),
		EXTENDO_WIDE_SHORT = Partial.of(Create.asResource("item/extendo_grip/wide_short")),
		EXTENDO_THIN_LONG = Partial.of(Create.asResource("item/extendo_grip/thin_long")),
		EXTENDO_WIDE_LONG = Partial.of(Create.asResource("item/extendo_grip/wide_long"));

	public static final Partial SYMMETRY_CROSSPLANE = block("symmetry_effect/crossplane"),
		SYMMETRY_PLANE = block("symmetry_effect/plane"),
		SYMMETRY_TRIPLEPLANE = block("symmetry_effect/tripleplane"),
		SYMMETRY_WAND_BITS = Partial.of(Create.asResource("item/wand_of_symmetry/bits")),
		SYMMETRY_WAND_CORE = Partial.of(Create.asResource("item/wand_of_symmetry/core")),
		SYMMETRY_WAND_CORE_GLOW = Partial.of(Create.asResource("item/wand_of_symmetry/core_glow"));

	public static final Partial POTATO_CANNON_COG = Partial.of(Create.asResource("item/potato_cannon/cog"));

	public static final Partial DESK_BELL_BELL = block("desk_bell/bell"),
		DESK_BELL_PLUNGER = block("desk_bell/plunger"),
		HAUNTED_BELL = block("haunted_bell"),
		PECULIAR_BELL = block("peculiar_bell");

	public static final Partial TABLE_CLOTH_PRICE_SIDE = block("table_cloth/price_tag_side"),
		TABLE_CLOTH_PRICE_TOP = block("table_cloth/price_tag_top"), TABLE_CLOTH_NW = block("table_cloth/north_west"),
		TABLE_CLOTH_NE = block("table_cloth/north_east"), TABLE_CLOTH_SW = block("table_cloth/south_west"),
		TABLE_CLOTH_SE = block("table_cloth/south_east");
	public static final Partial BOGEY_FRAME = block("track/bogey/bogey_frame"),
		SMALL_BOGEY_WHEELS = block("track/bogey/bogey_wheel"), BOGEY_PIN = block("track/bogey/bogey_drive_wheel_pin"),
		BOGEY_PISTON = block("track/bogey/bogey_drive_piston"), BOGEY_DRIVE = block("track/bogey/bogey_drive"),
		BOGEY_DRIVE_BELT = block("track/bogey/bogey_drive_belt"), LARGE_BOGEY_WHEELS = block("track/bogey/bogey_drive_wheel"),
		TRAIN_COUPLING_HEAD = block("track/bogey/coupling_head"), TRAIN_COUPLING_CABLE = block("track/bogey/coupling_cable");
	public static final Partial SIGNAL_ON = block("track_signal/indicator_on"),
		SIGNAL_OFF = block("track_signal/indicator_off");
	public static final Partial SIGNAL_PANEL = block("track_signal/panel"),
		SIGNAL_WHITE_CUBE = block("track_signal/white_cube"), SIGNAL_WHITE_GLOW = block("track_signal/white_glow"),
		SIGNAL_WHITE = block("track_signal/white_tube"), SIGNAL_RED_GLOW = block("track_signal/red_glow"),
		SIGNAL_RED = block("track_signal/red_tube"), SIGNAL_YELLOW_GLOW = block("track_signal/yellow_glow"),
		SIGNAL_YELLOW = block("track_signal/yellow_tube");
	private static Partial block(String path) {
		Partial partial = new Partial(Create.asResource("block/" + path));
		ALL.add(partial);
		return partial;
	}

	private static DirectionalPartial directionalBlock(String path) {
		DirectionalPartial partial = new DirectionalPartial(Create.asResource("block/" + path), AllPartialModels::rotationFor);
		ALL_DIRECTIONAL.add(partial);
		return partial;
	}

	private static DirectionalPartial horizontalBlock(String path) {
		DirectionalPartial partial =
			new DirectionalPartial(Create.asResource("block/" + path), AllPartialModels::horizontalRotationFor);
		ALL_DIRECTIONAL.add(partial);
		return partial;
	}

	public static void init() {}

	public static void register(ModelEvent.RegisterStandalone event) {
		for (Partial partial : ALL)
			event.register(partial.key, SimpleUnbakedStandaloneModel.simpleModelWrapper(partial.modelId));
		for (DirectionalPartial partial : ALL_DIRECTIONAL)
			for (Direction facing : Direction.values())
				event.register(partial.keys.get(facing),
					SimpleUnbakedStandaloneModel.simpleModelWrapper(partial.modelId, partial.rotations.apply(facing)));
	}

	private static ModelState rotationFor(Direction facing) {
		return switch (facing) {
			case UP -> BlockModelRotation.IDENTITY;
			case DOWN -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R180, Quadrant.R0));
			case NORTH -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R0));
			case SOUTH -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R180));
			case EAST -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R90));
			case WEST -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R270));
		};
	}

	private static ModelState horizontalRotationFor(Direction facing) {
		return switch (facing) {
			case UP, DOWN, NORTH -> BlockModelRotation.IDENTITY;
			case EAST -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R90));
			case SOUTH -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R180));
			case WEST -> BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R0, Quadrant.R270));
		};
	}

	public static final class Partial {
		public final Identifier modelId;
		private final StandaloneModelKey<BlockStateModelPart> key;
		private final PartialModel flywheel;

		private Partial(Identifier modelId) {
			this.modelId = modelId;
			this.key = new StandaloneModelKey<>(modelId::toString);
			this.flywheel = PartialModel.of(modelId);
		}

		public static Partial of(Identifier modelId) {
			Partial partial = new Partial(modelId);
			ALL.add(partial);
			return partial;
		}

		public PartialModel flywheel() {
			return flywheel;
		}

		public @Nullable BlockStateModelPart get() {
			return Minecraft.getInstance()
				.getModelManager()
				.getStandaloneModel(key);
		}
	}

	public static final class DirectionalPartial {
		public final Identifier modelId;
		private final Function<Direction, ModelState> rotations;
		private final PartialModel flywheel;
		private final Map<Direction, StandaloneModelKey<BlockStateModelPart>> keys = new EnumMap<>(Direction.class);

		private DirectionalPartial(Identifier modelId, Function<Direction, ModelState> rotations) {
			this.modelId = modelId;
			this.rotations = rotations;
			this.flywheel = PartialModel.of(modelId);
			for (Direction facing : Direction.values())
				keys.put(facing, new StandaloneModelKey<>(() -> modelId + "#facing=" + facing.getSerializedName()));
		}

		public PartialModel flywheel() {
			return flywheel;
		}

		public Model flywheel(Direction facing) {
			return Models.partial(flywheel, facing, (to, ms) -> {
				ms.translate(.5f, .5f, .5f);
				ms.mulPose(rotations.apply(to)
					.transformation()
					.getMatrix());
				ms.translate(-.5f, -.5f, -.5f);
			});
		}

		public @Nullable BlockStateModelPart get(Direction facing) {
			return Minecraft.getInstance()
				.getModelManager()
				.getStandaloneModel(keys.get(facing));
		}

		public static DirectionalPartial of(Identifier modelId) {
			DirectionalPartial partial = new DirectionalPartial(modelId, AllPartialModels::rotationFor);
			ALL_DIRECTIONAL.add(partial);
			return partial;
		}

		public static DirectionalPartial horizontal(Identifier modelId) {
			DirectionalPartial partial = new DirectionalPartial(modelId, AllPartialModels::horizontalRotationFor);
			ALL_DIRECTIONAL.add(partial);
			return partial;
		}

		public @Nullable BlockStateModelPart get(Axis axis) {
			return get(Direction.get(Direction.AxisDirection.POSITIVE, axis));
		}
	}

}
