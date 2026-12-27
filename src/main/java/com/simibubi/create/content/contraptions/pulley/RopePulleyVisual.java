package com.simibubi.create.content.contraptions.pulley;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer.Part;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.RotatingVisual;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;

public class RopePulleyVisual extends AbstractPulleyVisual<PulleyBlockEntity> {

	public RopePulleyVisual(VisualizationContext context, PulleyBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, AllPartialModels.ROPE_COIL,
			Direction.get(AxisDirection.POSITIVE, KineticBlockEntityRenderer.getRotationAxisOf(blockEntity)));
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
		return AllSpriteShifts.ROPE_PULLEY_COIL;
	}

	@Override
	protected Model model(Part part) {
		return switch (part) {
			case ROPE -> RotatingVisual.blockModel(AllBlocks.ROPE.get()
				.defaultBlockState());
			case MAGNET -> RotatingVisual.blockModel(AllBlocks.PULLEY_MAGNET.get()
				.defaultBlockState());
			case HALF_ROPE -> Models.partial(AllPartialModels.ROPE_HALF.flywheel());
			case HALF_MAGNET -> Models.partial(AllPartialModels.ROPE_HALF_MAGNET.flywheel());
		};
	}

}
