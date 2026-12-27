package com.simibubi.create.content.contraptions.chassis;

import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class StickerVisual extends PartsVisual<StickerBlockEntity> implements AnimatedVisual {

	private final TransformedInstance head;

	public StickerVisual(VisualizationContext context, StickerBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		head = part(AllPartialModels.STICKER_HEAD);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float offset = blockEntity.piston.getValue(partialTick);
		if (!changed(offset))
			return;
		Direction facing = blockState.getValue(StickerBlock.FACING);
		place(head).nudge(blockEntity.hashCode())
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing) + 90)
			.uncenter()
			.translate(0, (offset * offset) * 4 / 16f, 0)
			.setChanged();
	}

}
