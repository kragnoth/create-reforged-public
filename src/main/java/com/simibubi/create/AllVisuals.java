package com.simibubi.create;

import com.simibubi.create.content.equipment.toolbox.ToolBoxVisual;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.Predicate;

import com.simibubi.create.content.contraptions.actors.harvester.HarvesterVisual;
import com.simibubi.create.content.contraptions.actors.psi.PSIVisual;
import com.simibubi.create.content.contraptions.actors.roller.RollerVisual;
import com.simibubi.create.content.contraptions.bearing.BearingVisual;
import com.simibubi.create.content.contraptions.chassis.StickerVisual;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyVisual;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageVisual;
import com.simibubi.create.content.contraptions.pulley.RopePulleyVisual;
import com.simibubi.create.content.equipment.armor.BacktankVisual;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyVisual;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveVisual;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.kinetics.base.RotatingVisual;
import com.simibubi.create.content.kinetics.belt.BeltVisual;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.simibubi.create.content.kinetics.crank.HandCrankVisual;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import com.simibubi.create.content.kinetics.flywheel.FlywheelVisual;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.fan.FanVisual;
import com.simibubi.create.content.kinetics.gauge.GaugeVisual;
import com.simibubi.create.content.kinetics.gearbox.GearboxVisual;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmVisual;
import com.simibubi.create.content.kinetics.mixer.MixerVisual;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.press.PressVisual;
import com.simibubi.create.content.kinetics.saw.SawVisual;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.content.kinetics.simpleRelays.LargeCogVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerVisual;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineVisual;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelVisual;
import com.simibubi.create.content.logistics.depot.EjectorVisual;
import com.simibubi.create.content.logistics.funnel.FunnelVisual;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelVisual;
import com.simibubi.create.content.processing.burner.BlazeBurnerVisual;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverVisual;
import com.simibubi.create.content.redstone.diodes.BrassDiodeVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import com.simibubi.create.content.kinetics.clock.CuckooClockBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
public final class AllVisuals {

	public static final Predicate<BlockEntity> RENDERER_TOO = be -> false;

	private AllVisuals() {}

	public static void register() {
		visual(AllBlockEntityTypes.SIMPLE_KINETIC.get(), (context, be, partialTick) -> {
			if (ICogWheel.isLargeCog(be.getBlockState()))
				return new LargeCogVisual(context, be, partialTick);
			return RotatingVisual.onAxis(context, be, partialTick,
				ICogWheel.isSmallCog(be.getBlockState()) ? AllPartialModels.COGWHEEL : AllPartialModels.SHAFT);
		});

		visual(AllBlockEntityTypes.FLAP_DISPLAY.get(), RotatingVisual.directional(AllPartialModels.SHAFTLESS_COGWHEEL,
			s -> Direction.get(AxisDirection.POSITIVE, s.getValue(BlockStateProperties.HORIZONTAL_FACING)
				.getAxis())), RENDERER_TOO);
		visual(AllBlockEntityTypes.ENCASED_SHAFT.get(), RotatingVisual.shaftOnly());
		visual(AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.get(), RotatingVisual.shaftOnly());
		visual(AllBlockEntityTypes.POWERED_SHAFT.get(), RotatingVisual.axis(AllPartialModels.POWERED_SHAFT));
		visual(AllBlockEntityTypes.ENCASED_COGWHEEL.get(), EncasedCogVisual::small);
		visual(AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL.get(), EncasedCogVisual::large);
		visual(AllBlockEntityTypes.GEARBOX.get(), GearboxVisual::new);
		visual(AllBlockEntityTypes.GEARSHIFT.get(), SplitShaftVisual::new);
		visual(AllBlockEntityTypes.CLUTCH.get(), SplitShaftVisual::new);
		visual(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), SplitShaftVisual::new);
		visual(AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(), SpeedControllerVisual::new);
		visual(AllBlockEntityTypes.GANTRY_SHAFT.get(), RotatingVisual.blockState());
		visual(AllBlockEntityTypes.CHAIN_CONVEYOR.get(), ChainConveyorVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FrogportVisual::new, RENDERER_TOO);

