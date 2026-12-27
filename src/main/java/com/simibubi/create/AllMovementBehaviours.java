package com.simibubi.create;

import com.simibubi.create.content.equipment.bell.HauntedBellMovementBehaviour;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;

import com.simibubi.create.content.kinetics.deployer.DeployerMovementBehaviour;
import com.simibubi.create.content.logistics.funnel.FunnelMovementBehaviour;
import com.simibubi.create.content.processing.basin.BasinMovementBehaviour;
import com.simibubi.create.content.processing.burner.BlazeBurnerMovementBehaviour;
import com.simibubi.create.content.fluids.tank.FluidTankMovementBehavior;
import com.simibubi.create.content.contraptions.behaviour.BellMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.CampfireMovementBehaviour;
import net.minecraft.world.level.block.Blocks;
import com.simibubi.create.content.contraptions.behaviour.dispenser.DispenserMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.dispenser.DropperMovementBehaviour;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.redstone.contact.ContactMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovement;
import com.simibubi.create.content.contraptions.actors.seat.SeatMovementBehaviour;
import com.simibubi.create.content.contraptions.bearing.StabilizedBearingMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceMovement;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementBehaviour;
public final class AllMovementBehaviours {

	private AllMovementBehaviours() {}

	public static void registerDefaults() {
		MovementBehaviour.REGISTRY.register(Blocks.DISPENSER, new DispenserMovementBehaviour());
		MovementBehaviour.REGISTRY.register(Blocks.DROPPER, new DropperMovementBehaviour());
		MovementBehaviour.REGISTRY.register(Blocks.BELL, new BellMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.PECULIAR_BELL.get(), new BellMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.DESK_BELL.get(), new BellMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.HAUNTED_BELL.get(), new HauntedBellMovementBehaviour());
		MovementBehaviour.REGISTRY.register(Blocks.CAMPFIRE, new CampfireMovementBehaviour());
		MovementBehaviour.REGISTRY.register(Blocks.SOUL_CAMPFIRE, new CampfireMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_SAW.get(), new SawMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_DRILL.get(), new DrillMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_BEARING.get(), new StabilizedBearingMovementBehaviour());
		AllBlocks.SEATS.values().forEach(b -> MovementBehaviour.REGISTRY.register(b.get(), new SeatMovementBehaviour()));
		MovementBehaviour.REGISTRY.register(AllBlocks.REDSTONE_CONTACT.get(), new ContactMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.TRAIN_CONTROLS.get(), new com.simibubi.create.content.contraptions.actors.trainControls.ControlsMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.CONTRAPTION_CONTROLS.get(), new ContraptionControlsMovement());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_ROLLER.get(), new RollerMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.PORTABLE_STORAGE_INTERFACE.get(), new PortableStorageInterfaceMovement());
		MovementBehaviour.REGISTRY.register(AllBlocks.PORTABLE_FLUID_INTERFACE.get(), new PortableStorageInterfaceMovement());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_HARVESTER.get(), new HarvesterMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.MECHANICAL_PLOUGH.get(), new PloughMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.FLUID_TANK.get(), new FluidTankMovementBehavior());
		MovementBehaviour.REGISTRY.register(AllBlocks.BASIN.get(), new BasinMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.BLAZE_BURNER.get(), new BlazeBurnerMovementBehaviour());
		MovementBehaviour.REGISTRY.register(AllBlocks.ANDESITE_FUNNEL.get(), FunnelMovementBehaviour.andesite());
		MovementBehaviour.REGISTRY.register(AllBlocks.BRASS_FUNNEL.get(), FunnelMovementBehaviour.brass());
		MovementBehaviour.REGISTRY.register(AllBlocks.DEPLOYER.get(), new DeployerMovementBehaviour());
		for (var door : java.util.List.of(SlidingDoorBlocks.ANDESITE_DOOR, SlidingDoorBlocks.BRASS_DOOR, SlidingDoorBlocks.COPPER_DOOR,
			SlidingDoorBlocks.TRAIN_DOOR, SlidingDoorBlocks.FRAMED_GLASS_DOOR))
			MovementBehaviour.REGISTRY.register(door.get(), new SlidingDoorMovementBehaviour());
	}

}
