package com.simibubi.create.content.redstone.analogLever;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.redstone.diodes.BrassDiodeRenderer;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.world.level.block.state.properties.AttachFace;

public class AnalogLeverVisual extends PartsVisual<AnalogLeverBlockEntity> implements AnimatedVisual {

	private final TransformedInstance handle, indicator;

	public AnalogLeverVisual(VisualizationContext context, AnalogLeverBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		handle = part(AllPartialModels.ANALOG_LEVER_HANDLE);
		indicator = part(AllPartialModels.ANALOG_LEVER_INDICATOR);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float level = blockEntity.clientState.getValue(partialTick);
		if (!changed(level))
			return;
		onFace(handle).translate(1 / 2f, 1 / 16f, 1 / 2f)
			.rotateXDegrees(level / 15 * 90)
			.translate(-1 / 2f, -1 / 16f, -1 / 2f)
			.setChanged();
		onFace(indicator).colorRgb(BrassDiodeRenderer.mixColors(0x2C0300, 0xCD0000, level / 15f));
		indicator.setChanged();
	}

	private TransformedInstance onFace(TransformedInstance part) {
		AttachFace face = blockState.getValue(AnalogLeverBlock.FACE);
		return place(part)
			.rotateYCenteredDegrees(AngleHelper.horizontalAngle(blockState.getValue(AnalogLeverBlock.FACING)))
			.rotateXCenteredDegrees(face == AttachFace.FLOOR ? 0 : face == AttachFace.WALL ? 90 : 180);
	}

}
