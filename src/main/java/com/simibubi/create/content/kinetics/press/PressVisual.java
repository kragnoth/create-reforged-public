package com.simibubi.create.content.kinetics.press;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class PressVisual extends KineticBlockEntityVisual<MechanicalPressBlockEntity> implements AnimatedVisual {

	private final TransformedInstance head;

	public PressVisual(VisualizationContext context, MechanicalPressBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		head = part(AllPartialModels.MECHANICAL_PRESS_HEAD.flywheel());
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		PressingBehaviour pressing = blockEntity.getPressingBehaviour();
		float drop = pressing.getRenderedHeadOffset(partialTick) * pressing.mode.headOffset;
		if (!changed(drop))
			return;
		place(head).translate(0, -drop, 0)
			.rotateYCenteredDegrees(180 + AngleHelper.horizontalAngle(blockState.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)))
			.setChanged();
	}

	@Override
	protected float reach() {
		return 2.5f;
	}

}
