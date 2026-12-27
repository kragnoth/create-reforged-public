package com.simibubi.create.content.contraptions.elevator;

import org.joml.Quaternionf;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer.Part;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyVisual;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import com.simibubi.create.foundation.render.ScrollInstance;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class ElevatorPulleyVisual extends AbstractPulleyVisual<ElevatorPulleyBlockEntity> {

	public ElevatorPulleyVisual(VisualizationContext context, ElevatorPulleyBlockEntity blockEntity,
		float partialTick) {
		super(context, blockEntity, partialTick, AllPartialModels.ELEVATOR_COIL, blockEntity.getBlockState()
			.getValue(ElevatorPulleyBlock.HORIZONTAL_FACING));
		animate(partialTick);
	}

	@Override
	protected float getOffset(float partialTick) {
		return PulleyRenderer.getBlockEntityOffset(partialTick, blockEntity);
	}

	@Override
	protected boolean isRunning() {
		return PulleyRenderer.isPulleyRunning(blockEntity);
	}

	@Override
	protected SpriteShiftEntry getCoilShift() {
		return AllSpriteShifts.ELEVATOR_COIL;
	}

	@Override
	protected float coilSpeed() {
		return 1;
	}

	@Override
	protected Model model(Part part) {
		return Models.partial((switch (part) {
			case ROPE -> AllPartialModels.ELEVATOR_BELT;
			case HALF_ROPE -> AllPartialModels.ELEVATOR_BELT_HALF;
			case MAGNET, HALF_MAGNET -> AllPartialModels.ELEVATOR_MAGNET;
		}).flywheel());
	}

	@Override
	protected void hangAll(float offset, boolean running) {
		if (running || offset == 0)
			hang(Part.MAGNET, offset);
		if (offset == 0)
			return;
		float f = offset % 1;
		if (f < .25f || f > .75f)
			hang(Part.HALF_ROPE, f > .75f ? f - 1 : f);
		if (running)
			for (int i = 0; i < offset - .25f; i++)
				hang(Part.ROPE, offset - i);
	}

	@Override
	protected void dress(ScrollInstance part, Part kind, float offset) {
		part.rotation(new Quaternionf().rotationY(AngleHelper
			.rad(180 + AngleHelper.horizontalAngle(blockState.getValue(ElevatorPulleyBlock.HORIZONTAL_FACING)))));
		if (kind != Part.MAGNET)
			part.setSpriteShift(AllSpriteShifts.ELEVATOR_BELT)
				.offset(0, -(offset + .5f));
	}

}
