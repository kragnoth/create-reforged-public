package com.simibubi.create.content.contraptions.gantry;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class GantryCarriageVisual extends KineticBlockEntityVisual<GantryCarriageBlockEntity> implements AnimatedVisual {

	private final TransformedInstance cogs;

	public GantryCarriageVisual(VisualizationContext context, GantryCarriageBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		cogs = part(AllPartialModels.GANTRY_COGS);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = GantryCarriageRenderer.cogAngle(blockEntity);
		if (!changed(angle))
			return;
		Direction facing = blockState.getValue(GantryCarriageBlock.FACING);
		boolean alongFirst = blockState.getValue(GantryCarriageBlock.AXIS_ALONG_FIRST_COORDINATE);
		place(cogs).center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.rotateYDegrees(alongFirst ^ facing.getAxis() == Direction.Axis.X ? 0 : 90)
			.translate(0, -9 / 16f, 0)
			.rotateXDegrees(-angle)
			.translate(0, 9 / 16f, 0)
			.uncenter()
			.setChanged();
	}

}
