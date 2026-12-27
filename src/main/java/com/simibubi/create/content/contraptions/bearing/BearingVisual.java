package com.simibubi.create.content.contraptions.bearing;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class BearingVisual<T extends KineticBlockEntity & IBearingBlockEntity> extends KineticBlockEntityVisual<T>
	implements AnimatedVisual {

	private final Direction facing;
	private final TransformedInstance top;

	public BearingVisual(VisualizationContext context, T blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		facing = blockState.getValue(BlockStateProperties.FACING);
		halfShaft(facing.getOpposite());
		top = part(blockEntity.isWoodenTop() ? AllPartialModels.BEARING_TOP_WOODEN : AllPartialModels.BEARING_TOP);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = blockEntity.getInterpolatedAngle(partialTick - 1);
		if (!changed(angle))
			return;
		place(top).rotateCentered(AngleHelper.rad(angle), Direction.get(AxisDirection.POSITIVE, facing.getAxis()))
			.center();
		if (facing.getAxis()
			.isHorizontal())
			top.rotateYDegrees(AngleHelper.horizontalAngle(facing.getOpposite()));
		top.rotateXDegrees(-90 - AngleHelper.verticalAngle(facing))
			.uncenter()
			.setChanged();
	}

}