		visual(AllBlockEntityTypes.MOTOR.get(),
			RotatingVisual.facing(AllPartialModels.SHAFT_HALF, state -> state.getValue(CreativeMotorBlock.FACING)));
		visual(AllBlockEntityTypes.HAND_CRANK.get(), HandCrankVisual::new);
		visual(AllBlockEntityTypes.VALVE_HANDLE.get(), HandCrankVisual::new);
		visual(AllBlockEntityTypes.WATER_WHEEL.get(), WaterWheelVisual::standard);
		visual(AllBlockEntityTypes.LARGE_WATER_WHEEL.get(), WaterWheelVisual::large);
		visual(AllBlockEntityTypes.STEAM_ENGINE.get(), SteamEngineVisual::new);
		visual(AllBlockEntityTypes.SPEEDOMETER.get(), GaugeVisual::new);
		visual(AllBlockEntityTypes.STRESSOMETER.get(), GaugeVisual::new);

		visual(AllBlockEntityTypes.MILLSTONE.get(), RotatingVisual.axis(AllPartialModels.MILLSTONE_COG));
		visual(AllBlockEntityTypes.CRUSHING_WHEEL.get(), RotatingVisual.blockState());
		visual(AllBlockEntityTypes.ENCASED_FAN.get(), FanVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_PRESS.get(), PressVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_MIXER.get(), MixerVisual::new);
		visual(AllBlockEntityTypes.HEATER.get(), BlazeBurnerVisual::new);
		visual(AllBlockEntityTypes.BACKTANK.get(), BacktankVisual::new);
		visual(AllBlockEntityTypes.DRILL.get(),
			RotatingVisual.facing(AllPartialModels.DRILL_HEAD, state -> state.getValue(DrillBlock.FACING)));
		visual(AllBlockEntityTypes.HARVESTER.get(), HarvesterVisual::new);
		visual(AllBlockEntityTypes.SAW.get(), SawVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.DEPLOYER.get(), DeployerVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.MECHANICAL_ARM.get(), ArmVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.MECHANICAL_ROLLER.get(), RollerVisual::new, RENDERER_TOO);

		visual(AllBlockEntityTypes.CUCKOO_CLOCK.get(), RotatingVisual.facing(AllPartialModels.SHAFT_HALF,
			state -> state.getValue(CuckooClockBlock.HORIZONTAL_FACING)
				.getOpposite()),
			RENDERER_TOO);
		visual(AllBlockEntityTypes.TURNTABLE.get(), RotatingVisual.blockState());
		visual(AllBlockEntityTypes.FLYWHEEL.get(), FlywheelVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(),
			RotatingVisual.directional(AllPartialModels.SHAFTLESS_COGWHEEL,
				state -> Direction.get(Direction.AxisDirection.POSITIVE, state.getValue(MechanicalCrafterBlock.HORIZONTAL_FACING)
					.getAxis())),
			RENDERER_TOO);

		visual(AllBlockEntityTypes.BELT.get(), BeltVisual::new, be -> !be.isController());
		visual(AllBlockEntityTypes.WEIGHTED_EJECTOR.get(), EjectorVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.FUNNEL.get(), FunnelVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.ANDESITE_TUNNEL.get(), BeltTunnelVisual::new, RENDERER_TOO);
		visual(AllBlockEntityTypes.BRASS_TUNNEL.get(), BeltTunnelVisual::new, RENDERER_TOO);

		visual(AllBlockEntityTypes.MECHANICAL_PUMP.get(),
			RotatingVisual.facing(AllPartialModels.MECHANICAL_PUMP_COG, state -> state.getValue(PumpBlock.FACING)));
		visual(AllBlockEntityTypes.FLUID_VALVE.get(), FluidValveVisual::new);
		visual(AllBlockEntityTypes.HOSE_PULLEY.get(), HosePulleyVisual::new);

