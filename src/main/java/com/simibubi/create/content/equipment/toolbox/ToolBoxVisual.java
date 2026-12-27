package com.simibubi.create.content.equipment.toolbox;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class ToolBoxVisual extends PartsVisual<ToolboxBlockEntity> implements AnimatedVisual {

	private final TransformedInstance lid, lowerDrawer, upperDrawer;
	private final float yRot;

	public ToolBoxVisual(VisualizationContext context, ToolboxBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		yRot = -blockState.getValue(ToolboxBlock.FACING)
			.getOpposite()
			.toYRot();
		lid = part(AllPartialModels.TOOLBOX_LIDS.get(blockEntity.getColor()));
		lowerDrawer = part(AllPartialModels.TOOLBOX_DRAWER);
		upperDrawer = part(AllPartialModels.TOOLBOX_DRAWER);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float lidAngle = blockEntity.lid.getValue(partialTick);
		float drawerOffset = blockEntity.drawers.getValue(partialTick);
		if (!changed(lidAngle, drawerOffset))
			return;
		place(lid).rotateYCenteredDegrees(yRot)
			.translate(0, 6 / 16f, 12 / 16f)
			.rotateXDegrees(135 * lidAngle)
			.translate(0, -6 / 16f, -12 / 16f)
			.setChanged();
		place(lowerDrawer).rotateYCenteredDegrees(yRot)
			.translate(0, 0, -drawerOffset * .35f)
			.setChanged();
		place(upperDrawer).rotateYCenteredDegrees(yRot)
			.translate(0, 1 / 8f, -drawerOffset * .175f)
			.setChanged();
	}

}
