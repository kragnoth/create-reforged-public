package com.simibubi.create.content.logistics.funnel;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.logistics.FlapStuffs;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;

public class FunnelVisual extends PartsVisual<FunnelBlockEntity> implements AnimatedVisual {

	private final List<TransformedInstance> strips = new ArrayList<>();

	public FunnelVisual(VisualizationContext context, FunnelBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		if (!blockEntity.hasFlap())
			return;
		Partial strip = blockState.getBlock() instanceof FunnelBlock ? AllPartialModels.FUNNEL_FLAP
			: AllPartialModels.BELT_FUNNEL_FLAP;
		for (int i = 0; i < FlapStuffs.FLAP_COUNT; i++)
			strips.add(part(strip));
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float flap = blockEntity.flap.getValue(partialTick);
		if (!strips.isEmpty() && changed(flap))
			FlapStuffs.pose(strips, visualPos, FlapStuffs.FUNNEL_PIVOT, AbstractFunnelBlock.getFunnelFacing(blockState), flap,
				-blockEntity.getFlapOffset());
	}

}
