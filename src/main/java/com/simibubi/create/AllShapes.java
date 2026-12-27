package com.simibubi.create;

import java.util.EnumMap;
import java.util.Map;

import net.createmod.catnip.api.math.VoxelShaper;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AllShapes {

	public static final VoxelShape TABLE_CLOTH = net.minecraft.world.level.block.Block.box(-1, -9, -1, 17, 1, 17);
	public static final VoxelShape TABLE_CLOTH_OCCLUSION = net.minecraft.world.level.block.Block.box(0, 0, 0, 16, 1, 16);
	public static final VoxelShape MECHANICAL_ARM =
		Shapes.or(Block.box(2, 0, 2, 14, 10, 14), Block.box(3, 0, 3, 13, 14, 13));

	public static final VoxelShape MECHANICAL_ARM_CEILING =
		Shapes.or(Block.box(2, 6, 2, 14, 16, 14), Block.box(3, 2, 3, 13, 16, 13));

	public static final VoxelShape PACKAGE_PORT = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(2, 2, 2, 14, 14, 14));
	public static final VoxelShaper POSTBOX = VoxelShaper.forHorizontal(Block.box(2, 0, 0, 14, 14, 16), Direction.SOUTH);
	public static final VoxelShape SCHEMATICANNON_SHAPE =
		Shapes.or(Block.box(1, 0, 1, 15, 8, 15), Block.box(0.5, 8, 0.5, 15.5, 11, 15.5));
	public static final VoxelShape TABLE_POLE_SHAPE =
		Shapes.or(Block.box(4, 0, 4, 12, 2, 12), Block.box(5, 2, 5, 11, 14, 11));
	public static final VoxelShaper SCHEMATICS_TABLE = VoxelShaper
		.forDirectional(Shapes.or(Block.box(4, 0, 4, 12, 12, 12), Block.box(0, 11, 2, 16, 14, 14)), Direction.SOUTH);
	public static final VoxelShaper TRACK_ORTHO = VoxelShaper.forHorizontal(com.simibubi.create.content.trains.track.TrackVoxelShapes.orthogonal(), Direction.NORTH),
		TRACK_ASC = VoxelShaper.forHorizontal(com.simibubi.create.content.trains.track.TrackVoxelShapes.ascending(), Direction.SOUTH),
		TRACK_DIAG = VoxelShaper.forHorizontal(com.simibubi.create.content.trains.track.TrackVoxelShapes.diagonal(), Direction.SOUTH),
		TRACK_ORTHO_LONG = VoxelShaper.forHorizontal(com.simibubi.create.content.trains.track.TrackVoxelShapes.longOrthogonalZOffset(), Direction.SOUTH),
		TRACK_CROSS_ORTHO_DIAG = VoxelShaper.forHorizontal(Shapes.or(TRACK_DIAG.get(Direction.SOUTH),
			TRACK_ORTHO.get(Direction.EAST)), Direction.SOUTH),
		TRACK_CROSS_DIAG_ORTHO = VoxelShaper.forHorizontal(Shapes.or(TRACK_DIAG.get(Direction.SOUTH),
			TRACK_ORTHO.get(Direction.SOUTH)), Direction.SOUTH);
	public static final VoxelShape TRACK_CROSS = Shapes.or(TRACK_ORTHO.get(Direction.SOUTH), TRACK_ORTHO.get(Direction.EAST)),
		TRACK_CROSS_DIAG = Shapes.or(TRACK_DIAG.get(Direction.SOUTH), TRACK_DIAG.get(Direction.EAST)),
		TRACK_COLLISION = Block.box(0, 0, 0, 16, 2, 16), TRACK_FALLBACK = Block.box(0, 0, 0, 16, 4, 16);
	public static final VoxelShaper CASING_3PX = VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 3, 16), Direction.UP),
		STEP_BOTTOM = VoxelShaper.forHorizontal(Block.box(0, 0, 8, 16, 8, 16), Direction.SOUTH),
		STEP_TOP = VoxelShaper.forHorizontal(Block.box(0, 8, 8, 16, 16, 16), Direction.SOUTH);
	public static final VoxelShaper STOCK_LINK = VoxelShaper.forDirectional(Block.box(1, 0, 1, 15, 5, 15), Direction.UP);
	public static final VoxelShape STOCK_TICKER = Shapes.or(Block.box(1, 0, 1, 15, 4, 15), Block.box(2, 0, 2, 14, 16, 14));
	private static final VoxelShape BELL = Block.box(3, 1, 3, 13, 13, 13);
	public static final VoxelShaper
		BELL_FLOOR = VoxelShaper.forHorizontal(Shapes.or(Block.box(0, 0, 5, 16, 11, 11), BELL), Direction.SOUTH),
		BELL_WALL = VoxelShaper.forHorizontal(Shapes.or(Block.box(5, 5, 8, 11, 11, 16), BELL), Direction.SOUTH),
		BELL_DOUBLE_WALL = VoxelShaper.forHorizontal(Shapes.or(Block.box(5, 5, 0, 11, 11, 16), BELL), Direction.SOUTH),
		BELL_CEILING = VoxelShaper.forHorizontal(Shapes.or(Block.box(0, 5, 5, 16, 16, 11), BELL), Direction.SOUTH),
		DESK_BELL = VoxelShaper.forDirectional(Shapes.or(Block.box(3, 0, 3, 13, 3, 13), Block.box(4, 0, 4, 12, 9, 12)),
			Direction.UP);
	public static final VoxelShaper PLACARD = VoxelShaper.forDirectional(Block.box(2, 0, 2, 14, 3, 14), Direction.UP);

	public static final VoxelShape HEATER_BLOCK_SHAPE = Block.box(1, 0, 1, 15, 14, 15);

	public static final VoxelShape HEATER_BLOCK_SPECIAL_COLLISION_SHAPE = Block.box(0, 0, 0, 16, 4, 16);

	public static final VoxelShape STATION =
		Shapes.or(Block.box(0, 0, 0, 16, 2, 16), Block.box(1, 0, 1, 15, 13, 15));
	public static final VoxelShape SPOUT = Shapes.or(Block.box(1, 2, 1, 15, 14, 15), Block.box(2, 0, 2, 14, 16, 14));

	public static final VoxelShape CASING_13PX_UP = Block.box(0, 0, 0, 16, 13, 16);

	public static final VoxelShape BASIN_BLOCK_SHAPE = Shapes.or(
		Shapes.join(Block.box(0, 2, 0, 16, 16, 16), Block.box(2, 2, 2, 14, 16, 14), BooleanOp.ONLY_FIRST),
		Block.box(2, 0, 2, 14, 2, 14));

	public static final VoxelShape BASIN_RAYTRACE_SHAPE =
		Shapes.or(Block.box(0, 2, 0, 16, 16, 16), Block.box(2, 0, 2, 14, 2, 14));

	public static final VoxelShape BASIN_COLLISION_SHAPE = Shapes.or(
		Shapes.join(Block.box(0, 2, 0, 16, 13, 16), Block.box(2, 5, 2, 14, 16, 14), BooleanOp.ONLY_FIRST),
		Block.box(2, 0, 2, 14, 2, 14));

	public static final VoxelShaper REDSTONE_BRIDGE = VoxelShaper.forDirectional(Block.box(3, 1, -1, 13, 15, 3), Direction.SOUTH)
		.withVerticalShapes(VoxelShaper.forDirectional(Block.box(2, 2, -1, 14, 14, 3), Direction.SOUTH)
			.get(Direction.UP));
	public static final VoxelShaper NOZZLE = VoxelShaper.forDirectional(Shapes.join(
		Shapes.or(Block.box(2, 0, 2, 14, 14, 14), Block.box(1, 13, 1, 15, 15, 15)), Block.box(3, 13, 3, 13, 15, 13),
		BooleanOp.ONLY_FIRST), Direction.UP);
	public static final VoxelShaper CRANK = VoxelShaper.forDirectional(
		Shapes.or(Block.box(5, 0, 5, 11, 6, 11), Block.box(1, 3, 1, 15, 8, 15)), Direction.UP);
	public static final VoxelShaper VALVE_HANDLE = VoxelShaper.forDirectional(
		Shapes.or(Block.box(5, 0, 5, 11, 4, 11), Block.box(1, 3, 1, 15, 8, 15)), Direction.UP);
	public static final VoxelShape SPEED_CONTROLLER = Shapes.or(Block.box(0, 0, 0, 16, 4, 16),
		Block.box(1, 1, 1, 15, 13, 15), Block.box(0, 8, 0, 16, 14, 16));

	public static final VoxelShaper SAIL_FRAME_COLLISION = VoxelShaper.forDirectional(
		Shapes.join(Block.box(0, 5, 0, 16, 9, 16), Block.box(2, 0, 2, 14, 16, 14), BooleanOp.ONLY_FIRST), Direction.UP);
	public static final VoxelShaper SAIL_FRAME = VoxelShaper.forDirectional(Block.box(0, 5, 0, 16, 9, 16), Direction.UP);
	public static final VoxelShaper SAIL = VoxelShaper.forDirectional(Block.box(0, 5, 0, 16, 10, 16), Direction.UP);
	public static final VoxelShape BACKTANK = Shapes.or(Block.box(3, 0, 3, 13, 12, 13), Block.box(5, 0, 5, 11, 16, 11));

	public static final VoxelShaper PUMP = VoxelShaper.forDirectional(Block.box(2, 0, 2, 14, 16, 14), Direction.UP);

	public static final Map<Axis, VoxelShape> EIGHT_VOXEL_POLE = axisMap(
		Block.box(0, 4, 4, 16, 12, 12),
		Block.box(4, 0, 4, 12, 16, 12),
		Block.box(4, 4, 0, 12, 12, 16));

	public static final Map<Axis, VoxelShape> SIX_VOXEL_POLE = axisMap(
		Block.box(0, 5, 5, 16, 11, 11),
		Block.box(5, 0, 5, 11, 16, 11),
		Block.box(5, 5, 0, 11, 11, 16));

	public static final Map<Axis, VoxelShape> GIRDER_BEAM = Map.of(
		Axis.X, Block.box(0, 2, 4, 16, 14, 12),
		Axis.Z, Block.box(4, 2, 0, 12, 14, 16));

	public static final Map<Axis, VoxelShape> GIRDER_BEAM_SHAFT = Map.of(
		Axis.Z, Shapes.or(GIRDER_BEAM.get(Axis.X), SIX_VOXEL_POLE.get(Axis.Z)),
		Axis.X, Shapes.or(GIRDER_BEAM.get(Axis.Z), SIX_VOXEL_POLE.get(Axis.X)));

	public static final VoxelShape GIRDER_CROSS = Shapes.or(Block.box(3, 0, 3, 13, 16, 13), GIRDER_BEAM.get(Axis.X),
		GIRDER_BEAM.get(Axis.Z));

	public static final Map<Axis, VoxelShape> SMALL_GEAR = axisMap(
		Shapes.or(Block.box(6, 2, 2, 10, 14, 14), SIX_VOXEL_POLE.get(Axis.X)),
		Shapes.or(Block.box(2, 6, 2, 14, 10, 14), SIX_VOXEL_POLE.get(Axis.Y)),
		Shapes.or(Block.box(2, 2, 6, 14, 14, 10), SIX_VOXEL_POLE.get(Axis.Z)));

	public static final Map<Axis, VoxelShape> LARGE_GEAR = axisMap(
		Shapes.or(Block.box(6, 0, 0, 10, 16, 16), SIX_VOXEL_POLE.get(Axis.X)),
		Shapes.or(Block.box(0, 6, 0, 16, 10, 16), SIX_VOXEL_POLE.get(Axis.Y)),
		Shapes.or(Block.box(0, 0, 6, 16, 16, 10), SIX_VOXEL_POLE.get(Axis.Z)));

	public static final Map<Direction, VoxelShape> MOTOR_BLOCK = directionMap(
		Block.box(3, 2, 3, 13, 16, 13),
		Block.box(3, 0, 3, 13, 14, 13),
		Block.box(3, 3, 2, 13, 13, 16),
		Block.box(3, 3, 0, 13, 13, 14),
		Block.box(2, 3, 3, 16, 13, 13),
		Block.box(0, 3, 3, 14, 13, 13));

	public static final VoxelShape CRUSHING_WHEEL_COLLISION_SHAPE = Block.box(0, 0, 0, 16, 16, 16);

	public static final Map<Direction, VoxelShape> CRUSHING_WHEEL_CONTROLLER_COLLISION = directionMap(
		Block.box(0, 0, 0, 16, 13, 16),
		Block.box(0, 3, 0, 16, 16, 16),
		Block.box(0, 0, 0, 16, 16, 13),
		Block.box(0, 0, 3, 16, 16, 16),
		Block.box(0, 0, 0, 13, 16, 16),
		Block.box(3, 0, 0, 16, 16, 16));

	public static final VoxelShape MILLSTONE = Shapes.or(Block.box(0, 0, 0, 16, 6, 16), Block.box(2, 6, 2, 14, 16, 14));

	public static final VoxelShape CASING_14PX_DOWN = Block.box(0, 2, 0, 16, 16, 16);

	public static final VoxelShape MECHANICAL_PROCESSOR_SHAPE =
		Shapes.join(Shapes.block(), Block.box(4, 0, 4, 12, 16, 12), BooleanOp.ONLY_FIRST);

	public static final VoxelShaper CASING_12PX = VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 12, 16), Direction.UP);

	public static final VoxelShaper FLUID_VALVE = VoxelShaper.forAxis(
		Shapes.or(Block.box(3, 0, 3, 13, 16, 13), Block.box(2, 2, 2, 14, 14, 14)), Axis.Y);
	public static final VoxelShaper TOOLBOX = VoxelShaper.forHorizontal(Block.box(1, 0, 4, 15, 9, 12), Direction.NORTH);

	public static final VoxelShaper CLIPBOARD_FLOOR = VoxelShaper.forHorizontal(Block.box(3, 0, 1, 13, 1, 15), Direction.SOUTH);
	public static final VoxelShaper CLIPBOARD_CEILING = VoxelShaper.forHorizontal(Block.box(3, 15, 1, 13, 16, 15), Direction.SOUTH);
	public static final VoxelShaper CLIPBOARD_WALL = VoxelShaper.forHorizontal(Block.box(3, 1, 0, 13, 15, 1), Direction.SOUTH);

	public static final VoxelShaper SMART_FLUID_PIPE_FLOOR = VoxelShaper.forHorizontal(Shapes.or(
		Block.box(4, 4, 0, 12, 12, 16), Block.box(3, 3, 3, 13, 13, 13), Block.box(5, 13, 3, 11, 14, 11),
		Block.box(5, 14, 4, 11, 15, 10), Block.box(5, 15, 5, 11, 16, 9), Block.box(5, 16, 6, 11, 17, 8)), Direction.SOUTH);
	public static final VoxelShaper SMART_FLUID_PIPE_WALL = VoxelShaper.forHorizontal(Shapes.or(
		Block.box(4, 0, 4, 12, 16, 12), Block.box(3, 3, 3, 13, 13, 13), Block.box(5, 5, 13, 11, 13, 14),
		Block.box(5, 6, 14, 11, 12, 15), Block.box(5, 7, 15, 11, 11, 16), Block.box(5, 8, 16, 11, 10, 17)), Direction.SOUTH);
	public static final VoxelShaper SMART_FLUID_PIPE_CEILING = VoxelShaper.forHorizontal(Shapes.or(
		Block.box(4, 4, 0, 12, 12, 16), Block.box(3, 3, 3, 13, 13, 13), Block.box(5, 2, 3, 11, 3, 11),
		Block.box(5, 1, 4, 11, 2, 10), Block.box(5, 0, 5, 11, 1, 9), Block.box(5, -1, 6, 11, 0, 8)), Direction.SOUTH);
	public static final VoxelShape CHAIN_CONVEYOR_INTERACTION = Shapes.or(Block.box(-10, 2, 0, 26, 14, 16),
		Block.box(0, 2, -10, 16, 14, 26), Block.box(-5, 2, -5, 21, 14, 21), Shapes.block());
	public static final Map<Axis, VoxelShape> FOUR_VOXEL_POLE = axisMap(
		Block.box(0, 6, 6, 16, 10, 10),
		Block.box(6, 0, 6, 10, 16, 10),
		Block.box(6, 6, 0, 10, 10, 16));
	public static final VoxelShaper MECHANICAL_PISTON_HEAD = VoxelShaper.forDirectional(
		Shapes.or(Block.box(0, 12, 0, 16, 16, 16), Block.box(6, 0, 6, 10, 12, 10)), Direction.UP);
	public static final VoxelShaper MECHANICAL_PISTON = CASING_12PX;
	public static final VoxelShaper MECHANICAL_PISTON_EXTENDED = VoxelShaper.forDirectional(
		Shapes.or(Block.box(0, 0, 0, 16, 12, 16), Block.box(6, 0, 6, 10, 16, 10)), Direction.UP);
	public static final VoxelShape PULLEY_MAGNET = Shapes.or(Block.box(3, 0, 3, 13, 2, 13), Block.box(6, 0, 6, 10, 16, 10));

	public static final VoxelShaper DEPLOYER_INTERACTION = VoxelShaper.forDirectional(
		Shapes.or(CASING_12PX.get(Direction.UP), SIX_VOXEL_POLE.get(Axis.Y)), Direction.UP);

	public static final VoxelShaper FUNNEL_COLLISION = VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 4, 16),
		Direction.UP);

	public static final VoxelShaper BELT_FUNNEL_RETRACTED = VoxelShaper.forHorizontal(
		or(Block.box(2, -2, 14, 14, 14, 18), Block.box(0, -5, 8, 16, 16, 14)), Direction.NORTH);

	public static final VoxelShaper BELT_FUNNEL_EXTENDED = VoxelShaper.forHorizontal(
		or(Block.box(2, -2, 14, 14, 14, 18), Block.box(3, -4, 10, 13, 13, 14), Block.box(2, -4, 6, 14, 14, 10),
			Block.box(0, -5, 0, 16, 16, 6)),
		Direction.NORTH);

	public static final VoxelShaper BELT_FUNNEL_PERPENDICULAR = VoxelShaper.forHorizontal(
		or(Block.box(2, -2, 14, 14, 14, 18), Block.box(1, 8, 12, 15, 15, 14), Block.box(0.1, 13, 7, 15.9, 15, 11),
			Block.box(0.1, 9, 8, 15.9, 13, 12), Block.box(0.1, 5, 9, 15.9, 9, 13), Block.box(0.1, 1, 10, 15.9, 5, 14),
			Block.box(0.1, -3, 11, 15.9, 1, 15)),
		Direction.NORTH);

	public static final VoxelShaper FUNNEL_WALL = VoxelShaper.forHorizontal(
		or(Block.box(2, 2, 14, 14, 14, 18), Block.box(1, 8, 12, 15, 15, 14), Block.box(0.1, 13, 7, 15.9, 15, 11),
			Block.box(0.1, 9, 8, 15.9, 13, 12), Block.box(0.1, 5, 9, 15.9, 9, 13), Block.box(0.1, 1, 10, 15.9, 5, 14),
			Block.box(0.1, -1, 11, 15.9, 1, 15)),
		Direction.NORTH);

	public static final VoxelShape FUNNEL_FLOOR =
		or(Block.box(2, -2, 2, 14, 8, 14), Block.box(1, 1, 1, 15, 8, 15), Block.box(0, 4, 0, 16, 10, 16));

	public static final VoxelShape FUNNEL_CEILING =
		or(Block.box(2, 8, 2, 14, 18, 14), Block.box(1, 8, 1, 15, 15, 15), Block.box(0, 6, 0, 16, 12, 16));

	public static final VoxelShape CHUTE = or(Block.box(1, 8, 1, 15, 16, 15), Block.box(2, 0, 2, 14, 8, 14));

	public static final VoxelShaper CHUTE_SLOPE =
		VoxelShaper.forHorizontal(com.simibubi.create.content.logistics.chute.ChuteShapes.createSlope(),
			Direction.SOUTH);

	public static final VoxelShaper STEAM_ENGINE = VoxelShaper.forHorizontalAxis(
		or(Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 0, 3, 13, 15, 13), Block.box(1, 5, 4, 15, 13, 12)), Axis.Z);
	public static final VoxelShaper STEAM_ENGINE_CEILING = VoxelShaper.forHorizontalAxis(
		or(Block.box(1, 13, 1, 15, 16, 15), Block.box(3, 1, 3, 13, 16, 13), Block.box(1, 3, 4, 15, 11, 12)), Axis.Z);
	public static final VoxelShaper STEAM_ENGINE_WALL = VoxelShaper.forHorizontal(
		or(Block.box(1, 1, 0, 15, 15, 3), Block.box(3, 3, 0, 13, 13, 15), Block.box(1, 4, 5, 15, 12, 13)),
		Direction.SOUTH);

	public static final VoxelShape TURNTABLE_SHAPE = Shapes.or(Block.box(1, 4, 1, 15, 8, 15), Block.box(5, 0, 5, 11, 4, 11));
	public static final VoxelShape CUCKOO_CLOCK = Block.box(1, 0, 1, 15, 19, 15);

	private static final VoxelShaper WHISTLE_BASE =
		VoxelShaper.forDirectional(Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(5, 0, 5, 11, 8, 11)), Direction.UP);
	private static final VoxelShape WHISTLE_SMALL = Block.box(4, 3, 4, 12, 16, 12),
		WHISTLE_MEDIUM = Block.box(3, 3, 3, 13, 16, 13), WHISTLE_LARGE = Block.box(2, 3, 2, 14, 16, 14);
	public static final VoxelShape WHISTLE_SMALL_FLOOR = Shapes.or(WHISTLE_SMALL, WHISTLE_BASE.get(Direction.UP));
	public static final VoxelShape WHISTLE_MEDIUM_FLOOR = Shapes.or(WHISTLE_MEDIUM, WHISTLE_BASE.get(Direction.UP));
	public static final VoxelShape WHISTLE_LARGE_FLOOR = Shapes.or(WHISTLE_LARGE, WHISTLE_BASE.get(Direction.UP));
	public static final VoxelShaper WHISTLE_SMALL_WALL =
		VoxelShaper.forHorizontal(Shapes.or(WHISTLE_SMALL, WHISTLE_BASE.get(Direction.NORTH)), Direction.SOUTH);
	public static final VoxelShaper WHISTLE_MEDIUM_WALL =
		VoxelShaper.forHorizontal(Shapes.or(WHISTLE_MEDIUM, WHISTLE_BASE.get(Direction.NORTH)), Direction.SOUTH);
	public static final VoxelShaper WHISTLE_LARGE_WALL =
		VoxelShaper.forHorizontal(Shapes.or(WHISTLE_LARGE, WHISTLE_BASE.get(Direction.NORTH)), Direction.SOUTH);
	public static final VoxelShape WHISTLE_EXTENDER_SMALL = Block.box(4, 0, 4, 12, 10, 12),
		WHISTLE_EXTENDER_MEDIUM = Block.box(3, 0, 3, 13, 10, 13),
		WHISTLE_EXTENDER_LARGE = Block.box(2, 0, 2, 14, 10, 14);
	public static final VoxelShape WHISTLE_EXTENDER_SMALL_DOUBLE = Block.box(4, 0, 4, 12, 18, 12),
		WHISTLE_EXTENDER_MEDIUM_DOUBLE = Block.box(3, 0, 3, 13, 18, 13),
		WHISTLE_EXTENDER_LARGE_DOUBLE = Block.box(2, 0, 2, 14, 18, 14);
	public static final VoxelShape WHISTLE_EXTENDER_SMALL_DOUBLE_CONNECTED = Block.box(4, 0, 4, 12, 16, 12),
		WHISTLE_EXTENDER_MEDIUM_DOUBLE_CONNECTED = Block.box(3, 0, 3, 13, 16, 13),
		WHISTLE_EXTENDER_LARGE_DOUBLE_CONNECTED = Block.box(2, 0, 2, 14, 16, 14);
	public static final VoxelShaper NIXIE_TUBE = VoxelShaper.forHorizontalAxis(
		Shapes.or(Block.box(9, 0, 5, 15, 12, 11), Block.box(1, 0, 5, 7, 12, 11)), Axis.Z);
	public static final VoxelShaper NIXIE_TUBE_CEILING = VoxelShaper.forHorizontalAxis(
		Shapes.or(Block.box(9, 4, 5, 15, 16, 11), Block.box(1, 4, 5, 7, 16, 11)), Axis.Z);
	public static final VoxelShaper NIXIE_TUBE_WALL = VoxelShaper.forHorizontal(
		Shapes.or(Block.box(5, 9, 0, 11, 15, 12), Block.box(5, 1, 0, 11, 7, 12)), Direction.SOUTH);
	public static final VoxelShaper FLAP_DISPLAY =
		VoxelShaper.forHorizontal(Block.box(0, 0, 3, 16, 16, 13), Direction.SOUTH);
	public static final VoxelShaper FACTORY_PANEL_FALLBACK =
		VoxelShaper.forDirectional(Block.box(0, 0, 0, 16, 2, 16), Direction.UP);
	public static final VoxelShaper DATA_GATHERER = VoxelShaper.forDirectional(
		Shapes.or(Block.box(1, 0, 1, 15, 6, 15), Block.box(3, 5, 3, 13, 9, 13)), Direction.UP);

	public static final VoxelShape CRATE_BLOCK_SHAPE = Block.box(1, 0, 1, 15, 14, 15);
	public static final VoxelShaper ITEM_HATCH = VoxelShaper.forHorizontal(
		or(Block.box(1, 0, 0, 15, 16, 2), Block.box(2, 2, 0, 14, 13, 3.8), Block.box(2, 4, 0, 14, 11, 5.8),
			Block.box(2, 6, 0, 14, 9, 7.8)),
		Direction.SOUTH);

	private static VoxelShape or(VoxelShape first, VoxelShape... rest) {
		VoxelShape shape = first;
		for (VoxelShape other : rest)
			shape = Shapes.or(shape, other);
		return shape;
	}

	private static Map<Axis, VoxelShape> axisMap(VoxelShape x, VoxelShape y, VoxelShape z) {
		Map<Axis, VoxelShape> map = new EnumMap<>(Axis.class);
		map.put(Axis.X, x);
		map.put(Axis.Y, y);
		map.put(Axis.Z, z);
		return map;
	}

	private static Map<Direction, VoxelShape> directionMap(VoxelShape down, VoxelShape up, VoxelShape north,
		VoxelShape south, VoxelShape west, VoxelShape east) {
		Map<Direction, VoxelShape> map = new EnumMap<>(Direction.class);
		map.put(Direction.DOWN, down);
		map.put(Direction.UP, up);
		map.put(Direction.NORTH, north);
		map.put(Direction.SOUTH, south);
		map.put(Direction.WEST, west);
		map.put(Direction.EAST, east);
		return map;
	}

}
