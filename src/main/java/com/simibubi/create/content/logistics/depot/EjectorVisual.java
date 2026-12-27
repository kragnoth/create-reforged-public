package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class EjectorVisual extends KineticBlockEntityVisual<EjectorBlockEntity> implements AnimatedVisual {

	private final TransformedInstance top;

	public EjectorVisual(VisualizationContext context, EjectorBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		top = part(AllPartialModels.EJECTOR_TOP);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = blockEntity.getLidProgress(partialTick) * 70;
		if (!changed(angle))
			return;
		place(top).rotateYCenteredDegrees(180 + AngleHelper.horizontalAngle(blockState.getValue(EjectorBlock.HORIZONTAL_FACING)))
			.translate(EjectorRenderer.pivot)
			.rotateXDegrees(-angle)
			.translateBack(EjectorRenderer.pivot)
			.setChanged();
	}

	@Override
	protected float reach() {
		return 1.5f;
	}

}
