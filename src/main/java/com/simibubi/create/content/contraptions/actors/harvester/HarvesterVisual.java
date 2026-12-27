package com.simibubi.create.content.contraptions.actors.harvester;

import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class HarvesterVisual extends PartsVisual<HarvesterBlockEntity> implements AnimatedVisual {

	private final TransformedInstance blade;

	public HarvesterVisual(VisualizationContext context, HarvesterBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		blade = part(AllPartialModels.HARVESTER_BLADE);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = HarvesterRenderer.angle(blockEntity);
		if (!changed(angle))
			return;
		place(blade).rotateYCenteredDegrees(AngleHelper.horizontalAngle(blockState.getValue(HarvesterBlock.FACING)))
			.translate(0, 0.375f, 0.5625f)
			.rotateXDegrees(-angle)
			.translate(0, -0.375f, -0.5625f)
			.setChanged();
	}

}
