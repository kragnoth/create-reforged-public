package com.simibubi.create.content.kinetics.gearbox;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class GearboxVisual extends KineticBlockEntityVisual<GearboxBlockEntity> {

	public GearboxVisual(VisualizationContext context, GearboxBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		for (Direction side : Iterate.directions)
			if (side.getAxis() != blockState.getValue(BlockStateProperties.AXIS))
				spin(Models.partial(AllPartialModels.SHAFT_HALF.flywheel()), Direction.SOUTH, side, pos,
					shaft -> shaft.setup(blockEntity, side.getAxis(), getSpeed(side)));
	}

	private float getSpeed(Direction side) {
		float speed = blockEntity.getSpeed();
		if (!blockEntity.hasSource())
			return speed;
		BlockPos source = blockEntity.source.subtract(pos);
		Direction from = Direction.getApproximateNearest(source.getX(), source.getY(), source.getZ());
		boolean reversed = from.getAxis() == side.getAxis() ? from != side
			: from.getAxisDirection() == side.getAxisDirection();
		return reversed ? -speed : speed;
	}

}
