package com.simibubi.create.content.redstone.diodes;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class BrassDiodeVisual extends PartsVisual<BrassDiodeBlockEntity> implements AnimatedVisual {

	private final TransformedInstance indicator;

	public BrassDiodeVisual(VisualizationContext context, BrassDiodeBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		indicator = part(AllPartialModels.FLEXPEATER_INDICATOR);
		place(indicator);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float progress = blockEntity.getProgress();
		if (!changed(progress))
			return;
		indicator.colorRgb(BrassDiodeRenderer.mixColors(0x2C0300, 0xCD0000, progress));
		indicator.setChanged();
	}

}
