package com.simibubi.create.content.contraptions.render.actor;

import java.util.IdentityHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.drill.DrillMovementRenderBehaviour;
import com.simibubi.create.content.kinetics.saw.SawMovementRenderBehaviour;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.deployer.DeployerMovementRenderBehaviour;
import com.simibubi.create.content.processing.burner.BlazeBurnerMovementRenderBehaviour;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementRenderBehaviour;
import com.simibubi.create.content.contraptions.bearing.StabilizedBearingMovementRenderBehaviour;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceMovementRender;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementRender;
public class AllMovementRenders {

	private static final Map<Block, MovementRenderBehaviour> BEHAVIOURS = new IdentityHashMap<>();

	public static void register(Block block, MovementRenderBehaviour behaviour) {
		BEHAVIOURS.put(block, behaviour);
	}

	@Nullable
	public static MovementRenderBehaviour get(BlockState state) {
		return BEHAVIOURS.get(state.getBlock());
	}

	public static void registerDefaults() {
		register(AllBlocks.MECHANICAL_SAW.get(), new SawMovementRenderBehaviour());
		register(AllBlocks.MECHANICAL_DRILL.get(), new DrillMovementRenderBehaviour());
		register(AllBlocks.MECHANICAL_BEARING.get(), new StabilizedBearingMovementRenderBehaviour());
		register(AllBlocks.MECHANICAL_HARVESTER.get(), new HarvesterMovementRenderBehaviour());
		register(AllBlocks.MECHANICAL_ROLLER.get(), new RollerMovementRender());
		register(AllBlocks.PORTABLE_STORAGE_INTERFACE.get(), new PortableStorageInterfaceMovementRender());
		register(AllBlocks.PORTABLE_FLUID_INTERFACE.get(), new PortableStorageInterfaceMovementRender());
		register(AllBlocks.BLAZE_BURNER.get(), new BlazeBurnerMovementRenderBehaviour());
		register(AllBlocks.TRAIN_CONTROLS.get(), new com.simibubi.create.content.contraptions.actors.trainControls.ControlsMovementRenderBehaviour());
		register(AllBlocks.DEPLOYER.get(), new DeployerMovementRenderBehaviour());
		register(com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks.ANDESITE_DOOR.get(),
			new com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementRender());
		register(com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks.BRASS_DOOR.get(),
			new com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementRender());
		register(com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks.COPPER_DOOR.get(),
			new com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementRender());
		register(com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks.TRAIN_DOOR.get(),
			new com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementRender());
		register(com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks.FRAMED_GLASS_DOOR.get(),
			new com.simibubi.create.content.decoration.slidingDoor.SlidingDoorMovementRender());
	}

}
