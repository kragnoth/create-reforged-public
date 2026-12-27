package com.simibubi.create.content.equipment.armor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class BacktankVisual extends KineticBlockEntityVisual<BacktankBlockEntity> implements AnimatedVisual {

	private final TransformedInstance cogs;

	public BacktankVisual(VisualizationContext context, BacktankBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		spin(BacktankRenderer.getShaftModel(blockState), Direction.UP, Direction.UP);
		cogs = part(BacktankRenderer.getCogsModel(blockState));
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = blockEntity.getSpeed() / 4f * KineticBlockEntityRenderer.getRenderTime(level, partialTick) % 360;
		if (!changed(angle))
			return;
		place(cogs).rotateYCenteredDegrees(180 + AngleHelper.horizontalAngle(blockState.getValue(BacktankBlock.HORIZONTAL_FACING)))
			.translate(0, 6.5f / 16, 11f / 16)
			.rotateXDegrees(angle)
			.translate(0, -6.5f / 16, -11f / 16)
			.setChanged();
	}

}
