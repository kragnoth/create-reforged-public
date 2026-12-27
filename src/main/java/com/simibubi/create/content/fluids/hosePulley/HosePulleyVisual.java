package com.simibubi.create.content.fluids.hosePulley;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer.Part;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyVisual;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;

public class HosePulleyVisual extends AbstractPulleyVisual<HosePulleyBlockEntity> {

	public HosePulleyVisual(VisualizationContext context, HosePulleyBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, AllPartialModels.HOSE_COIL,
			Direction.get(AxisDirection.POSITIVE, KineticBlockEntityRenderer.getRotationAxisOf(blockEntity)));
		animate(partialTick);
	}

	@Override
	protected float getOffset(float partialTick) {
		return blockEntity.getInterpolatedOffset(partialTick);
	}

	@Override
	protected boolean isRunning() {
		return true;
	}

	@Override
	protected SpriteShiftEntry getCoilShift() {
		return AllSpriteShifts.HOSE_PULLEY_COIL;
	}

	@Override
	protected Model model(Part part) {
		return Models.partial((switch (part) {
			case ROPE -> AllPartialModels.HOSE;
			case MAGNET -> AllPartialModels.HOSE_MAGNET;
			case HALF_ROPE -> AllPartialModels.HOSE_HALF;
			case HALF_MAGNET -> AllPartialModels.HOSE_HALF_MAGNET;
		}).flywheel());
	}

}
