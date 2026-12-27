package com.simibubi.create.content.kinetics.base;

import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public abstract class KineticBlockEntityVisual<T extends KineticBlockEntity> extends PartsVisual<T>
	implements SimpleTickableVisual {

	private final List<Runnable> spinning = new ArrayList<>();
	private final List<RotatingInstance> tinted = new ArrayList<>();
	private int tint = -1;

	protected KineticBlockEntityVisual(VisualizationContext context, T blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
	}

	protected Axis rotationAxis() {
		return KineticBlockEntityRenderer.getRotationAxisOf(blockEntity);
	}

	protected RotatingInstance spin(Model model, Direction from, Direction to, BlockPos lightPos,
		Consumer<RotatingInstance> setup) {
		RotatingInstance instance = add(AllInstanceTypes.ROTATING, model, lightPos).rotateToFace(from, to)
			.setPosition(getVisualPosition());
		Runnable sync = () -> {
			setup.accept(instance);
			instance.setChanged();
		};
		sync.run();
		spinning.add(sync);
		tinted.add(instance);
		return instance;
	}

	protected RotatingInstance spin(Partial partial, Direction from, Direction to) {
		return spin(Models.partial(partial.flywheel()), from, to, pos, part -> part.setup(blockEntity));
	}

	protected RotatingInstance spinOnAxis(Partial partial) {
		return spin(partial, Direction.UP, Direction.get(AxisDirection.POSITIVE, rotationAxis()));
	}

	protected RotatingInstance shaft() {
		return spinOnAxis(AllPartialModels.SHAFT);
	}

	protected RotatingInstance halfShaft(Direction side) {
		return spin(AllPartialModels.SHAFT_HALF, Direction.SOUTH, side);
	}

	@Override
	public void tick(TickableVisual.Context context) {
		int current = blockEntity.effects.tint();
		if (current == tint)
			return;
		tint = current;
		for (RotatingInstance instance : tinted)
			instance.colorArgb(current)
				.setChanged();
	}

	@Override
	public void update(float partialTick) {
		spinning.forEach(Runnable::run);
		super.update(partialTick);
	}

}
