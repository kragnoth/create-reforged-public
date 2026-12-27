package com.simibubi.create.content.contraptions.render.actor;

import java.util.IdentityHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterActorVisual;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.drill.DrillActorVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AllActorVisuals {

	@FunctionalInterface
	public interface Factory {
		@Nullable
		ActorVisual create(VisualizationContext ctx, BlockGetter renderLevel, MovementContext context);
	}

	private static final Map<Block, Factory> FACTORIES = new IdentityHashMap<>();

	private AllActorVisuals() {}

	public static void register(Block block, Factory factory) {
		FACTORIES.put(block, factory);
	}

	public static boolean has(BlockState state) {
		return FACTORIES.containsKey(state.getBlock());
	}

	public static @Nullable ActorVisual create(VisualizationContext ctx, BlockGetter renderLevel,
		MovementContext context) {
		Factory factory = FACTORIES.get(context.state.getBlock());
		return factory == null ? null : factory.create(ctx, renderLevel, context);
	}

	public static void registerDefaults() {
		register(AllBlocks.MECHANICAL_DRILL.get(), DrillActorVisual::new);
		register(AllBlocks.MECHANICAL_HARVESTER.get(), HarvesterActorVisual::new);
		register(AllBlocks.MECHANICAL_SAW.get(), com.simibubi.create.content.kinetics.saw.SawActorVisual::new);
		register(AllBlocks.MECHANICAL_ROLLER.get(), com.simibubi.create.content.contraptions.actors.roller.RollerActorVisual::new);
		register(AllBlocks.PORTABLE_STORAGE_INTERFACE.get(), com.simibubi.create.content.contraptions.actors.psi.PSIActorVisual::new);
		register(AllBlocks.PORTABLE_FLUID_INTERFACE.get(), com.simibubi.create.content.contraptions.actors.psi.PSIActorVisual::new);
		register(AllBlocks.DEPLOYER.get(), com.simibubi.create.content.kinetics.deployer.DeployerActorVisual::new);
		register(AllBlocks.MECHANICAL_BEARING.get(), com.simibubi.create.content.contraptions.bearing.StabilizedBearingVisual::new);
	}
}
