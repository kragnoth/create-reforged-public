package com.simibubi.create.content.kinetics.gauge;

import java.util.EnumMap;
import java.util.Map;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.foundation.render.AnimatedVisual;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class GaugeVisual extends KineticBlockEntityVisual<GaugeBlockEntity> implements AnimatedVisual {

	private static final float DIAL_PIVOT = 5.75f / 16;
	private static final int CHECK_SIDES = 10;

	private record Side(TransformedInstance head, TransformedInstance dial) {
	}

	private final Map<Direction, Side> sides = new EnumMap<>(Direction.class);
	private final boolean stress;

	public GaugeVisual(VisualizationContext context, GaugeBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		shaft();
		stress = blockEntity instanceof StressGaugeBlockEntity;
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float progress = Mth.lerp(partialTick, blockEntity.prevDialState, blockEntity.dialState);
		if (!changed(progress) || !(blockState.getBlock() instanceof GaugeBlock gauge))
			return;
		for (Direction side : Iterate.horizontalDirections) {
			boolean shown = gauge.shouldRenderHeadOnFace(level, pos, blockState, side);
			if (!shown && !sides.containsKey(side))
				continue;
			Side parts = sides.computeIfAbsent(side, s -> new Side(
				part(stress ? AllPartialModels.GAUGE_HEAD_STRESS : AllPartialModels.GAUGE_HEAD_SPEED),
				part(AllPartialModels.GAUGE_DIAL)));
			if (!shown) {
				parts.head.setZeroTransform()
					.setChanged();
				parts.dial.setZeroTransform()
					.setChanged();
				continue;
			}
			float turn = -side.toYRot() - 90;
			place(parts.head).rotateYCenteredDegrees(turn)
				.setChanged();
			place(parts.dial).rotateYCenteredDegrees(turn)
				.translate(0, DIAL_PIVOT, DIAL_PIVOT)
				.rotateX(Mth.HALF_PI * -progress)
				.translate(0, -DIAL_PIVOT, -DIAL_PIVOT)
				.setChanged();
		}
	}

	@Override
	public void tick(TickableVisual.Context context) {
		super.tick(context);
		if (level.getGameTime() % CHECK_SIDES == 0)
			repose();
	}

}
