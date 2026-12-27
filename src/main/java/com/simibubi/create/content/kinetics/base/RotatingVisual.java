package com.simibubi.create.content.kinetics.base;

import java.util.function.Function;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.DirectionalPartial;
import com.simibubi.create.AllPartialModels.Partial;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.BlockModelBuilder;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer.Factory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;

public class RotatingVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T> {

	private static final RendererReloadCache<BlockState, Model> BLOCK_STATE_MODELS =
		new RendererReloadCache<>(state -> new BlockModelBuilder(Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state)).build());

	public RotatingVisual(VisualizationContext context, T blockEntity, float partialTick, Direction from, Direction to,
		Model model) {
		super(context, blockEntity, partialTick);
		spin(model, from, to, pos, part -> part.setup(blockEntity));
	}

	public static Model blockModel(BlockState state) {
		return BLOCK_STATE_MODELS.get(state);
	}

	public static <T extends KineticBlockEntity> Factory<T> axis(Partial partial) {
		return (context, be, partialTick) -> onAxis(context, be, partialTick, partial);
	}

	public static <T extends KineticBlockEntity> Factory<T> shaftOnly() {
		return axis(AllPartialModels.SHAFT);
	}

	public static <T extends KineticBlockEntity> RotatingVisual<T> onAxis(VisualizationContext context, T be,
		float partialTick, Partial partial) {
		return new RotatingVisual<>(context, be, partialTick, Direction.UP,
			Direction.get(AxisDirection.POSITIVE, KineticBlockEntityRenderer.getRotationAxisOf(be)),
			Models.partial(partial.flywheel()));
	}

	public static <T extends KineticBlockEntity> Factory<T> facing(Partial partial,
		Function<BlockState, Direction> facing) {
		return (context, be, partialTick) -> new RotatingVisual<>(context, be, partialTick, Direction.SOUTH,
			facing.apply(be.getBlockState()), Models.partial(partial.flywheel()));
	}

	public static <T extends KineticBlockEntity> Factory<T> blockState() {
		return (context, be, partialTick) -> new RotatingVisual<>(context, be, partialTick, Direction.UP, Direction.UP,
			blockModel(be.getBlockState()));
	}

	public static <T extends KineticBlockEntity> Factory<T> directional(DirectionalPartial partial,
		Function<BlockState, Direction> facing) {
		return (context, be, partialTick) -> new RotatingVisual<>(context, be, partialTick, Direction.UP, Direction.UP,
			partial.flywheel(facing.apply(be.getBlockState())));
	}

}
