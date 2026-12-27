package com.simibubi.create.content.contraptions.render;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.visual.Visual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.world.level.BlockGetter;

public abstract class ActorVisual implements Visual {
	protected final VisualizationContext visualizationContext;
	protected final InstancerProvider instancerProvider;
	protected final BlockGetter simulationWorld;
	protected final MovementContext context;

	private boolean deleted;
	protected final org.joml.Matrix3f contraptionNormal = new org.joml.Matrix3f();

	public void setContraptionNormal(org.joml.Matrix3fc normal) {
		contraptionNormal.set(normal);
	}

	public ActorVisual(VisualizationContext visualizationContext, BlockGetter world, MovementContext context) {
		this.visualizationContext = visualizationContext;
		this.instancerProvider = visualizationContext.instancerProvider();
		this.simulationWorld = world;
		this.context = context;
	}

	public void tick() {}

	public void beginFrame() {}

	@Override
	public void update(float partialTick) {}

	protected abstract void _delete();

	@Override
	public final void delete() {
		if (deleted)
			return;
		_delete();
		deleted = true;
	}
}
