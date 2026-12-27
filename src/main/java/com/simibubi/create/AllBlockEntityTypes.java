package com.simibubi.create;

import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlockEntity;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlockEntity;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.contraptions.chassis.ChassisBlockEntity;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlockEntity;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.content.decoration.placard.PlacardBlockEntity;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlockEntity;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainDrive.ChainGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.drill.DrillBlockEntity;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;
import com.simibubi.create.content.kinetics.transmission.ClutchBlockEntity;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseExtenderBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseRepeaterBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseTimerBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.table.SchematicTableBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonBlockEntity;
import com.simibubi.create.content.contraptions.pulley.PulleyBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlockEntity;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.content.redstone.link.controller.LecternControllerBlockEntity;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseExtenderBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseRepeaterBlockEntity;
import com.simibubi.create.content.redstone.diodes.PulseTimerBlockEntity;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.content.kinetics.fan.NozzleBlockEntity;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockEntity;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlockEntity;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsBlockEntity;
import com.simibubi.create.content.contraptions.bearing.ClockworkBearingBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.roller.RollerBlockEntity;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyBlockEntity;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactBlockEntity;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveBlockEntity;
import com.simibubi.create.content.fluids.pipes.SmartFluidPipeBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.decoration.placard.PlacardBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity;
import com.simibubi.create.content.equipment.bell.HauntedBellBlockEntity;
import com.simibubi.create.content.equipment.bell.PeculiarBellBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.kinetics.clock.CuckooClockBlockEntity;
import com.simibubi.create.content.kinetics.flywheel.FlywheelBlockEntity;
import com.simibubi.create.content.kinetics.turntable.TurntableBlockEntity;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity;
import com.simibubi.create.content.logistics.itemHatch.ItemHatchBlockEntity;
import com.simibubi.create.content.logistics.chute.SmartChuteBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
public class AllBlockEntityTypes {

	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
		DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Create.ID);

	public static final Supplier<BlockEntityType<SimpleKineticBlockEntity>> SIMPLE_KINETIC =
		BLOCK_ENTITY_TYPES.register("simple_kinetic", () -> new BlockEntityType<>(
			(pos, state) -> new SimpleKineticBlockEntity(AllBlockEntityTypes.SIMPLE_KINETIC.get(), pos, state),
			Set.of(AllBlocks.SHAFT.get(), AllBlocks.COGWHEEL.get(), AllBlocks.LARGE_COGWHEEL.get())));

	public static final Supplier<BlockEntityType<CreativeMotorBlockEntity>> MOTOR =
		BLOCK_ENTITY_TYPES.register("motor", () -> new BlockEntityType<>(
			(pos, state) -> new CreativeMotorBlockEntity(AllBlockEntityTypes.MOTOR.get(), pos, state),
			Set.of(AllBlocks.CREATIVE_MOTOR.get())));

	public static final Supplier<BlockEntityType<GearboxBlockEntity>> GEARBOX =
		BLOCK_ENTITY_TYPES.register("gearbox", () -> new BlockEntityType<>(
			(pos, state) -> new GearboxBlockEntity(AllBlockEntityTypes.GEARBOX.get(), pos, state),
			Set.of(AllBlocks.GEARBOX.get())));

	public static final Supplier<BlockEntityType<WaterWheelBlockEntity>> WATER_WHEEL =
		BLOCK_ENTITY_TYPES.register("water_wheel", () -> new BlockEntityType<>(
			(pos, state) -> new WaterWheelBlockEntity(AllBlockEntityTypes.WATER_WHEEL.get(), pos, state),
			Set.of(AllBlocks.WATER_WHEEL.get())));

	public static final Supplier<BlockEntityType<LargeWaterWheelBlockEntity>> LARGE_WATER_WHEEL =
		BLOCK_ENTITY_TYPES.register("large_water_wheel", () -> new BlockEntityType<>(
			(pos, state) -> new LargeWaterWheelBlockEntity(AllBlockEntityTypes.LARGE_WATER_WHEEL.get(), pos, state),
			Set.of(AllBlocks.LARGE_WATER_WHEEL.get())));
	public static final Supplier<BlockEntityType<GearshiftBlockEntity>> GEARSHIFT =
		BLOCK_ENTITY_TYPES.register("gearshift", () -> new BlockEntityType<>(
			(pos, state) -> new GearshiftBlockEntity(AllBlockEntityTypes.GEARSHIFT.get(), pos, state),
			Set.of(AllBlocks.GEARSHIFT.get())));

	public static final Supplier<BlockEntityType<ClutchBlockEntity>> CLUTCH =
		BLOCK_ENTITY_TYPES.register("clutch", () -> new BlockEntityType<>(
			(pos, state) -> new ClutchBlockEntity(AllBlockEntityTypes.CLUTCH.get(), pos, state),
			Set.of(AllBlocks.CLUTCH.get())));

	public static final Supplier<BlockEntityType<ChainGearshiftBlockEntity>> ADJUSTABLE_CHAIN_GEARSHIFT =
		BLOCK_ENTITY_TYPES.register("adjustable_chain_gearshift", () -> new BlockEntityType<>(
			(pos, state) -> new ChainGearshiftBlockEntity(AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.get(), pos,
				state),
			Set.of(AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT.get())));

	public static final Supplier<BlockEntityType<BeltBlockEntity>> BELT =
		BLOCK_ENTITY_TYPES.register("belt", () -> new BlockEntityType<>(
			(pos, state) -> new BeltBlockEntity(AllBlockEntityTypes.BELT.get(), pos, state),
			Set.of(AllBlocks.BELT.get())));

	public static final Supplier<BlockEntityType<DepotBlockEntity>> DEPOT =
		BLOCK_ENTITY_TYPES.register("depot", () -> new BlockEntityType<>(
			(pos, state) -> new DepotBlockEntity(AllBlockEntityTypes.DEPOT.get(), pos, state),
			Set.of(AllBlocks.DEPOT.get())));
	public static final Supplier<BlockEntityType<EjectorBlockEntity>> WEIGHTED_EJECTOR =
		BLOCK_ENTITY_TYPES.register("weighted_ejector", () -> new BlockEntityType<>(
			(pos, state) -> new EjectorBlockEntity(AllBlockEntityTypes.WEIGHTED_EJECTOR.get(), pos, state),
			Set.of(AllBlocks.WEIGHTED_EJECTOR.get())));

	public static final Supplier<BlockEntityType<BasinBlockEntity>> BASIN =
		BLOCK_ENTITY_TYPES.register("basin", () -> new BlockEntityType<>(
			(pos, state) -> new BasinBlockEntity(AllBlockEntityTypes.BASIN.get(), pos, state),
			Set.of(AllBlocks.BASIN.get())));

	public static final Supplier<BlockEntityType<SpoutBlockEntity>> SPOUT =
		BLOCK_ENTITY_TYPES.register("spout", () -> new BlockEntityType<>(
			(pos, state) -> new SpoutBlockEntity(AllBlockEntityTypes.SPOUT.get(), pos, state),
			Set.of(AllBlocks.SPOUT.get())));

	public static final Supplier<BlockEntityType<SlidingDoorBlockEntity>> SLIDING_DOOR =
		BLOCK_ENTITY_TYPES.register("sliding_door", () -> new BlockEntityType<>(
			(pos, state) -> new SlidingDoorBlockEntity(AllBlockEntityTypes.SLIDING_DOOR.get(), pos, state),
			Set.of(SlidingDoorBlocks.ANDESITE_DOOR.get(), SlidingDoorBlocks.BRASS_DOOR.get(),
				SlidingDoorBlocks.COPPER_DOOR.get(), SlidingDoorBlocks.TRAIN_DOOR.get(),
				SlidingDoorBlocks.FRAMED_GLASS_DOOR.get())));
	public static final Supplier<BlockEntityType<ItemDrainBlockEntity>> ITEM_DRAIN =
		BLOCK_ENTITY_TYPES.register("item_drain", () -> new BlockEntityType<>(
			(pos, state) -> new ItemDrainBlockEntity(AllBlockEntityTypes.ITEM_DRAIN.get(), pos, state),
			Set.of(AllBlocks.ITEM_DRAIN.get())));

	public static final Supplier<BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE =
		BLOCK_ENTITY_TYPES.register("fluid_pipe", () -> new BlockEntityType<>(
			(pos, state) -> new FluidPipeBlockEntity(AllBlockEntityTypes.FLUID_PIPE.get(), pos, state),
			Set.of(AllBlocks.FLUID_PIPE.get())));

	public static final Supplier<BlockEntityType<FluidPipeBlockEntity>> ENCASED_FLUID_PIPE =
		BLOCK_ENTITY_TYPES.register("encased_fluid_pipe", () -> new BlockEntityType<>(
			(pos, state) -> new FluidPipeBlockEntity(AllBlockEntityTypes.ENCASED_FLUID_PIPE.get(), pos, state),
			Set.of(AllBlocks.ENCASED_FLUID_PIPE.get())));

	public static final Supplier<BlockEntityType<StraightPipeBlockEntity>> GLASS_FLUID_PIPE =
		BLOCK_ENTITY_TYPES.register("glass_fluid_pipe", () -> new BlockEntityType<>(
			(pos, state) -> new StraightPipeBlockEntity(AllBlockEntityTypes.GLASS_FLUID_PIPE.get(), pos, state),
			Set.of(AllBlocks.GLASS_FLUID_PIPE.get())));

	public static final Supplier<BlockEntityType<ChainConveyorBlockEntity>> CHAIN_CONVEYOR =
		BLOCK_ENTITY_TYPES.register("chain_conveyor", () -> new BlockEntityType<>(
			(pos, state) -> new ChainConveyorBlockEntity(AllBlockEntityTypes.CHAIN_CONVEYOR.get(), pos, state),
			Set.of(AllBlocks.CHAIN_CONVEYOR.get())));
	public static final Supplier<BlockEntityType<PumpBlockEntity>> MECHANICAL_PUMP =
		BLOCK_ENTITY_TYPES.register("mechanical_pump", () -> new BlockEntityType<>(
			(pos, state) -> new PumpBlockEntity(AllBlockEntityTypes.MECHANICAL_PUMP.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_PUMP.get())));

	public static final Supplier<BlockEntityType<FluidValveBlockEntity>> FLUID_VALVE =
		BLOCK_ENTITY_TYPES.register("fluid_valve", () -> new BlockEntityType<>(
			(pos, state) -> new FluidValveBlockEntity(AllBlockEntityTypes.FLUID_VALVE.get(), pos, state),
			Set.of(AllBlocks.FLUID_VALVE.get())));
	public static final Supplier<BlockEntityType<SmartFluidPipeBlockEntity>> SMART_FLUID_PIPE =
		BLOCK_ENTITY_TYPES.register("smart_fluid_pipe", () -> new BlockEntityType<>(
			(pos, state) -> new SmartFluidPipeBlockEntity(AllBlockEntityTypes.SMART_FLUID_PIPE.get(), pos, state),
			Set.of(AllBlocks.SMART_FLUID_PIPE.get())));
	public static final Supplier<BlockEntityType<HosePulleyBlockEntity>> HOSE_PULLEY =
		BLOCK_ENTITY_TYPES.register("hose_pulley", () -> new BlockEntityType<>(
			(pos, state) -> new HosePulleyBlockEntity(AllBlockEntityTypes.HOSE_PULLEY.get(), pos, state),
			Set.of(AllBlocks.HOSE_PULLEY.get())));

	public static final Supplier<BlockEntityType<FluidTankBlockEntity>> FLUID_TANK =
		BLOCK_ENTITY_TYPES.register("fluid_tank", () -> new BlockEntityType<>(
			(pos, state) -> new FluidTankBlockEntity(AllBlockEntityTypes.FLUID_TANK.get(), pos, state),
			Set.of(AllBlocks.FLUID_TANK.get())));

	public static final Supplier<BlockEntityType<FunnelBlockEntity>> FUNNEL =
		BLOCK_ENTITY_TYPES.register("funnel", () -> new BlockEntityType<>(
			(pos, state) -> new FunnelBlockEntity(AllBlockEntityTypes.FUNNEL.get(), pos, state),
			Set.of(
				AllBlocks.ANDESITE_FUNNEL.get(), AllBlocks.ANDESITE_BELT_FUNNEL.get(),
				AllBlocks.BRASS_FUNNEL.get(), AllBlocks.BRASS_BELT_FUNNEL.get()
			)));

	public static final Supplier<BlockEntityType<BeltTunnelBlockEntity>> ANDESITE_TUNNEL =
		BLOCK_ENTITY_TYPES.register("andesite_tunnel", () -> new BlockEntityType<>(
			(pos, state) -> new BeltTunnelBlockEntity(AllBlockEntityTypes.ANDESITE_TUNNEL.get(), pos, state),
			Set.of(AllBlocks.ANDESITE_TUNNEL.get())));

	public static final Supplier<BlockEntityType<BrassTunnelBlockEntity>> BRASS_TUNNEL =
		BLOCK_ENTITY_TYPES.register("brass_tunnel", () -> new BlockEntityType<>(
			(pos, state) -> new BrassTunnelBlockEntity(AllBlockEntityTypes.BRASS_TUNNEL.get(), pos, state),
			Set.of(AllBlocks.BRASS_TUNNEL.get())));
	public static final Supplier<BlockEntityType<ItemVaultBlockEntity>> ITEM_VAULT =
		BLOCK_ENTITY_TYPES.register("item_vault", () -> new BlockEntityType<>(
			(pos, state) -> new ItemVaultBlockEntity(AllBlockEntityTypes.ITEM_VAULT.get(), pos, state),
			Set.of(AllBlocks.ITEM_VAULT.get())));

	public static final Supplier<BlockEntityType<SteamEngineBlockEntity>> STEAM_ENGINE =
		BLOCK_ENTITY_TYPES.register("steam_engine", () -> new BlockEntityType<>(
			(pos, state) -> new SteamEngineBlockEntity(AllBlockEntityTypes.STEAM_ENGINE.get(), pos, state),
			Set.of(AllBlocks.STEAM_ENGINE.get())));

	public static final Supplier<BlockEntityType<PoweredShaftBlockEntity>> POWERED_SHAFT =
		BLOCK_ENTITY_TYPES.register("powered_shaft", () -> new BlockEntityType<>(
			(pos, state) -> new PoweredShaftBlockEntity(AllBlockEntityTypes.POWERED_SHAFT.get(), pos, state),
			Set.of(AllBlocks.POWERED_SHAFT.get())));

	public static final Supplier<BlockEntityType<RedstoneLinkBlockEntity>> REDSTONE_LINK =
		BLOCK_ENTITY_TYPES.register("redstone_link", () -> new BlockEntityType<>(
			(pos, state) -> new RedstoneLinkBlockEntity(AllBlockEntityTypes.REDSTONE_LINK.get(), pos, state),
			Set.of(AllBlocks.REDSTONE_LINK.get())));
	public static final Supplier<BlockEntityType<LecternControllerBlockEntity>> LECTERN_CONTROLLER =
		BLOCK_ENTITY_TYPES.register("lectern_controller", () -> new BlockEntityType<>(
			(pos, state) -> new LecternControllerBlockEntity(AllBlockEntityTypes.LECTERN_CONTROLLER.get(), pos, state),
			Set.of(AllBlocks.LECTERN_CONTROLLER.get())));
	public static final Supplier<BlockEntityType<AnalogLeverBlockEntity>> ANALOG_LEVER =
		BLOCK_ENTITY_TYPES.register("analog_lever", () -> new BlockEntityType<>(
			(pos, state) -> new AnalogLeverBlockEntity(AllBlockEntityTypes.ANALOG_LEVER.get(), pos, state),
			Set.of(AllBlocks.ANALOG_LEVER.get())));
	public static final Supplier<BlockEntityType<PulseExtenderBlockEntity>> PULSE_EXTENDER =
		BLOCK_ENTITY_TYPES.register("pulse_extender", () -> new BlockEntityType<>(
			(pos, state) -> new PulseExtenderBlockEntity(AllBlockEntityTypes.PULSE_EXTENDER.get(), pos, state),
			Set.of(AllBlocks.PULSE_EXTENDER.get())));
	public static final Supplier<BlockEntityType<PulseRepeaterBlockEntity>> PULSE_REPEATER =
		BLOCK_ENTITY_TYPES.register("pulse_repeater", () -> new BlockEntityType<>(
			(pos, state) -> new PulseRepeaterBlockEntity(AllBlockEntityTypes.PULSE_REPEATER.get(), pos, state),
			Set.of(AllBlocks.PULSE_REPEATER.get())));
	public static final Supplier<BlockEntityType<PulseTimerBlockEntity>> PULSE_TIMER =
		BLOCK_ENTITY_TYPES.register("pulse_timer", () -> new BlockEntityType<>(
			(pos, state) -> new PulseTimerBlockEntity(AllBlockEntityTypes.PULSE_TIMER.get(), pos, state),
			Set.of(AllBlocks.PULSE_TIMER.get())));
	public static final Supplier<BlockEntityType<SignalBlockEntity>> TRACK_SIGNAL =
		BLOCK_ENTITY_TYPES.register("track_signal", () -> new BlockEntityType<>(
			(pos, state) -> new SignalBlockEntity(AllBlockEntityTypes.TRACK_SIGNAL.get(), pos, state),
			Set.of(AllBlocks.TRACK_SIGNAL.get())));
	public static final Supplier<BlockEntityType<TrackObserverBlockEntity>> TRACK_OBSERVER =
		BLOCK_ENTITY_TYPES.register("track_observer", () -> new BlockEntityType<>(
			(pos, state) -> new TrackObserverBlockEntity(AllBlockEntityTypes.TRACK_OBSERVER.get(), pos, state),
			Set.of(AllBlocks.TRACK_OBSERVER.get())));
	public static final Supplier<BlockEntityType<SmartObserverBlockEntity>> SMART_OBSERVER =
		BLOCK_ENTITY_TYPES.register("content_observer", () -> new BlockEntityType<>(
			(pos, state) -> new SmartObserverBlockEntity(AllBlockEntityTypes.SMART_OBSERVER.get(), pos, state),
			Set.of(AllBlocks.SMART_OBSERVER.get())));
	public static final Supplier<BlockEntityType<FactoryPanelBlockEntity>> FACTORY_PANEL =
		BLOCK_ENTITY_TYPES.register("factory_panel", () -> new BlockEntityType<>(
			(pos, state) -> new FactoryPanelBlockEntity(AllBlockEntityTypes.FACTORY_PANEL.get(), pos, state),
			Set.of(AllBlocks.FACTORY_GAUGE.get())));
	public static final Supplier<BlockEntityType<ThresholdSwitchBlockEntity>> THRESHOLD_SWITCH =
		BLOCK_ENTITY_TYPES.register("stockpile_switch", () -> new BlockEntityType<>(
			(pos, state) -> new ThresholdSwitchBlockEntity(AllBlockEntityTypes.THRESHOLD_SWITCH.get(), pos, state),
			Set.of(AllBlocks.THRESHOLD_SWITCH.get())));
	public static final Supplier<BlockEntityType<FrogportBlockEntity>> PACKAGE_FROGPORT =
		BLOCK_ENTITY_TYPES.register("package_frogport", () -> new BlockEntityType<>(
			(pos, state) -> new FrogportBlockEntity(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), pos, state),
			Set.of(AllBlocks.PACKAGE_FROGPORT.get())));
	public static final Supplier<BlockEntityType<PostboxBlockEntity>> PACKAGE_POSTBOX =
		BLOCK_ENTITY_TYPES.register("package_postbox", () -> new BlockEntityType<>(
			(pos, state) -> new PostboxBlockEntity(AllBlockEntityTypes.PACKAGE_POSTBOX.get(), pos, state),
			AllBlocks.PACKAGE_POSTBOXES.values().stream().map(Supplier::get).collect(java.util.stream.Collectors.toSet())));
	public static final Supplier<BlockEntityType<TableClothBlockEntity>> TABLE_CLOTH =
		BLOCK_ENTITY_TYPES.register("table_cloth", () -> new BlockEntityType<>(
			(pos, state) -> new TableClothBlockEntity(AllBlockEntityTypes.TABLE_CLOTH.get(), pos, state),
			AllBlocks.allTableCloths().stream().map(Supplier::get).collect(java.util.stream.Collectors.toSet())));
	public static final Supplier<BlockEntityType<ToolboxBlockEntity>> TOOLBOX =
		BLOCK_ENTITY_TYPES.register("toolbox", () -> new BlockEntityType<>(
			(pos, state) -> new ToolboxBlockEntity(AllBlockEntityTypes.TOOLBOX.get(), pos, state),
			AllBlocks.TOOLBOXES.values()
				.stream()
				.map(Supplier::get)
				.collect(java.util.stream.Collectors.toSet())));

	public static final Supplier<BlockEntityType<ChuteBlockEntity>> CHUTE =
		BLOCK_ENTITY_TYPES.register("chute", () -> new BlockEntityType<>(
			(pos, state) -> new ChuteBlockEntity(AllBlockEntityTypes.CHUTE.get(), pos, state),
			Set.of(AllBlocks.CHUTE.get())));

	public static final Supplier<BlockEntityType<com.simibubi.create.content.logistics.packager.PackagerBlockEntity>> PACKAGER =
		BLOCK_ENTITY_TYPES.register("packager", () -> new BlockEntityType<>(
			(pos, state) -> new com.simibubi.create.content.logistics.packager.PackagerBlockEntity(AllBlockEntityTypes.PACKAGER.get(), pos, state),
			Set.of(AllBlocks.PACKAGER.get())));
	public static final Supplier<BlockEntityType<com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity>> REPACKAGER =
		BLOCK_ENTITY_TYPES.register("repackager", () -> new BlockEntityType<>(
			(pos, state) -> new com.simibubi.create.content.logistics.packager.repackager.RepackagerBlockEntity(AllBlockEntityTypes.REPACKAGER.get(), pos, state),
			Set.of(AllBlocks.REPACKAGER.get())));

	public static final Supplier<BlockEntityType<BlazeBurnerBlockEntity>> HEATER =
		BLOCK_ENTITY_TYPES.register("blaze_heater", () -> new BlockEntityType<>(
			(pos, state) -> new BlazeBurnerBlockEntity(AllBlockEntityTypes.HEATER.get(), pos, state),
			Set.of(AllBlocks.BLAZE_BURNER.get())));

	public static final Supplier<BlockEntityType<MechanicalMixerBlockEntity>> MECHANICAL_MIXER =
		BLOCK_ENTITY_TYPES.register("mechanical_mixer", () -> new BlockEntityType<>(
			(pos, state) -> new MechanicalMixerBlockEntity(AllBlockEntityTypes.MECHANICAL_MIXER.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_MIXER.get())));

	public static final Supplier<BlockEntityType<MechanicalPressBlockEntity>> MECHANICAL_PRESS =
		BLOCK_ENTITY_TYPES.register("mechanical_press", () -> new BlockEntityType<>(
			(pos, state) -> new MechanicalPressBlockEntity(AllBlockEntityTypes.MECHANICAL_PRESS.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_PRESS.get())));

	public static final Supplier<BlockEntityType<SawBlockEntity>> SAW =
		BLOCK_ENTITY_TYPES.register("saw", () -> new BlockEntityType<>(
			(pos, state) -> new SawBlockEntity(AllBlockEntityTypes.SAW.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_SAW.get())));

	public static final Supplier<BlockEntityType<DeployerBlockEntity>> DEPLOYER =
		BLOCK_ENTITY_TYPES.register("deployer", () -> new BlockEntityType<>(
			(pos, state) -> new DeployerBlockEntity(AllBlockEntityTypes.DEPLOYER.get(), pos, state),
			Set.of(AllBlocks.DEPLOYER.get())));

	public static final Supplier<BlockEntityType<ArmBlockEntity>> MECHANICAL_ARM =
		BLOCK_ENTITY_TYPES.register("mechanical_arm", () -> new BlockEntityType<>(
			(pos, state) -> new ArmBlockEntity(AllBlockEntityTypes.MECHANICAL_ARM.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_ARM.get())));

	public static final Supplier<BlockEntityType<SpeedGaugeBlockEntity>> SPEEDOMETER =
		BLOCK_ENTITY_TYPES.register("speedometer", () -> new BlockEntityType<>(
			(pos, state) -> new SpeedGaugeBlockEntity(AllBlockEntityTypes.SPEEDOMETER.get(), pos, state),
			Set.of(AllBlocks.SPEEDOMETER.get())));

	public static final Supplier<BlockEntityType<StressGaugeBlockEntity>> STRESSOMETER =
		BLOCK_ENTITY_TYPES.register("stressometer", () -> new BlockEntityType<>(
			(pos, state) -> new StressGaugeBlockEntity(AllBlockEntityTypes.STRESSOMETER.get(), pos, state),
			Set.of(AllBlocks.STRESSOMETER.get())));

	public static final Supplier<BlockEntityType<MillstoneBlockEntity>> MILLSTONE =
		BLOCK_ENTITY_TYPES.register("millstone", () -> new BlockEntityType<>(
			(pos, state) -> new MillstoneBlockEntity(AllBlockEntityTypes.MILLSTONE.get(), pos, state),
			Set.of(AllBlocks.MILLSTONE.get())));

	public static final Supplier<BlockEntityType<CrushingWheelBlockEntity>> CRUSHING_WHEEL =
		BLOCK_ENTITY_TYPES.register("crushing_wheel", () -> new BlockEntityType<>(
			(pos, state) -> new CrushingWheelBlockEntity(AllBlockEntityTypes.CRUSHING_WHEEL.get(), pos, state),
			Set.of(AllBlocks.CRUSHING_WHEEL.get())));

	public static final Supplier<BlockEntityType<CrushingWheelControllerBlockEntity>> CRUSHING_WHEEL_CONTROLLER =
		BLOCK_ENTITY_TYPES.register("crushing_wheel_controller", () -> new BlockEntityType<>(
			(pos, state) -> new CrushingWheelControllerBlockEntity(
				AllBlockEntityTypes.CRUSHING_WHEEL_CONTROLLER.get(), pos, state),
			Set.of(AllBlocks.CRUSHING_WHEEL_CONTROLLER.get())));

	public static final Supplier<BlockEntityType<SimpleKineticBlockEntity>> ENCASED_SHAFT =
		BLOCK_ENTITY_TYPES.register("encased_shaft", () -> new BlockEntityType<>(
			(pos, state) -> new SimpleKineticBlockEntity(AllBlockEntityTypes.ENCASED_SHAFT.get(), pos, state),
			Set.of(AllBlocks.METAL_GIRDER_ENCASED_SHAFT.get(), AllBlocks.ANDESITE_ENCASED_SHAFT.get(),
				AllBlocks.BRASS_ENCASED_SHAFT.get(), AllBlocks.ENCASED_CHAIN_DRIVE.get())));

	public static final Supplier<BlockEntityType<SimpleKineticBlockEntity>> ENCASED_COGWHEEL =
		BLOCK_ENTITY_TYPES.register("encased_cogwheel", () -> new BlockEntityType<>(
			(pos, state) -> new SimpleKineticBlockEntity(AllBlockEntityTypes.ENCASED_COGWHEEL.get(), pos, state),
			Set.of(AllBlocks.ANDESITE_ENCASED_COGWHEEL.get(),
				AllBlocks.BRASS_ENCASED_COGWHEEL.get())));

	public static final Supplier<BlockEntityType<SimpleKineticBlockEntity>> ENCASED_LARGE_COGWHEEL =
		BLOCK_ENTITY_TYPES.register("encased_large_cogwheel", () -> new BlockEntityType<>(
			(pos, state) -> new SimpleKineticBlockEntity(AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL.get(), pos, state),
			Set.of(AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get(),
				AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get())));

	public static final Supplier<BlockEntityType<EncasedFanBlockEntity>> ENCASED_FAN =
		BLOCK_ENTITY_TYPES.register("encased_fan", () -> new BlockEntityType<>(
			(pos, state) -> new EncasedFanBlockEntity(AllBlockEntityTypes.ENCASED_FAN.get(), pos, state),
			Set.of(AllBlocks.ENCASED_FAN.get())));


	public static final Supplier<BlockEntityType<NozzleBlockEntity>> NOZZLE =
		BLOCK_ENTITY_TYPES.register("nozzle", () -> new BlockEntityType<>(
			(pos, state) -> new NozzleBlockEntity(AllBlockEntityTypes.NOZZLE.get(), pos, state),
			Set.of(AllBlocks.NOZZLE.get())));

	public static final Supplier<BlockEntityType<DrillBlockEntity>> DRILL =
		BLOCK_ENTITY_TYPES.register("drill", () -> new BlockEntityType<>(
			(pos, state) -> new DrillBlockEntity(AllBlockEntityTypes.DRILL.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_DRILL.get())));

	public static final Supplier<BlockEntityType<HandCrankBlockEntity>> HAND_CRANK =
		BLOCK_ENTITY_TYPES.register("hand_crank", () -> new BlockEntityType<>(
			(pos, state) -> new HandCrankBlockEntity(AllBlockEntityTypes.HAND_CRANK.get(), pos, state),
			Set.of(AllBlocks.HAND_CRANK.get())));

	public static final Supplier<BlockEntityType<SpeedControllerBlockEntity>> ROTATION_SPEED_CONTROLLER =
		BLOCK_ENTITY_TYPES.register("rotation_speed_controller", () -> new BlockEntityType<>(
			(pos, state) -> new SpeedControllerBlockEntity(AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(), pos, state),
			Set.of(AllBlocks.ROTATION_SPEED_CONTROLLER.get())));

	public static final Supplier<BlockEntityType<SequencedGearshiftBlockEntity>> SEQUENCED_GEARSHIFT =
		BLOCK_ENTITY_TYPES.register("sequenced_gearshift", () -> new BlockEntityType<>(
			(pos, state) -> new SequencedGearshiftBlockEntity(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), pos, state),
			Set.of(AllBlocks.SEQUENCED_GEARSHIFT.get())));

	public static final Supplier<BlockEntityType<ValveHandleBlockEntity>> VALVE_HANDLE =
		BLOCK_ENTITY_TYPES.register("valve_handle", () -> new BlockEntityType<>(
			(pos, state) -> new ValveHandleBlockEntity(AllBlockEntityTypes.VALVE_HANDLE.get(), pos, state),
			validValveHandles()));

	public static final Supplier<BlockEntityType<ChassisBlockEntity>> CHASSIS =
		BLOCK_ENTITY_TYPES.register("chassis", () -> new BlockEntityType<>(
			(pos, state) -> new ChassisBlockEntity(AllBlockEntityTypes.CHASSIS.get(), pos, state),
			Set.of(AllBlocks.RADIAL_CHASSIS.get(), AllBlocks.LINEAR_CHASSIS.get(), AllBlocks.SECONDARY_LINEAR_CHASSIS.get())));

	public static final Supplier<BlockEntityType<BacktankBlockEntity>> BACKTANK =
		BLOCK_ENTITY_TYPES.register("backtank", () -> new BlockEntityType<>(
			(pos, state) -> new BacktankBlockEntity(AllBlockEntityTypes.BACKTANK.get(), pos, state),
			Set.of(AllBlocks.COPPER_BACKTANK.get(), AllBlocks.NETHERITE_BACKTANK.get())));
	public static final Supplier<BlockEntityType<StickerBlockEntity>> STICKER =
		BLOCK_ENTITY_TYPES.register("sticker", () -> new BlockEntityType<>(
			(pos, state) -> new StickerBlockEntity(AllBlockEntityTypes.STICKER.get(), pos, state),
			Set.of(AllBlocks.STICKER.get())));
	public static final Supplier<BlockEntityType<ContraptionControlsBlockEntity>> CONTRAPTION_CONTROLS =
		BLOCK_ENTITY_TYPES.register("contraption_controls", () -> new BlockEntityType<>(
			(pos, state) -> new ContraptionControlsBlockEntity(AllBlockEntityTypes.CONTRAPTION_CONTROLS.get(), pos, state),
			Set.of(AllBlocks.CONTRAPTION_CONTROLS.get())));
	public static final Supplier<BlockEntityType<GantryShaftBlockEntity>> GANTRY_SHAFT =
		BLOCK_ENTITY_TYPES.register("gantry_shaft", () -> new BlockEntityType<>(
			(pos, state) -> new GantryShaftBlockEntity(AllBlockEntityTypes.GANTRY_SHAFT.get(), pos, state),
			Set.of(AllBlocks.GANTRY_SHAFT.get())));
	public static final Supplier<BlockEntityType<GantryCarriageBlockEntity>> GANTRY_PINION =
		BLOCK_ENTITY_TYPES.register("gantry_pinion", () -> new BlockEntityType<>(
			(pos, state) -> new GantryCarriageBlockEntity(AllBlockEntityTypes.GANTRY_PINION.get(), pos, state),
			Set.of(AllBlocks.GANTRY_CARRIAGE.get())));
	public static final Supplier<BlockEntityType<RollerBlockEntity>> MECHANICAL_ROLLER =
		BLOCK_ENTITY_TYPES.register("mechanical_roller", () -> new BlockEntityType<>(
			(pos, state) -> new RollerBlockEntity(AllBlockEntityTypes.MECHANICAL_ROLLER.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_ROLLER.get())));
	public static final Supplier<BlockEntityType<PortableItemInterfaceBlockEntity>> PORTABLE_STORAGE_INTERFACE =
		BLOCK_ENTITY_TYPES.register("portable_storage_interface", () -> new BlockEntityType<>(
			(pos, state) -> new PortableItemInterfaceBlockEntity(AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(), pos, state),
			Set.of(AllBlocks.PORTABLE_STORAGE_INTERFACE.get())));
	public static final Supplier<BlockEntityType<PortableFluidInterfaceBlockEntity>> PORTABLE_FLUID_INTERFACE =
		BLOCK_ENTITY_TYPES.register("portable_fluid_interface", () -> new BlockEntityType<>(
			(pos, state) -> new PortableFluidInterfaceBlockEntity(AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(), pos, state),
			Set.of(AllBlocks.PORTABLE_FLUID_INTERFACE.get())));
	public static final Supplier<BlockEntityType<HarvesterBlockEntity>> HARVESTER =
		BLOCK_ENTITY_TYPES.register("harvester", () -> new BlockEntityType<>(
			(pos, state) -> new HarvesterBlockEntity(AllBlockEntityTypes.HARVESTER.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_HARVESTER.get())));
	public static final Supplier<BlockEntityType<CartAssemblerBlockEntity>> CART_ASSEMBLER =
		BLOCK_ENTITY_TYPES.register("cart_assembler", () -> new BlockEntityType<>(
			(pos, state) -> new CartAssemblerBlockEntity(AllBlockEntityTypes.CART_ASSEMBLER.get(), pos, state),
			Set.of(AllBlocks.CART_ASSEMBLER.get())));
	public static final Supplier<BlockEntityType<MechanicalBearingBlockEntity>> MECHANICAL_BEARING =
		BLOCK_ENTITY_TYPES.register("mechanical_bearing", () -> new BlockEntityType<>(
			(pos, state) -> new MechanicalBearingBlockEntity(AllBlockEntityTypes.MECHANICAL_BEARING.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_BEARING.get())));

	public static final Supplier<BlockEntityType<ClockworkBearingBlockEntity>> CLOCKWORK_BEARING =
		BLOCK_ENTITY_TYPES.register("clockwork_bearing", () -> new BlockEntityType<>(
			(pos, state) -> new ClockworkBearingBlockEntity(AllBlockEntityTypes.CLOCKWORK_BEARING.get(), pos, state),
			Set.of(AllBlocks.CLOCKWORK_BEARING.get())));
	public static final Supplier<BlockEntityType<WindmillBearingBlockEntity>> WINDMILL_BEARING =
		BLOCK_ENTITY_TYPES.register("windmill_bearing", () -> new BlockEntityType<>(
			(pos, state) -> new WindmillBearingBlockEntity(AllBlockEntityTypes.WINDMILL_BEARING.get(), pos, state),
			Set.of(AllBlocks.WINDMILL_BEARING.get())));

	public static final Supplier<BlockEntityType<MechanicalPistonBlockEntity>> MECHANICAL_PISTON =
		BLOCK_ENTITY_TYPES.register("mechanical_piston", () -> new BlockEntityType<>(
			(pos, state) -> new MechanicalPistonBlockEntity(AllBlockEntityTypes.MECHANICAL_PISTON.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_PISTON.get(), AllBlocks.STICKY_MECHANICAL_PISTON.get())));

	public static final Supplier<BlockEntityType<PulleyBlockEntity>> ROPE_PULLEY =
		BLOCK_ENTITY_TYPES.register("rope_pulley", () -> new BlockEntityType<>(
			(pos, state) -> new PulleyBlockEntity(AllBlockEntityTypes.ROPE_PULLEY.get(), pos, state),
			Set.of(AllBlocks.ROPE_PULLEY.get())));
	public static final Supplier<BlockEntityType<ElevatorPulleyBlockEntity>> ELEVATOR_PULLEY =
		BLOCK_ENTITY_TYPES.register("elevator_pulley", () -> new BlockEntityType<>(
			(pos, state) -> new ElevatorPulleyBlockEntity(AllBlockEntityTypes.ELEVATOR_PULLEY.get(), pos, state),
			Set.of(AllBlocks.ELEVATOR_PULLEY.get())));
	public static final Supplier<BlockEntityType<StationBlockEntity>> TRACK_STATION =
		BLOCK_ENTITY_TYPES.register("track_station", () -> new BlockEntityType<>(
			(pos, state) -> new StationBlockEntity(AllBlockEntityTypes.TRACK_STATION.get(), pos, state),
			Set.of(AllBlocks.TRACK_STATION.get())));
	public static final Supplier<BlockEntityType<ElevatorContactBlockEntity>> ELEVATOR_CONTACT =
		BLOCK_ENTITY_TYPES.register("elevator_contact", () -> new BlockEntityType<>(
			(pos, state) -> new ElevatorContactBlockEntity(AllBlockEntityTypes.ELEVATOR_CONTACT.get(), pos, state),
			Set.of(AllBlocks.ELEVATOR_CONTACT.get())));

	public static final Supplier<BlockEntityType<PlacardBlockEntity>> PLACARD =
		BLOCK_ENTITY_TYPES.register("placard", () -> new BlockEntityType<>(
			(pos, state) -> new PlacardBlockEntity(AllBlockEntityTypes.PLACARD.get(), pos, state),
			Set.of(AllBlocks.PLACARD.get())));

	public static final Supplier<BlockEntityType<ClipboardBlockEntity>> CLIPBOARD =
		BLOCK_ENTITY_TYPES.register("clipboard", () -> new BlockEntityType<>(
			(pos, state) -> new ClipboardBlockEntity(AllBlockEntityTypes.CLIPBOARD.get(), pos, state),
			Set.of(AllBlocks.CLIPBOARD.get())));
	public static final Supplier<BlockEntityType<CopycatBlockEntity>> COPYCAT =
		BLOCK_ENTITY_TYPES.register("copycat", () -> new BlockEntityType<>(
			(pos, state) -> new CopycatBlockEntity(AllBlockEntityTypes.COPYCAT.get(), pos, state),
			Set.of(AllBlocks.COPYCAT_PANEL.get(), AllBlocks.COPYCAT_STEP.get())));
	public static final Supplier<BlockEntityType<SchematicTableBlockEntity>> SCHEMATIC_TABLE =
		BLOCK_ENTITY_TYPES.register("schematic_table", () -> new BlockEntityType<>(
			(pos, state) -> new SchematicTableBlockEntity(AllBlockEntityTypes.SCHEMATIC_TABLE.get(), pos, state),
			Set.of(AllBlocks.SCHEMATIC_TABLE.get())));

	public static final Supplier<BlockEntityType<SchematicannonBlockEntity>> SCHEMATICANNON =
		BLOCK_ENTITY_TYPES.register("schematicannon", () -> new BlockEntityType<>(
			(pos, state) -> new SchematicannonBlockEntity(AllBlockEntityTypes.SCHEMATICANNON.get(), pos, state),
			Set.of(AllBlocks.SCHEMATICANNON.get())));

	public static final Supplier<BlockEntityType<DeskBellBlockEntity>> DESK_BELL =
		BLOCK_ENTITY_TYPES.register("desk_bell", () -> new BlockEntityType<>(
			(pos, state) -> new DeskBellBlockEntity(AllBlockEntityTypes.DESK_BELL.get(), pos, state),
			Set.of(AllBlocks.DESK_BELL.get())));

	public static final Supplier<BlockEntityType<HauntedBellBlockEntity>> HAUNTED_BELL =
		BLOCK_ENTITY_TYPES.register("cursed_bell", () -> new BlockEntityType<>(
			(pos, state) -> new HauntedBellBlockEntity(AllBlockEntityTypes.HAUNTED_BELL.get(), pos, state),
			Set.of(AllBlocks.HAUNTED_BELL.get())));

	public static final Supplier<BlockEntityType<PeculiarBellBlockEntity>> PECULIAR_BELL =
		BLOCK_ENTITY_TYPES.register("peculiar_bell", () -> new BlockEntityType<>(
			(pos, state) -> new PeculiarBellBlockEntity(AllBlockEntityTypes.PECULIAR_BELL.get(), pos, state),
			Set.of(AllBlocks.PECULIAR_BELL.get())));
	public static final Supplier<BlockEntityType<MechanicalCrafterBlockEntity>> MECHANICAL_CRAFTER =
		BLOCK_ENTITY_TYPES.register("mechanical_crafter", () -> new BlockEntityType<>(
			(pos, state) -> new MechanicalCrafterBlockEntity(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(), pos, state),
			Set.of(AllBlocks.MECHANICAL_CRAFTER.get())));

	public static final Supplier<BlockEntityType<CuckooClockBlockEntity>> CUCKOO_CLOCK =
		BLOCK_ENTITY_TYPES.register("cuckoo_clock", () -> new BlockEntityType<>(
			(pos, state) -> new CuckooClockBlockEntity(AllBlockEntityTypes.CUCKOO_CLOCK.get(), pos, state),
			Set.of(AllBlocks.CUCKOO_CLOCK.get(), AllBlocks.MYSTERIOUS_CUCKOO_CLOCK.get())));

	public static final Supplier<BlockEntityType<FlywheelBlockEntity>> FLYWHEEL =
		BLOCK_ENTITY_TYPES.register("flywheel", () -> new BlockEntityType<>(
			(pos, state) -> new FlywheelBlockEntity(AllBlockEntityTypes.FLYWHEEL.get(), pos, state),
			Set.of(AllBlocks.FLYWHEEL.get())));

	public static final Supplier<BlockEntityType<WhistleBlockEntity>> STEAM_WHISTLE =
		BLOCK_ENTITY_TYPES.register("steam_whistle", () -> new BlockEntityType<>(
			(pos, state) -> new WhistleBlockEntity(AllBlockEntityTypes.STEAM_WHISTLE.get(), pos, state),
			Set.of(AllBlocks.STEAM_WHISTLE.get())));

	public static final Supplier<BlockEntityType<TurntableBlockEntity>> TURNTABLE =
		BLOCK_ENTITY_TYPES.register("turntable", () -> new BlockEntityType<>(
			(pos, state) -> new TurntableBlockEntity(AllBlockEntityTypes.TURNTABLE.get(), pos, state),
			Set.of(AllBlocks.TURNTABLE.get())));

	public static final Supplier<BlockEntityType<CreativeFluidTankBlockEntity>> CREATIVE_FLUID_TANK =
		BLOCK_ENTITY_TYPES.register("creative_fluid_tank", () -> new BlockEntityType<>(
			(pos, state) -> new CreativeFluidTankBlockEntity(AllBlockEntityTypes.CREATIVE_FLUID_TANK.get(), pos, state),
			Set.of(AllBlocks.CREATIVE_FLUID_TANK.get())));
	public static final Supplier<BlockEntityType<RedstoneRequesterBlockEntity>> REDSTONE_REQUESTER =
		BLOCK_ENTITY_TYPES.register("redstone_requester", () -> new BlockEntityType<>(
			(pos, state) -> new RedstoneRequesterBlockEntity(AllBlockEntityTypes.REDSTONE_REQUESTER.get(), pos, state),
			Set.of(AllBlocks.REDSTONE_REQUESTER.get())));
	public static final Supplier<BlockEntityType<DisplayLinkBlockEntity>> DISPLAY_LINK =
		BLOCK_ENTITY_TYPES.register("display_link", () -> new BlockEntityType<>(
			(pos, state) -> new DisplayLinkBlockEntity(AllBlockEntityTypes.DISPLAY_LINK.get(), pos, state),
			Set.of(AllBlocks.DISPLAY_LINK.get())));
	public static final Supplier<BlockEntityType<PackagerLinkBlockEntity>> PACKAGER_LINK =
		BLOCK_ENTITY_TYPES.register("packager_link", () -> new BlockEntityType<>(
			(pos, state) -> new PackagerLinkBlockEntity(AllBlockEntityTypes.PACKAGER_LINK.get(), pos, state),
			Set.of(AllBlocks.STOCK_LINK.get())));
	public static final Supplier<BlockEntityType<StockTickerBlockEntity>> STOCK_TICKER =
		BLOCK_ENTITY_TYPES.register("stock_ticker", () -> new BlockEntityType<>(
			(pos, state) -> new StockTickerBlockEntity(AllBlockEntityTypes.STOCK_TICKER.get(), pos, state),
			Set.of(AllBlocks.STOCK_TICKER.get())));

	public static final Supplier<BlockEntityType<com.simibubi.create.content.trains.track.TrackBlockEntity>> TRACK =
		BLOCK_ENTITY_TYPES.register("track", () -> new BlockEntityType<>(
			(pos, state) -> new com.simibubi.create.content.trains.track.TrackBlockEntity(AllBlockEntityTypes.TRACK.get(), pos, state),
			com.simibubi.create.content.trains.track.TrackMaterial.allBlocks().stream().map(b -> (net.minecraft.world.level.block.Block) b.get())
				.collect(java.util.stream.Collectors.toSet())));
	public static final Supplier<BlockEntityType<com.simibubi.create.content.trains.track.FakeTrackBlockEntity>> FAKE_TRACK =
		BLOCK_ENTITY_TYPES.register("fake_track", () -> new BlockEntityType<>(
			(pos, state) -> new com.simibubi.create.content.trains.track.FakeTrackBlockEntity(AllBlockEntityTypes.FAKE_TRACK.get(), pos, state),
			Set.of(AllBlocks.FAKE_TRACK.get())));
	public static final Supplier<BlockEntityType<com.simibubi.create.content.trains.bogey.StandardBogeyBlockEntity>> BOGEY =
		BLOCK_ENTITY_TYPES.register("bogey", () -> new BlockEntityType<>(
			(pos, state) -> new com.simibubi.create.content.trains.bogey.StandardBogeyBlockEntity(AllBlockEntityTypes.BOGEY.get(), pos, state),
			Set.of(AllBlocks.SMALL_BOGEY.get(), AllBlocks.LARGE_BOGEY.get())));
	public static final Supplier<BlockEntityType<FlapDisplayBlockEntity>> FLAP_DISPLAY =
		BLOCK_ENTITY_TYPES.register("flap_display", () -> new BlockEntityType<>(
			(pos, state) -> new FlapDisplayBlockEntity(AllBlockEntityTypes.FLAP_DISPLAY.get(), pos, state),
			Set.of(AllBlocks.DISPLAY_BOARD.get())));

	public static final Supplier<BlockEntityType<NixieTubeBlockEntity>> NIXIE_TUBE =
		BLOCK_ENTITY_TYPES.register("nixie_tube", () -> new BlockEntityType<>(
			(pos, state) -> new NixieTubeBlockEntity(AllBlockEntityTypes.NIXIE_TUBE.get(), pos, state),
			AllBlocks.NIXIE_TUBES.values()
				.stream()
				.map(Supplier::get)
				.collect(Collectors.toSet())));

	public static final Supplier<BlockEntityType<CreativeCrateBlockEntity>> CREATIVE_CRATE =
		BLOCK_ENTITY_TYPES.register("creative_crate", () -> new BlockEntityType<>(
			(pos, state) -> new CreativeCrateBlockEntity(AllBlockEntityTypes.CREATIVE_CRATE.get(), pos, state),
			Set.of(AllBlocks.CREATIVE_CRATE.get())));

	public static final Supplier<BlockEntityType<ItemHatchBlockEntity>> ITEM_HATCH =
		BLOCK_ENTITY_TYPES.register("item_hatch", () -> new BlockEntityType<>(
			(pos, state) -> new ItemHatchBlockEntity(AllBlockEntityTypes.ITEM_HATCH.get(), pos, state),
			Set.of(AllBlocks.ITEM_HATCH.get())));

	public static final Supplier<BlockEntityType<SmartChuteBlockEntity>> SMART_CHUTE =
		BLOCK_ENTITY_TYPES.register("smart_chute", () -> new BlockEntityType<>(
			(pos, state) -> new SmartChuteBlockEntity(AllBlockEntityTypes.SMART_CHUTE.get(), pos, state),
			Set.of(AllBlocks.SMART_CHUTE.get())));

	private static Set<Block> validValveHandles() {
		Set<Block> blocks = new HashSet<>();
		blocks.add(AllBlocks.COPPER_VALVE_HANDLE.get());
		AllBlocks.DYED_VALVE_HANDLES.values()
			.forEach(b -> blocks.add(b.get()));
		return blocks;
	}

	public static void register(IEventBus modEventBus) {
		BLOCK_ENTITY_TYPES.register(modEventBus);
	}

}
