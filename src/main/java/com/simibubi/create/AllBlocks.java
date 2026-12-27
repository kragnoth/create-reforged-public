package com.simibubi.create;

import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;
import java.util.EnumMap;
import java.util.Map;

import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlock;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlock;
import com.simibubi.create.content.contraptions.bearing.SailBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlock;
import com.simibubi.create.content.contraptions.chassis.LinearChassisBlock;
import com.simibubi.create.content.contraptions.chassis.RadialChassisBlock;
import com.simibubi.create.content.contraptions.chassis.StickerBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonHeadBlock;
import com.simibubi.create.content.contraptions.piston.PistonExtensionPoleBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlock;
import com.simibubi.create.content.decoration.CardboardBlock;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.decoration.girder.GirderBlock;
import com.simibubi.create.content.decoration.girder.GirderEncasedShaftBlock;
import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.fluids.drain.ItemDrainBlock;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlock;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainDriveBlock;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlock;
import com.simibubi.create.content.kinetics.crank.HandCrankBlock;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.NozzleBlock;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlock;
import com.simibubi.create.content.kinetics.gauge.GaugeBlock;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlock;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlock;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlock;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlock;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlock;
import com.simibubi.create.content.kinetics.transmission.ClutchBlock;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;
import com.simibubi.create.content.logistics.chute.ChuteBlock;
import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.content.logistics.funnel.AndesiteFunnelBlock;
import com.simibubi.create.content.logistics.funnel.BeltFunnelBlock;
import com.simibubi.create.content.logistics.funnel.BrassFunnelBlock;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlock;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.materials.ExperienceBlock;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.LitBlazeBurnerBlock;
import com.simibubi.create.content.redstone.RoseQuartzLampBlock;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.contact.RedstoneContactBlock;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlock;
import com.simibubi.create.content.redstone.diodes.PoweredLatchBlock;
import com.simibubi.create.content.redstone.diodes.ToggleLatchBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlock;
import com.simibubi.create.content.redstone.rail.ControllerRailBlock;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlock;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlock;
import com.simibubi.create.content.schematics.table.SchematicTableBlock;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlock;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonHeadBlock;
import com.simibubi.create.content.contraptions.piston.PistonExtensionPoleBlock;
import com.simibubi.create.content.contraptions.pulley.PulleyBlock;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlock;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlock;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlock;
import com.simibubi.create.content.redstone.diodes.PoweredLatchBlock;
import com.simibubi.create.content.redstone.diodes.ToggleLatchBlock;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlock;
import com.simibubi.create.content.logistics.depot.EjectorBlock;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlock;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlock;
import com.simibubi.create.content.kinetics.fan.NozzleBlock;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock;
import com.simibubi.create.content.redstone.rail.ControllerRailBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock;
import com.simibubi.create.content.redstone.contact.RedstoneContactBlock;
import com.simibubi.create.content.contraptions.chassis.StickerBlock;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlock;
import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlock;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlock;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlock;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlock;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.decoration.CardboardBlock;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import com.simibubi.create.content.materials.ExperienceBlock;
import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.redstone.RoseQuartzLampBlock;
import net.minecraft.sounds.SoundEvents;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlock;
import com.simibubi.create.content.decoration.copycat.CopycatPanelBlock;
import com.simibubi.create.content.decoration.copycat.CopycatStepBlock;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlock;
import com.simibubi.create.content.equipment.bell.HauntedBellBlock;
import com.simibubi.create.content.equipment.bell.PeculiarBellBlock;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.kinetics.clock.CuckooClockBlock;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlock;
import com.simibubi.create.content.kinetics.turntable.TurntableBlock;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock;
import com.simibubi.create.content.decoration.steamWhistle.WhistleExtenderBlock;
import net.minecraft.world.item.Rarity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.trains.display.FlapDisplayBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlock;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlock;
import com.simibubi.create.content.logistics.chute.SmartChuteBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlock;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlock;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlock;
import com.simibubi.create.content.trains.station.StationBlock;
import com.simibubi.create.content.trains.observer.TrackObserverBlock;
import com.simibubi.create.content.trains.signal.SignalBlock;
public class AllBlocks {

	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Create.ID);

	private static BlockBehaviour.Properties stone(BlockBehaviour.Properties p) {
		return p.strength(1.5f, 6.0f)
			.sound(SoundType.STONE);
	}

	@SuppressWarnings("deprecation")
	public static final DeferredBlock<ShaftBlock> SHAFT = BLOCKS.registerBlock("shaft", ShaftBlock::new,
		p -> stone(p).mapColor(MapColor.METAL)
			.sound(SoundType.METAL)
			.noOcclusion()
			.forceSolidOff());

	public static final DeferredBlock<CogWheelBlock> COGWHEEL = BLOCKS.registerBlock("cogwheel", CogWheelBlock::small,
		p -> stone(p).sound(SoundType.WOOD)
			.mapColor(MapColor.DIRT)
			.noOcclusion());

	public static final DeferredBlock<CogWheelBlock> LARGE_COGWHEEL = BLOCKS.registerBlock("large_cogwheel",
		CogWheelBlock::large, p -> stone(p).sound(SoundType.WOOD)
			.mapColor(MapColor.DIRT)
			.noOcclusion());

	public static final DeferredBlock<GearboxBlock> GEARBOX = BLOCKS.registerBlock("gearbox", GearboxBlock::new,
		p -> stone(p).noOcclusion()
			.mapColor(MapColor.PODZOL));

	public static final DeferredBlock<CreativeMotorBlock> CREATIVE_MOTOR = BLOCKS.registerBlock("creative_motor",
		CreativeMotorBlock::new, p -> stone(p).mapColor(MapColor.COLOR_PURPLE)
			.noOcclusion()
			.forceSolidOn());

	private static BlockBehaviour.Properties wooden(BlockBehaviour.Properties p) {
		return p.strength(2.0f, 3.0f)
			.sound(SoundType.WOOD);
	}

	public static final DeferredBlock<WaterWheelBlock> WATER_WHEEL = BLOCKS.registerBlock("water_wheel",
		WaterWheelBlock::new, p -> wooden(p).noOcclusion()
			.mapColor(MapColor.DIRT));

	public static final DeferredBlock<LargeWaterWheelBlock> LARGE_WATER_WHEEL = BLOCKS.registerBlock("large_water_wheel",
		LargeWaterWheelBlock::new, p -> wooden(p).noOcclusion()
			.mapColor(MapColor.DIRT));

	public static final DeferredBlock<WaterWheelStructuralBlock> WATER_WHEEL_STRUCTURAL =
		BLOCKS.registerBlock("water_wheel_structure", WaterWheelStructuralBlock::new, p -> wooden(p).noOcclusion()
			.mapColor(MapColor.DIRT)
			.pushReaction(PushReaction.BLOCK)
			.noLootTable());

	public static final DeferredBlock<GearshiftBlock> GEARSHIFT = BLOCKS.registerBlock("gearshift", GearshiftBlock::new,
		p -> stone(p).noOcclusion()
			.mapColor(MapColor.STONE));

	public static final DeferredBlock<ClutchBlock> CLUTCH = BLOCKS.registerBlock("clutch", ClutchBlock::new,
		p -> stone(p).noOcclusion()
			.mapColor(MapColor.STONE));

	public static final DeferredBlock<ChainDriveBlock> ENCASED_CHAIN_DRIVE = BLOCKS.registerBlock("encased_chain_drive",
		ChainDriveBlock::new, p -> stone(p).noOcclusion()
			.mapColor(MapColor.PODZOL));

	public static final DeferredBlock<ChainGearshiftBlock> ADJUSTABLE_CHAIN_GEARSHIFT = BLOCKS.registerBlock(
		"adjustable_chain_gearshift", ChainGearshiftBlock::new, p -> stone(p).noOcclusion()
			.mapColor(MapColor.NETHER));

	public static final DeferredBlock<CasingBlock> ANDESITE_CASING = BLOCKS.registerBlock("andesite_casing", CasingBlock::new,
		p -> wooden(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<CasingBlock> COPPER_CASING = BLOCKS.registerBlock("copper_casing", CasingBlock::new,
		p -> wooden(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<CasingBlock> BRASS_CASING = BLOCKS.registerBlock("brass_casing", CasingBlock::new,
		p -> wooden(p).mapColor(MapColor.TERRACOTTA_BROWN));

	public static final DeferredBlock<EncasedShaftBlock> ANDESITE_ENCASED_SHAFT = encasedShaft("andesite", ANDESITE_CASING);
	public static final DeferredBlock<EncasedShaftBlock> BRASS_ENCASED_SHAFT = encasedShaft("brass", BRASS_CASING);
	public static final DeferredBlock<EncasedCogwheelBlock> ANDESITE_ENCASED_COGWHEEL =
		encasedCogwheel("andesite", false, ANDESITE_CASING);
	public static final DeferredBlock<EncasedCogwheelBlock> BRASS_ENCASED_COGWHEEL =
		encasedCogwheel("brass", false, BRASS_CASING);
	public static final DeferredBlock<EncasedCogwheelBlock> ANDESITE_ENCASED_LARGE_COGWHEEL =
		encasedCogwheel("andesite", true, ANDESITE_CASING);
	public static final DeferredBlock<EncasedCogwheelBlock> BRASS_ENCASED_LARGE_COGWHEEL =
		encasedCogwheel("brass", true, BRASS_CASING);

	private static DeferredBlock<EncasedShaftBlock> encasedShaft(String casing, DeferredBlock<? extends Block> casingBlock) {
		DeferredBlock<EncasedShaftBlock> block = BLOCKS.registerBlock(casing + "_encased_shaft",
			p -> new EncasedShaftBlock(p, casingBlock::get), p -> stone(p).noOcclusion()
				.mapColor(MapColor.PODZOL));
		EncasingRegistry.addVariant(SHAFT, block);
		return block;
	}

	private static DeferredBlock<EncasedCogwheelBlock> encasedCogwheel(String casing, boolean large,
		DeferredBlock<? extends Block> casingBlock) {
		DeferredBlock<EncasedCogwheelBlock> block = BLOCKS.registerBlock(
			casing + (large ? "_encased_large_cogwheel" : "_encased_cogwheel"),
			p -> new EncasedCogwheelBlock(p, large, casingBlock::get), p -> stone(p).noOcclusion()
				.mapColor(MapColor.PODZOL));
		EncasingRegistry.addVariant(large ? LARGE_COGWHEEL : COGWHEEL, block);
		return block;
	}

	public static final DeferredBlock<BeltBlock> BELT = BLOCKS.registerBlock("belt", BeltBlock::new,
		p -> p.sound(SoundType.WOOL)
			.strength(0.8f)
			.mapColor(MapColor.COLOR_GRAY)
			.noOcclusion());

	public static final DeferredBlock<DepotBlock> DEPOT = BLOCKS.registerBlock("depot", DepotBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_GRAY)
			.noOcclusion());

	public static final DeferredBlock<EjectorBlock> WEIGHTED_EJECTOR = BLOCKS.registerBlock("weighted_ejector",
		EjectorBlock::new, p -> stone(p).mapColor(MapColor.COLOR_GRAY)
			.noOcclusion());

	public static final DeferredBlock<BasinBlock> BASIN = BLOCKS.registerBlock("basin", BasinBlock::new,
		p -> stone(p).strength(2.0f, 6.0f)
			.sound(SoundType.NETHERITE_BLOCK)
			.mapColor(MapColor.COLOR_GRAY)
			.noOcclusion()
			.requiresCorrectToolForDrops());

	public static final DeferredBlock<GaugeBlock> SPEEDOMETER = BLOCKS.registerBlock("speedometer", GaugeBlock::speed,
		p -> wooden(p).noOcclusion()
			.mapColor(MapColor.PODZOL));

	public static final DeferredBlock<GaugeBlock> STRESSOMETER = BLOCKS.registerBlock("stressometer", GaugeBlock::stress,
		p -> wooden(p).noOcclusion()
			.mapColor(MapColor.PODZOL));

	public static final DeferredBlock<EncasedFanBlock> ENCASED_FAN = BLOCKS.registerBlock("encased_fan",
		EncasedFanBlock::new, p -> stone(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<NozzleBlock> NOZZLE = BLOCKS.registerBlock("nozzle", NozzleBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_LIGHT_GRAY)
			.noOcclusion());

	public static final DeferredBlock<MillstoneBlock> MILLSTONE = BLOCKS.registerBlock("millstone", MillstoneBlock::new,
		p -> stone(p).noOcclusion()
			.mapColor(MapColor.METAL));

	public static final DeferredBlock<CrushingWheelBlock> CRUSHING_WHEEL = BLOCKS.registerBlock("crushing_wheel",
		CrushingWheelBlock::new, p -> stone(p).noOcclusion()
			.mapColor(MapColor.METAL));

	public static final DeferredBlock<CrushingWheelControllerBlock> CRUSHING_WHEEL_CONTROLLER =
		BLOCKS.registerBlock("crushing_wheel_controller", CrushingWheelControllerBlock::new,
			p -> p.mapColor(MapColor.STONE)
				.noOcclusion()
				.noLootTable()
				.noCollision()
				.pushReaction(PushReaction.BLOCK));

	public static final DeferredBlock<MechanicalPressBlock> MECHANICAL_PRESS = BLOCKS.registerBlock("mechanical_press",
		MechanicalPressBlock::new, p -> stone(p).noOcclusion()
			.mapColor(MapColor.PODZOL));

	public static final DeferredBlock<SawBlock> MECHANICAL_SAW = BLOCKS.registerBlock("mechanical_saw", SawBlock::new,
		p -> stone(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<DeployerBlock> DEPLOYER = BLOCKS.registerBlock("deployer", DeployerBlock::new,
		p -> stone(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<MechanicalMixerBlock> MECHANICAL_MIXER = BLOCKS.registerBlock("mechanical_mixer",
		MechanicalMixerBlock::new, p -> stone(p).noOcclusion()
			.mapColor(MapColor.STONE));

	public static final DeferredBlock<BlazeBurnerBlock> BLAZE_BURNER = BLOCKS.registerBlock("blaze_burner",
		BlazeBurnerBlock::new, p -> p.strength(3.0f, 6.0f)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.COLOR_GRAY)
			.lightLevel(BlazeBurnerBlock::getLight));

	public static final DeferredBlock<LitBlazeBurnerBlock> LIT_BLAZE_BURNER = BLOCKS.registerBlock("lit_blaze_burner",
		LitBlazeBurnerBlock::new, p -> p.strength(3.0f, 6.0f)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.COLOR_LIGHT_GRAY)
			.lightLevel(LitBlazeBurnerBlock::getLight));

	private static BlockBehaviour.Properties softMetal(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.GOLD)
			.requiresCorrectToolForDrops()
			.strength(3.0f, 6.0f)
			.sound(SoundType.METAL);
	}

	private static BlockBehaviour.Properties copperMetal(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.COLOR_ORANGE)
			.strength(3.0f, 6.0f)
			.sound(SoundType.COPPER)
			.requiresCorrectToolForDrops();
	}

	public static final DeferredBlock<SpoutBlock> SPOUT = BLOCKS.registerBlock("spout", SpoutBlock::new,
		p -> copperMetal(p).noOcclusion());

	public static final DeferredBlock<ItemDrainBlock> ITEM_DRAIN = BLOCKS.registerBlock("item_drain",
		ItemDrainBlock::new, p -> copperMetal(p).noOcclusion());

	@SuppressWarnings("deprecation")
	public static final DeferredBlock<FluidPipeBlock> FLUID_PIPE = BLOCKS.registerBlock("fluid_pipe",
		FluidPipeBlock::new, p -> copperMetal(p).forceSolidOff()
			.noOcclusion());

	public static final DeferredBlock<EncasedPipeBlock> ENCASED_FLUID_PIPE = BLOCKS.registerBlock("encased_fluid_pipe",
		p -> new EncasedPipeBlock(p, COPPER_CASING::get), p -> copperMetal(p).noOcclusion()
			.isRedstoneConductor((state, level, pos) -> false));

	static {
		EncasingRegistry.addVariant(FLUID_PIPE, ENCASED_FLUID_PIPE);
	}

	@SuppressWarnings("deprecation")
	public static final DeferredBlock<GlassFluidPipeBlock> GLASS_FLUID_PIPE = BLOCKS.registerBlock("glass_fluid_pipe",
		GlassFluidPipeBlock::new, p -> copperMetal(p).forceSolidOff()
			.noOcclusion());

	public static final DeferredBlock<ChainConveyorBlock> CHAIN_CONVEYOR = BLOCKS.registerBlock("chain_conveyor",
		ChainConveyorBlock::new, p -> stone(p).mapColor(MapColor.PODZOL).noOcclusion());
	public static final DeferredBlock<PumpBlock> MECHANICAL_PUMP = BLOCKS.registerBlock("mechanical_pump",
		PumpBlock::new, p -> copperMetal(p).mapColor(MapColor.STONE)
			.noOcclusion());

	public static final DeferredBlock<FluidValveBlock> FLUID_VALVE = BLOCKS.registerBlock("fluid_valve",
		FluidValveBlock::new, p -> copperMetal(p).noOcclusion());
	public static final DeferredBlock<SmartFluidPipeBlock> SMART_FLUID_PIPE = BLOCKS.registerBlock("smart_fluid_pipe",
		SmartFluidPipeBlock::new, p -> copperMetal(p).mapColor(MapColor.TERRACOTTA_YELLOW).noOcclusion());
	public static final DeferredBlock<HosePulleyBlock> HOSE_PULLEY = BLOCKS.registerBlock("hose_pulley",
		HosePulleyBlock::new, p -> copperMetal(p).mapColor(MapColor.STONE).noOcclusion());

	public static final DeferredBlock<FluidTankBlock> FLUID_TANK = BLOCKS.registerBlock("fluid_tank",
		FluidTankBlock::regular, p -> copperMetal(p).noOcclusion()
			.isRedstoneConductor((state, level, pos) -> true));

	public static final DeferredBlock<SteamEngineBlock> STEAM_ENGINE = BLOCKS.registerBlock("steam_engine",
		SteamEngineBlock::new, AllBlocks::copperMetal);

	public static final DeferredBlock<PoweredShaftBlock> POWERED_SHAFT = BLOCKS.registerBlock("powered_shaft",
		PoweredShaftBlock::new, p -> stone(p).mapColor(MapColor.METAL)
			.sound(SoundType.METAL)
			.noOcclusion()
			.forceSolidOn());

	public static final DeferredBlock<AndesiteFunnelBlock> ANDESITE_FUNNEL = BLOCKS.registerBlock("andesite_funnel",
		AndesiteFunnelBlock::new, p -> stone(p).mapColor(MapColor.STONE)
			.noOcclusion());

	public static final DeferredBlock<BeltFunnelBlock> ANDESITE_BELT_FUNNEL = BLOCKS.registerBlock(
		"andesite_belt_funnel", p -> new BeltFunnelBlock(ANDESITE_FUNNEL, p), p -> stone(p).mapColor(MapColor.STONE)
			.noOcclusion());

	public static final DeferredBlock<BrassFunnelBlock> BRASS_FUNNEL = BLOCKS.registerBlock("brass_funnel",
		BrassFunnelBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_YELLOW)
			.noOcclusion());

	public static final DeferredBlock<BeltFunnelBlock> BRASS_BELT_FUNNEL = BLOCKS.registerBlock("brass_belt_funnel",
		p -> new BeltFunnelBlock(BRASS_FUNNEL, p), p -> stone(p).mapColor(MapColor.TERRACOTTA_YELLOW)
			.noOcclusion());

	public static final DeferredBlock<BeltTunnelBlock> ANDESITE_TUNNEL = BLOCKS.registerBlock("andesite_tunnel",
		BeltTunnelBlock::new, p -> stone(p).mapColor(MapColor.STONE)
			.noOcclusion());

	public static final DeferredBlock<BrassTunnelBlock> BRASS_TUNNEL = BLOCKS.registerBlock("brass_tunnel",
		BrassTunnelBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_YELLOW)
			.noOcclusion());

	public static final DeferredBlock<RedstoneLinkBlock> REDSTONE_LINK = BLOCKS.registerBlock("redstone_link",
		RedstoneLinkBlock::new, p -> wooden(p).mapColor(MapColor.TERRACOTTA_BROWN).forceSolidOn());
	public static final DeferredBlock<LecternControllerBlock> LECTERN_CONTROLLER = BLOCKS.registerBlock(
		"lectern_controller", LecternControllerBlock::new, p -> p.mapColor(MapColor.WOOD)
			.instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava());
	public static final DeferredBlock<AnalogLeverBlock> ANALOG_LEVER = BLOCKS.registerBlock("analog_lever",
		AnalogLeverBlock::new, p -> p.noCollision().strength(0.5F).sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<BrassDiodeBlock> PULSE_REPEATER = BLOCKS.registerBlock("pulse_repeater",
		BrassDiodeBlock::new, p -> p.instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<BrassDiodeBlock> PULSE_EXTENDER = BLOCKS.registerBlock("pulse_extender",
		BrassDiodeBlock::new, p -> p.instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<BrassDiodeBlock> PULSE_TIMER = BLOCKS.registerBlock("pulse_timer",
		BrassDiodeBlock::new, p -> p.instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<PoweredLatchBlock> POWERED_LATCH = BLOCKS.registerBlock("powered_latch",
		PoweredLatchBlock::new, p -> p.instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<ToggleLatchBlock> POWERED_TOGGLE_LATCH = BLOCKS.registerBlock(
		"powered_toggle_latch", ToggleLatchBlock::new,
		p -> p.instabreak().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY));
	public static final DeferredBlock<SignalBlock> TRACK_SIGNAL = BLOCKS.registerBlock("track_signal",
		SignalBlock::new, p -> softMetal(p).mapColor(MapColor.PODZOL).noOcclusion().sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<TrackObserverBlock> TRACK_OBSERVER = BLOCKS.registerBlock("track_observer",
		TrackObserverBlock::new, p -> softMetal(p).mapColor(MapColor.PODZOL).noOcclusion().sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<SmartObserverBlock> SMART_OBSERVER = BLOCKS.registerBlock("content_observer",
		SmartObserverBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
			.isRedstoneConductor((s, l, q) -> false));
	public static final DeferredBlock<FactoryPanelBlock> FACTORY_GAUGE = BLOCKS.registerBlock("factory_gauge",
		FactoryPanelBlock::new, p -> copperMetal(p).noOcclusion().forceSolidOn());
	public static final DeferredBlock<ThresholdSwitchBlock> THRESHOLD_SWITCH = BLOCKS.registerBlock("stockpile_switch",
		ThresholdSwitchBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion()
			.isRedstoneConductor((s, l, q) -> false));
	public static final DeferredBlock<ChuteBlock> CHUTE = BLOCKS.registerBlock("chute", ChuteBlock::new,
		p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.COLOR_GRAY)
			.sound(SoundType.NETHERITE_BLOCK)
			.noOcclusion()
			.isSuffocating((state, level, pos) -> false));

	public static final DeferredBlock<ItemVaultBlock> ITEM_VAULT = BLOCKS.registerBlock("item_vault",
		ItemVaultBlock::new, p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.TERRACOTTA_BLUE)
			.sound(SoundType.NETHERITE_BLOCK)
			.explosionResistance(1200));

	public static final DeferredBlock<ArmBlock> MECHANICAL_ARM = BLOCKS.registerBlock("mechanical_arm", ArmBlock::new,
		p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.TERRACOTTA_YELLOW)
			.sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<Block> INDUSTRIAL_IRON_BLOCK = BLOCKS.registerBlock("industrial_iron_block",
		Block::new, p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.COLOR_GRAY)
			.sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<RotatedPillarBlock> ROSE_QUARTZ_BLOCK =
		BLOCKS.registerBlock("rose_quartz_block", RotatedPillarBlock::new, p -> p.strength(1.5f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.TERRACOTTA_PINK)
			.sound(SoundType.DEEPSLATE));
	public static final DeferredBlock<Block> ROSE_QUARTZ_TILES = BLOCKS.registerBlock("rose_quartz_tiles", Block::new,
		p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.TERRACOTTA_PINK)
			.sound(SoundType.DEEPSLATE));
	public static final DeferredBlock<Block> SMALL_ROSE_QUARTZ_TILES =
		BLOCKS.registerBlock("small_rose_quartz_tiles", Block::new, p -> p.strength(3.0f, 6.0f)
			.requiresCorrectToolForDrops()
			.mapColor(MapColor.TERRACOTTA_PINK)
			.sound(SoundType.DEEPSLATE));

	public static final DeferredBlock<Block> ZINC_ORE = BLOCKS.registerBlock("zinc_ore", Block::new,
		p -> p.strength(3.0f, 3.0f)
			.mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops()
			.sound(SoundType.STONE));

	public static final DeferredBlock<Block> DEEPSLATE_ZINC_ORE = BLOCKS.registerBlock("deepslate_zinc_ore",
		Block::new, p -> p.strength(4.5f, 3.0f)
			.mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops()
			.sound(SoundType.DEEPSLATE));

	public static final DeferredBlock<Block> RAW_ZINC_BLOCK = BLOCKS.registerBlock("raw_zinc_block", Block::new,
		p -> p.strength(5.0f, 6.0f)
			.mapColor(MapColor.GLOW_LICHEN)
			.requiresCorrectToolForDrops());

	public static final DeferredBlock<Block> ZINC_BLOCK = BLOCKS.registerBlock("zinc_block", Block::new,
		p -> p.strength(5.0f, 6.0f)
			.mapColor(MapColor.GLOW_LICHEN)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops());

	public static final DeferredBlock<Block> BRASS_BLOCK = BLOCKS.registerBlock("brass_block", Block::new,
		p -> p.strength(5.0f, 6.0f)
			.mapColor(MapColor.TERRACOTTA_YELLOW)
			.sound(SoundType.METAL)
			.requiresCorrectToolForDrops());

	public static final DeferredBlock<GirderBlock> METAL_GIRDER = BLOCKS.registerBlock("metal_girder", GirderBlock::new,
		p -> softMetal(p).mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<GirderEncasedShaftBlock> METAL_GIRDER_ENCASED_SHAFT = BLOCKS.registerBlock("metal_girder_encased_shaft", GirderEncasedShaftBlock::new,
		p -> softMetal(p).mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<DrillBlock> MECHANICAL_DRILL = BLOCKS.registerBlock("mechanical_drill", DrillBlock::new,
		p -> stone(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<ValveHandleBlock> COPPER_VALVE_HANDLE = BLOCKS.registerBlock("copper_valve_handle",
		ValveHandleBlock::copper, AllBlocks::copperMetal);

	public static final Map<DyeColor, DeferredBlock<ValveHandleBlock>> DYED_VALVE_HANDLES = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			DYED_VALVE_HANDLES.put(colour, BLOCKS.registerBlock(colour.getSerializedName() + "_valve_handle",
				p -> ValveHandleBlock.dyed(p, colour), p -> copperMetal(p).mapColor(colour.getMapColor())));
	}

	public static final Map<DyeColor, DeferredBlock<ToolboxBlock>> TOOLBOXES = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			TOOLBOXES.put(colour, BLOCKS.registerBlock(colour.getSerializedName() + "_toolbox",
				p -> new ToolboxBlock(p, colour), p -> wooden(p).mapColor(colour.getMapColor())
					.forceSolidOn()));
	}

	public static final Map<DyeColor, DeferredBlock<TableClothBlock>> TABLE_CLOTHS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			TABLE_CLOTHS.put(colour, BLOCKS.registerBlock(colour.getSerializedName() + "_table_cloth",
				p -> new TableClothBlock(p, colour),
				() -> BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.BLACK_CARPET).mapColor(colour.getMapColor())));
	}

	public static final DeferredBlock<TableClothBlock> ANDESITE_TABLE_CLOTH = BLOCKS.registerBlock("andesite_table_cloth",
		p -> new TableClothBlock(p, "andesite"), p -> stone(p).mapColor(MapColor.STONE).requiresCorrectToolForDrops());
	public static final DeferredBlock<TableClothBlock> BRASS_TABLE_CLOTH = BLOCKS.registerBlock("brass_table_cloth",
		p -> new TableClothBlock(p, "brass"), p -> softMetal(p).mapColor(MapColor.TERRACOTTA_YELLOW));
	public static final DeferredBlock<TableClothBlock> COPPER_TABLE_CLOTH = BLOCKS.registerBlock("copper_table_cloth",
		p -> new TableClothBlock(p, "copper"), p -> copperMetal(p).requiresCorrectToolForDrops());

	public static java.util.List<DeferredBlock<TableClothBlock>> allTableCloths() {
		java.util.List<DeferredBlock<TableClothBlock>> list = new java.util.ArrayList<>(TABLE_CLOTHS.values());
		list.add(ANDESITE_TABLE_CLOTH);
		list.add(BRASS_TABLE_CLOTH);
		list.add(COPPER_TABLE_CLOTH);
		return list;
	}

	public static final Map<DyeColor, DeferredBlock<SeatBlock>> SEATS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			SEATS.put(colour, BLOCKS.registerBlock(colour.getSerializedName() + "_seat",
				p -> new SeatBlock(p, colour), p -> wooden(p).mapColor(colour.getMapColor())));
	}
	public static final DeferredBlock<HandCrankBlock> HAND_CRANK = BLOCKS.registerBlock("hand_crank",
		HandCrankBlock::new, p -> wooden(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<SpeedControllerBlock> ROTATION_SPEED_CONTROLLER = BLOCKS.registerBlock(
		"rotation_speed_controller", SpeedControllerBlock::new,
		p -> softMetal(p).mapColor(MapColor.TERRACOTTA_YELLOW));

	public static final DeferredBlock<SequencedGearshiftBlock> SEQUENCED_GEARSHIFT = BLOCKS.registerBlock(
		"sequenced_gearshift", SequencedGearshiftBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_BROWN));

	public static final DeferredBlock<LinearChassisBlock> LINEAR_CHASSIS = BLOCKS.registerBlock("linear_chassis", LinearChassisBlock::new,
		p -> wooden(p).mapColor(MapColor.TERRACOTTA_BROWN));

	public static final DeferredBlock<RadialChassisBlock> RADIAL_CHASSIS = BLOCKS.registerBlock("radial_chassis", RadialChassisBlock::new,
		p -> wooden(p).mapColor(MapColor.DIRT));

	public static final DeferredBlock<SailBlock> SAIL = BLOCKS.registerBlock("white_sail",
		p -> SailBlock.withCanvas(p, DyeColor.WHITE),
		p -> wooden(p).mapColor(MapColor.SNOW).sound(SoundType.SCAFFOLDING).noOcclusion());

	public static final DeferredBlock<SailBlock> SAIL_FRAME = BLOCKS.registerBlock("sail_frame", SailBlock::frame,
		p -> wooden(p).mapColor(MapColor.DIRT).sound(SoundType.SCAFFOLDING).noOcclusion());

	public static final Map<DyeColor, DeferredBlock<SailBlock>> DYED_SAILS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			DYED_SAILS.put(colour, colour == DyeColor.WHITE ? SAIL
				: BLOCKS.registerBlock(colour.getSerializedName() + "_sail", p -> SailBlock.withCanvas(p, colour),
					p -> wooden(p).mapColor(colour.getMapColor()).sound(SoundType.SCAFFOLDING).noOcclusion()));
	}

	public static final DeferredBlock<LinearChassisBlock> SECONDARY_LINEAR_CHASSIS = BLOCKS.registerBlock("secondary_linear_chassis", LinearChassisBlock::new,
		p -> wooden(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<RedstoneContactBlock> REDSTONE_CONTACT = BLOCKS.registerBlock("redstone_contact",
		RedstoneContactBlock::new, p -> stone(p).mapColor(MapColor.COLOR_GRAY));
	public static final DeferredBlock<StickerBlock> STICKER = BLOCKS.registerBlock("sticker",
		StickerBlock::new, p -> stone(p).noOcclusion());
	public static final DeferredBlock<com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock> TRAIN_CONTROLS =
		BLOCKS.registerBlock("controls", com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock::new,
			p -> softMetal(p).mapColor(MapColor.TERRACOTTA_BROWN).sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<ContraptionControlsBlock> CONTRAPTION_CONTROLS =
		BLOCKS.registerBlock("contraption_controls", ContraptionControlsBlock::new, p -> stone(p).mapColor(MapColor.PODZOL));
	public static final DeferredBlock<GantryCarriageBlock> GANTRY_CARRIAGE = BLOCKS.registerBlock("gantry_carriage",
		GantryCarriageBlock::new, p -> stone(p).noOcclusion().mapColor(MapColor.PODZOL));
	public static final DeferredBlock<GantryShaftBlock> GANTRY_SHAFT = BLOCKS.registerBlock("gantry_shaft",
		GantryShaftBlock::new, p -> stone(p).mapColor(MapColor.NETHER).forceSolidOn());
	public static final DeferredBlock<RollerBlock> MECHANICAL_ROLLER = BLOCKS.registerBlock("mechanical_roller",
		RollerBlock::new, p -> stone(p).mapColor(MapColor.COLOR_GRAY).noOcclusion());
	public static final DeferredBlock<PortableStorageInterfaceBlock> PORTABLE_STORAGE_INTERFACE =
		BLOCKS.registerBlock("portable_storage_interface", PortableStorageInterfaceBlock::forItems,
			p -> stone(p).mapColor(MapColor.PODZOL));
	public static final DeferredBlock<PortableStorageInterfaceBlock> PORTABLE_FLUID_INTERFACE =
		BLOCKS.registerBlock("portable_fluid_interface", PortableStorageInterfaceBlock::forFluids,
			p -> copperMetal(p).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY));
	public static final DeferredBlock<HarvesterBlock> MECHANICAL_HARVESTER = BLOCKS.registerBlock("mechanical_harvester",
		HarvesterBlock::new, p -> stone(p).mapColor(MapColor.METAL).forceSolidOn());
	public static final DeferredBlock<PloughBlock> MECHANICAL_PLOUGH = BLOCKS.registerBlock("mechanical_plough",
		PloughBlock::new, p -> stone(p).mapColor(MapColor.COLOR_GRAY).forceSolidOn());
	public static final DeferredBlock<CartAssemblerBlock> CART_ASSEMBLER = BLOCKS.registerBlock("cart_assembler",
		CartAssemblerBlock::new, p -> stone(p).noOcclusion().mapColor(MapColor.COLOR_GRAY));
	public static final DeferredBlock<ControllerRailBlock> CONTROLLER_RAIL = BLOCKS.registerBlock("controller_rail",
		ControllerRailBlock::new, p -> p.noCollision().strength(0.7F).sound(SoundType.METAL));
	public static final DeferredBlock<CartAssemblerBlock.MinecartAnchorBlock> MINECART_ANCHOR =
		BLOCKS.registerBlock("minecart_anchor", CartAssemblerBlock.MinecartAnchorBlock::new, p -> stone(p));
	public static final DeferredBlock<MechanicalBearingBlock> MECHANICAL_BEARING = BLOCKS.registerBlock("mechanical_bearing", MechanicalBearingBlock::new,
		p -> stone(p).mapColor(MapColor.PODZOL).noOcclusion());

	public static final DeferredBlock<BacktankBlock> COPPER_BACKTANK = BLOCKS.registerBlock("copper_backtank",
		BacktankBlock::new, p -> copperMetal(p).noOcclusion());
	public static final DeferredBlock<BacktankBlock> NETHERITE_BACKTANK = BLOCKS.registerBlock("netherite_backtank",
		BacktankBlock::new, p -> p.mapColor(MapColor.COLOR_BLACK)
			.strength(50.0f, 1200.0f)
			.sound(SoundType.NETHERITE_BLOCK)
			.requiresCorrectToolForDrops()
			.noOcclusion());
	public static final DeferredBlock<ClockworkBearingBlock> CLOCKWORK_BEARING = BLOCKS.registerBlock("clockwork_bearing",
		ClockworkBearingBlock::new, p -> stone(p).mapColor(MapColor.TERRACOTTA_BROWN).noOcclusion());
	public static final DeferredBlock<WindmillBearingBlock> WINDMILL_BEARING = BLOCKS.registerBlock("windmill_bearing", WindmillBearingBlock::new,
		p -> stone(p).mapColor(MapColor.PODZOL).noOcclusion());

	public static final DeferredBlock<MechanicalPistonBlock> MECHANICAL_PISTON = BLOCKS.registerBlock("mechanical_piston",
		MechanicalPistonBlock::normal, p -> stone(p).mapColor(MapColor.PODZOL).noOcclusion());
	public static final DeferredBlock<MechanicalPistonBlock> STICKY_MECHANICAL_PISTON = BLOCKS.registerBlock(
		"sticky_mechanical_piston", MechanicalPistonBlock::sticky, p -> stone(p).mapColor(MapColor.PODZOL).noOcclusion());
	public static final DeferredBlock<PistonExtensionPoleBlock> PISTON_EXTENSION_POLE = BLOCKS.registerBlock(
		"piston_extension_pole", PistonExtensionPoleBlock::new, p -> p.strength(1.5f).pushReaction(PushReaction.BLOCK)
			.sound(SoundType.SCAFFOLDING).mapColor(MapColor.WOOD).forceSolidOn());
	public static final DeferredBlock<MechanicalPistonHeadBlock> MECHANICAL_PISTON_HEAD = BLOCKS.registerBlock(
		"mechanical_piston_head", MechanicalPistonHeadBlock::new, p -> p.strength(1.5f).pushReaction(PushReaction.BLOCK)
			.sound(SoundType.STONE).mapColor(MapColor.PODZOL).forceSolidOn());

	public static final DeferredBlock<PulleyBlock> ROPE_PULLEY = BLOCKS.registerBlock("rope_pulley", PulleyBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_BROWN).noOcclusion());
	public static final DeferredBlock<ElevatorPulleyBlock> ELEVATOR_PULLEY = BLOCKS.registerBlock("elevator_pulley",
		ElevatorPulleyBlock::new, p -> softMetal(p).mapColor(MapColor.TERRACOTTA_BROWN));
	public static final DeferredBlock<StationBlock> TRACK_STATION = BLOCKS.registerBlock("track_station",
		StationBlock::new, p -> softMetal(p).mapColor(MapColor.PODZOL).sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<ElevatorContactBlock> ELEVATOR_CONTACT = BLOCKS.registerBlock("elevator_contact",
		ElevatorContactBlock::new, p -> softMetal(p).mapColor(MapColor.TERRACOTTA_YELLOW).lightLevel(ElevatorContactBlock::getLight));
	public static final DeferredBlock<PulleyBlock.RopeBlock> ROPE = BLOCKS.registerBlock("rope", PulleyBlock.RopeBlock::new,
		p -> p.sound(SoundType.WOOL).mapColor(MapColor.COLOR_BROWN));
	public static final DeferredBlock<PulleyBlock.MagnetBlock> PULLEY_MAGNET = BLOCKS.registerBlock("pulley_magnet",
		PulleyBlock.MagnetBlock::new, p -> stone(p));

	public static final DeferredBlock<CardboardBlock> BOUND_CARDBOARD_BLOCK = BLOCKS.registerBlock("bound_cardboard_block", CardboardBlock::new,
		p -> p.strength(0.2f).mapColor(MapColor.COLOR_BROWN).sound(SoundType.CHISELED_BOOKSHELF).ignitedByLava());

	public static final DeferredBlock<CardboardBlock> CARDBOARD_BLOCK = BLOCKS.registerBlock("cardboard_block", CardboardBlock::new,
		p -> p.strength(0.2f).mapColor(MapColor.COLOR_BROWN).sound(SoundType.CHISELED_BOOKSHELF).ignitedByLava());

	public static final DeferredBlock<com.simibubi.create.content.logistics.packager.PackagerBlock> PACKAGER = BLOCKS.registerBlock("packager",
		com.simibubi.create.content.logistics.packager.PackagerBlock::new, p -> softMetal(p).noOcclusion()
			.isRedstoneConductor((state, level, pos) -> false).mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<com.simibubi.create.content.logistics.packager.repackager.RepackagerBlock> REPACKAGER = BLOCKS.registerBlock("repackager",
		com.simibubi.create.content.logistics.packager.repackager.RepackagerBlock::new, p -> softMetal(p).noOcclusion()
			.isRedstoneConductor((state, level, pos) -> false).mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<ExperienceBlock> EXPERIENCE_BLOCK = BLOCKS.registerBlock("experience_block", ExperienceBlock::new,
		p -> softMetal(p).mapColor(MapColor.PLANT).sound(new DeferredSoundType(1,.5f, () -> SoundEvents.AMETHYST_BLOCK_BREAK, () -> SoundEvents.AMETHYST_BLOCK_STEP, () -> SoundEvents.AMETHYST_BLOCK_PLACE, () -> SoundEvents.AMETHYST_BLOCK_HIT, () -> SoundEvents.AMETHYST_BLOCK_FALL)).requiresCorrectToolForDrops().lightLevel(s -> 15));

	public static final DeferredBlock<PlacardBlock> PLACARD = BLOCKS.registerBlock("placard", PlacardBlock::new,
		p -> copperMetal(p).forceSolidOn());

	public static final DeferredBlock<com.simibubi.create.content.trains.bogey.StandardBogeyBlock> SMALL_BOGEY =
		BLOCKS.registerBlock("small_bogey", p -> com.simibubi.create.content.trains.bogey.StandardBogeyBlock.standard(p,
			"small_bogey", com.simibubi.create.content.trains.bogey.BogeySizes.SMALL), AllBlocks::bogeyProperties);
	public static final DeferredBlock<com.simibubi.create.content.trains.bogey.StandardBogeyBlock> LARGE_BOGEY =
		BLOCKS.registerBlock("large_bogey", p -> com.simibubi.create.content.trains.bogey.StandardBogeyBlock.standard(p,
			"large_bogey", com.simibubi.create.content.trains.bogey.BogeySizes.LARGE), AllBlocks::bogeyProperties);

	private static BlockBehaviour.Properties bogeyProperties(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.PODZOL).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
			.sound(SoundType.NETHERITE_BLOCK).noOcclusion();
	}
	public static final DeferredBlock<CasingBlock> RAILWAY_CASING = BLOCKS.registerBlock("railway_casing", CasingBlock::new,
		p -> stone(p).mapColor(MapColor.TERRACOTTA_CYAN).sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<CasingBlock> REFINED_RADIANCE_CASING = BLOCKS.registerBlock("refined_radiance_casing", CasingBlock::new,
		p -> stone(p).mapColor(MapColor.SNOW).lightLevel($ -> 12).sound(SoundType.WOOD));

	public static final DeferredBlock<RoseQuartzLampBlock> ROSE_QUARTZ_LAMP = BLOCKS.registerBlock("rose_quartz_lamp", RoseQuartzLampBlock::new,
		p -> p.strength(0.3f).sound(SoundType.GLASS).mapColor(MapColor.TERRACOTTA_PINK).lightLevel(s -> s.getValue(RoseQuartzLampBlock.POWERING) ? 15 : 0));

	public static final DeferredBlock<CasingBlock> SHADOW_STEEL_CASING = BLOCKS.registerBlock("shadow_steel_casing", CasingBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_BLACK).sound(SoundType.WOOD));

	public static final DeferredBlock<ClipboardBlock> CLIPBOARD = BLOCKS.registerBlock("clipboard", ClipboardBlock::new,
		p -> wooden(p).forceSolidOn());
	public static final DeferredBlock<Block> COPYCAT_BASE = BLOCKS.registerBlock("copycat_base", Block::new,
		p -> softMetal(p).mapColor(MapColor.GLOW_LICHEN));

	public static final DeferredBlock<WrenchableDirectionalBlock> COPYCAT_BARS = BLOCKS.registerBlock("copycat_bars", WrenchableDirectionalBlock::new,
		p -> p);

	public static final DeferredBlock<CopycatPanelBlock> COPYCAT_PANEL = BLOCKS.registerBlock("copycat_panel", CopycatPanelBlock::new,
		p -> softMetal(p).noOcclusion().mapColor(MapColor.NONE).isValidSpawn((state, level, pos, type) -> false));

	public static final DeferredBlock<CopycatStepBlock> COPYCAT_STEP = BLOCKS.registerBlock("copycat_step", CopycatStepBlock::new,
		p -> softMetal(p).forceSolidOn().noOcclusion().mapColor(MapColor.NONE).isValidSpawn((state, level, pos, type) -> false));
	public static final DeferredBlock<SchematicTableBlock> SCHEMATIC_TABLE = BLOCKS.registerBlock("schematic_table", SchematicTableBlock::new,
		p -> p.mapColor(MapColor.PODZOL).forceSolidOn().strength(2.5F).sound(SoundType.WOOD));

	public static final DeferredBlock<SchematicannonBlock> SCHEMATICANNON = BLOCKS.registerBlock("schematicannon", SchematicannonBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_GRAY).strength(3.5F));

	public static final DeferredBlock<DeskBellBlock> DESK_BELL = BLOCKS.registerBlock("desk_bell", DeskBellBlock::new,
		p -> p.mapColor(MapColor.SAND));

	public static final DeferredBlock<HauntedBellBlock> HAUNTED_BELL = BLOCKS.registerBlock("haunted_bell", HauntedBellBlock::new,
		p -> softMetal(p).mapColor(MapColor.SAND).forceSolidOn().noOcclusion().sound(SoundType.ANVIL));

	public static final DeferredBlock<PeculiarBellBlock> PECULIAR_BELL = BLOCKS.registerBlock("peculiar_bell", PeculiarBellBlock::new,
		p -> softMetal(p).mapColor(MapColor.GOLD).forceSolidOn().noOcclusion().sound(SoundType.ANVIL));
	public static final DeferredBlock<MechanicalCrafterBlock> MECHANICAL_CRAFTER = BLOCKS.registerBlock("mechanical_crafter", MechanicalCrafterBlock::new,
		p -> softMetal(p).noOcclusion().mapColor(MapColor.TERRACOTTA_YELLOW));

	public static final DeferredBlock<CuckooClockBlock> CUCKOO_CLOCK = BLOCKS.registerBlock("cuckoo_clock", CuckooClockBlock::regular,
		p -> wooden(p).mapColor(MapColor.TERRACOTTA_YELLOW));

	public static final DeferredBlock<FlywheelBlock> FLYWHEEL = BLOCKS.registerBlock("flywheel", FlywheelBlock::new,
		p -> softMetal(p).noOcclusion().mapColor(MapColor.TERRACOTTA_YELLOW));

	public static final DeferredBlock<CuckooClockBlock> MYSTERIOUS_CUCKOO_CLOCK = BLOCKS.registerBlock("mysterious_cuckoo_clock", CuckooClockBlock::mysterious,
		p -> wooden(p).mapColor(MapColor.TERRACOTTA_YELLOW));

	public static final DeferredBlock<TurntableBlock> TURNTABLE = BLOCKS.registerBlock("turntable", TurntableBlock::new,
		p -> wooden(p).mapColor(MapColor.PODZOL));

	public static final DeferredBlock<WhistleBlock> STEAM_WHISTLE = BLOCKS.registerBlock("steam_whistle", WhistleBlock::new,
		p -> copperMetal(p).mapColor(MapColor.GOLD));

	public static final DeferredBlock<WhistleExtenderBlock> STEAM_WHISTLE_EXTENSION = BLOCKS.registerBlock("steam_whistle_extension", WhistleExtenderBlock::new,
		p -> copperMetal(p).mapColor(MapColor.GOLD).forceSolidOn());

	public static final DeferredBlock<FluidTankBlock> CREATIVE_FLUID_TANK = BLOCKS.registerBlock("creative_fluid_tank", FluidTankBlock::creative,
		p -> copperMetal(p).noOcclusion().mapColor(MapColor.COLOR_PURPLE)
			.isRedstoneConductor((state, level, pos) -> true));
	public static final DeferredBlock<FlapDisplayBlock> DISPLAY_BOARD = BLOCKS.registerBlock("display_board", FlapDisplayBlock::new,
		p -> softMetal(p).mapColor(MapColor.COLOR_GRAY));

	public static final DeferredBlock<PackagerLinkBlock> STOCK_LINK = BLOCKS.registerBlock("stock_link",
		PackagerLinkBlock::new, p -> softMetal(p).mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK));
	public static final DeferredBlock<StockTickerBlock> STOCK_TICKER = BLOCKS.registerBlock("stock_ticker",
		StockTickerBlock::new, p -> softMetal(p).sound(SoundType.GLASS));
	public static final DeferredBlock<com.simibubi.create.content.trains.track.TrackBlock> TRACK = BLOCKS.registerBlock("track",
		com.simibubi.create.content.trains.track.TrackMaterial.ANDESITE::createBlock, p -> stone(p).mapColor(MapColor.METAL)
			.strength(0.8F).sound(SoundType.METAL).noOcclusion().forceSolidOn());
	public static final DeferredBlock<com.simibubi.create.content.trains.track.FakeTrackBlock> FAKE_TRACK =
		BLOCKS.registerBlock("fake_track", com.simibubi.create.content.trains.track.FakeTrackBlock::new,
			p -> p.mapColor(MapColor.METAL).noCollision().noOcclusion().replaceable());
	public static final DeferredBlock<RedstoneRequesterBlock> REDSTONE_REQUESTER = BLOCKS.registerBlock(
		"redstone_requester", RedstoneRequesterBlock::new,
		p -> stone(p).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
	public static final DeferredBlock<DisplayLinkBlock> DISPLAY_LINK = BLOCKS.registerBlock("display_link", DisplayLinkBlock::new,
		p -> softMetal(p).mapColor(MapColor.TERRACOTTA_BROWN));

	public static final DeferredBlock<NixieTubeBlock> ORANGE_NIXIE_TUBE = BLOCKS.registerBlock("nixie_tube",
		p -> new NixieTubeBlock(p, DyeColor.ORANGE), p -> nixieTube(p, DyeColor.ORANGE));

	public static final DeferredBlock<CreativeCrateBlock> CREATIVE_CRATE = BLOCKS.registerBlock("creative_crate", CreativeCrateBlock::new,
		p -> stone(p).mapColor(MapColor.COLOR_PURPLE));

	public static final DeferredBlock<ItemHatchBlock> ITEM_HATCH = BLOCKS.registerBlock("item_hatch", ItemHatchBlock::new,
		p -> softMetal(p).mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK));

	public static final DeferredBlock<SmartChuteBlock> SMART_CHUTE = BLOCKS.registerBlock("smart_chute", SmartChuteBlock::new,
		p -> softMetal(p).mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK).noOcclusion().isSuffocating((state, level, pos) -> false).isRedstoneConductor((state, level, pos) -> false));

	public static final Map<DyeColor, DeferredBlock<NixieTubeBlock>> NIXIE_TUBES = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor colour : DyeColor.values())
			NIXIE_TUBES.put(colour, colour == DyeColor.ORANGE ? ORANGE_NIXIE_TUBE
				: BLOCKS.registerBlock(colour.getSerializedName() + "_nixie_tube", p -> new NixieTubeBlock(p, colour),
					p -> nixieTube(p, colour)));
	}

	private static BlockBehaviour.Properties nixieTube(BlockBehaviour.Properties p, DyeColor colour) {
		return softMetal(p).lightLevel($ -> 5)
			.mapColor(colour)
			.forceSolidOn();
	}

	public static final DeferredBlock<Block> ANDESITE_ALLOY_BLOCK = BLOCKS.registerSimpleBlock("andesite_alloy_block",
		p -> p.mapColor(MapColor.STONE).strength(1.5f, 6f).requiresCorrectToolForDrops());

	public static final DeferredBlock<FrogportBlock> PACKAGE_FROGPORT = BLOCKS.registerBlock("package_frogport",
		FrogportBlock::new,
		p -> softMetal(p).noOcclusion().mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK));
	public static final Map<DyeColor, DeferredBlock<PostboxBlock>> PACKAGE_POSTBOXES = new EnumMap<>(DyeColor.class);
	static {
		for (DyeColor colour : DyeColor.values())
			PACKAGE_POSTBOXES.put(colour, BLOCKS.registerBlock(colour.getSerializedName() + "_postbox",
				p -> new PostboxBlock(p, colour), p -> wooden(p).mapColor(colour.getMapColor())));
	}
	public static void register(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
	}

}
