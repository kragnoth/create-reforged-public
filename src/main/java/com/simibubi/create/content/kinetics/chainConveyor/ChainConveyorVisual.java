package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity.ConnectionStats;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorVisual extends KineticBlockEntityVisual<ChainConveyorBlockEntity> {

	private final List<TransformedInstance> guards = new ArrayList<>();

	public ChainConveyorVisual(VisualizationContext context, ChainConveyorBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		spin(AllPartialModels.CHAIN_CONVEYOR_SHAFT, Direction.UP, Direction.UP);
		place(part(AllPartialModels.CHAIN_CONVEYOR_WHEEL)).setChanged();
		update(partialTick);
	}

	@Override
	public void update(float partialTick) {
		super.update(partialTick);
		guards.forEach(this::remove);
		guards.clear();
		blockEntity.prepareStats();
		for (ConnectionStats chain : blockEntity.connectionStats.values()) {
			Vec3 along = chain.end()
				.subtract(chain.start());
			TransformedInstance guard = part(AllPartialModels.CHAIN_CONVEYOR_GUARD);
			place(guard).rotateYCentered((float) Mth.atan2(along.x, along.z))
				.setChanged();
			guards.add(guard);
		}
	}

}
