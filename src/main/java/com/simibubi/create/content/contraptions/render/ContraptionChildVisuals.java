package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.SectionTrackedVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.BlockEntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.task.PlanMap;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ContraptionChildVisuals {

	private final List<BlockEntityVisual<?>> children = new ArrayList<>();
	private final PlanMap<DynamicVisual, DynamicVisual.Context> dynamicVisuals = new PlanMap<>();
	private final PlanMap<TickableVisual, TickableVisual.Context> tickableVisuals = new PlanMap<>();
	private @Nullable List<BlockEntity> builtFor;

	public void update(VisualizationContext embedding, ClientContraption client, float partialTick) {
		List<BlockEntity> blockEntities = client.getRenderedBlockEntities();
		if (blockEntities == builtFor)
			return;
		builtFor = blockEntities;
		delete();
		for (BlockEntity be : blockEntities)
			add(embedding, be, partialTick);
	}

	@SuppressWarnings("unchecked")
	private <T extends BlockEntity> void add(VisualizationContext embedding, T be, float partialTick) {
		BlockEntityVisualizer<? super T> visualizer =
			(BlockEntityVisualizer<? super T>) VisualizerRegistry.getVisualizer(be.getType());
		if (visualizer == null)
			return;
		BlockEntityVisual<? super T> visual;
		try {
			visual = visualizer.createVisual(embedding, be, partialTick);
		} catch (RuntimeException e) {
			return;
		}
		if (visual instanceof SectionTrackedVisual tracked)
			tracked.setSectionCollector(sections -> {});
		children.add(visual);
		if (visual instanceof DynamicVisual dynamic)
			dynamicVisuals.add(dynamic, dynamic.planFrame());
		if (visual instanceof TickableVisual tickable)
			tickableVisuals.add(tickable, tickable.planTick());
	}

	public Plan<DynamicVisual.Context> framePlan() {
		return dynamicVisuals;
	}

	public Plan<TickableVisual.Context> tickPlan() {
		return tickableVisuals;
	}

	public void delete() {
		children.forEach(BlockEntityVisual::delete);
		children.clear();
		dynamicVisuals.clear();
		tickableVisuals.clear();
	}
}
