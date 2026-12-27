package com.simibubi.create;

import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.DoorMovingInteraction;
import com.simibubi.create.content.contraptions.behaviour.LeverMovingInteraction;
import com.simibubi.create.content.contraptions.behaviour.TrapdoorMovingInteraction;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsMovingInteraction;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.actors.seat.SeatInteractionBehaviour;
import com.simibubi.create.api.behaviour.interaction.ConductorBlockInteractionBehavior;
import com.simibubi.create.content.kinetics.deployer.DeployerMovingInteraction;
import com.simibubi.create.content.logistics.depot.MountedDepotInteractionBehaviour;
public class AllInteractionBehaviours {
	static void registerDefaults() {
		MovingInteractionBehaviour.REGISTRY.register(Blocks.LEVER, new LeverMovingInteraction());
		AllBlocks.SEATS.values().forEach(b -> MovingInteractionBehaviour.REGISTRY.register(b.get(), new SeatInteractionBehaviour()));
		MovingInteractionBehaviour.REGISTRY.register(AllBlocks.TRAIN_CONTROLS.get(), new com.simibubi.create.content.contraptions.actors.trainControls.ControlsInteractionBehaviour());
		MovingInteractionBehaviour.REGISTRY.register(AllBlocks.CONTRAPTION_CONTROLS.get(), new ContraptionControlsMovingInteraction());
		MovingInteractionBehaviour.REGISTRY.register(AllBlocks.DEPLOYER.get(), new DeployerMovingInteraction());
		MovingInteractionBehaviour.REGISTRY.register(AllBlocks.DEPOT.get(), new MountedDepotInteractionBehaviour());

		MovingInteractionBehaviour.REGISTRY.registerProvider(SimpleRegistry.Provider.forBlockTag(BlockTags.WOODEN_DOORS, new DoorMovingInteraction()));
		MovingInteractionBehaviour.REGISTRY.registerProvider(SimpleRegistry.Provider.forBlockTag(BlockTags.WOODEN_TRAPDOORS, new TrapdoorMovingInteraction()));
		MovingInteractionBehaviour.REGISTRY.registerProvider(SimpleRegistry.Provider.forBlockTag(BlockTags.FENCE_GATES, new TrapdoorMovingInteraction()));
		MovingInteractionBehaviour.REGISTRY.register(AllBlocks.BLAZE_BURNER.get(),
			new ConductorBlockInteractionBehavior.BlazeBurner());
		MovingInteractionBehaviour.REGISTRY.register(SlidingDoorBlocks.TRAIN_TRAPDOOR.get(), new TrapdoorMovingInteraction());
		MovingInteractionBehaviour.REGISTRY.register(SlidingDoorBlocks.FRAMED_GLASS_TRAPDOOR.get(), new TrapdoorMovingInteraction());
	}
}