		visual(AllBlockEntityTypes.MECHANICAL_BEARING.get(), BearingVisual::new);
		visual(AllBlockEntityTypes.WINDMILL_BEARING.get(), BearingVisual::new);
		visual(AllBlockEntityTypes.CLOCKWORK_BEARING.get(), BearingVisual::new);
		visual(AllBlockEntityTypes.MECHANICAL_PISTON.get(), RotatingVisual.shaftOnly());
		visual(AllBlockEntityTypes.GANTRY_PINION.get(), GantryCarriageVisual::new);
		visual(AllBlockEntityTypes.ROPE_PULLEY.get(), RopePulleyVisual::new);
		visual(AllBlockEntityTypes.ELEVATOR_PULLEY.get(), ElevatorPulleyVisual::new);
		visual(AllBlockEntityTypes.STICKER.get(), StickerVisual::new);
		visual(AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(), PSIVisual::new);
		visual(AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(), PSIVisual::new);

		visual(AllBlockEntityTypes.TOOLBOX.get(), ToolBoxVisual::new);
		visual(AllBlockEntityTypes.ANALOG_LEVER.get(), AnalogLeverVisual::new);
		visual(AllBlockEntityTypes.PULSE_REPEATER.get(), BrassDiodeVisual::new);
		visual(AllBlockEntityTypes.PULSE_EXTENDER.get(), BrassDiodeVisual::new);
		visual(AllBlockEntityTypes.PULSE_TIMER.get(), BrassDiodeVisual::new);

		visual(AllBlockEntityTypes.TRACK_SIGNAL.get(), com.simibubi.create.content.trains.signal.SignalVisual::new);
		visual(AllBlockEntityTypes.TRACK_OBSERVER.get(),
			com.simibubi.create.content.trains.observer.TrackObserverVisual::new, RENDERER_TOO);
		contraptionVisual(AllEntityTypes.CONTROLLED_CONTRAPTION.get());
		contraptionVisual(AllEntityTypes.GANTRY_CONTRAPTION.get());
		contraptionVisual(AllEntityTypes.ORIENTED_CONTRAPTION.get());
		dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer.builder(AllEntityTypes.CARRIAGE_CONTRAPTION.get())
			.factory(com.simibubi.create.content.trains.entity.CarriageContraptionVisual::new)
			.skipVanillaRender(entity -> false)
			.apply();

		visual(AllBlockEntityTypes.TRACK.get(), com.simibubi.create.content.trains.track.TrackVisual::new);
		visual(AllBlockEntityTypes.BOGEY.get(), com.simibubi.create.content.trains.bogey.BogeyBlockEntityVisual::new,
			com.simibubi.create.content.trains.bogey.BogeyBlockEntityVisual::drawsAll);
		visual(AllBlockEntityTypes.PACKAGER.get(), com.simibubi.create.content.logistics.packager.PackagerVisual::new,
			RENDERER_TOO);
		visual(AllBlockEntityTypes.REPACKAGER.get(), com.simibubi.create.content.logistics.packager.PackagerVisual::new,
			RENDERER_TOO);
		visual(AllBlockEntityTypes.SCHEMATICANNON.get(),
			com.simibubi.create.content.schematics.cannon.SchematicannonVisual::new, RENDERER_TOO);
		dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer.builder(AllEntityTypes.PACKAGE.get())
			.factory(com.simibubi.create.content.logistics.box.PackageVisual::new)
			.skipVanillaRender(entity -> false)
			.apply();
	}

	private static <E extends com.simibubi.create.content.contraptions.AbstractContraptionEntity> void contraptionVisual(
		net.minecraft.world.entity.EntityType<E> type) {
		dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer.builder(type)
			.factory(com.simibubi.create.content.contraptions.render.ContraptionVisual<E>::new)
			.skipVanillaRender(entity -> false)
			.apply();
	}
	public static <T extends BlockEntity> void visual(BlockEntityType<T> type,
		SimpleBlockEntityVisualizer.Factory<T> factory) {
		visual(type, factory, be -> true);
	}

	public static <T extends BlockEntity> void visual(BlockEntityType<T> type,
		SimpleBlockEntityVisualizer.Factory<T> factory, Predicate<? super T> replacesRenderer) {
		SimpleBlockEntityVisualizer.builder(type)
			.factory(factory)
			.skipVanillaRender(replacesRenderer::test)
			.apply();
	}

}
