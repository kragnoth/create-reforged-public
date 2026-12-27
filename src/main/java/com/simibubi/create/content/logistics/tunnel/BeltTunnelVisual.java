package com.simibubi.create.content.logistics.tunnel;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.FlapStuffs;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class BeltTunnelVisual extends PartsVisual<BeltTunnelBlockEntity> implements AnimatedVisual {

	private static final class Flap {
		final List<TransformedInstance> strips = new ArrayList<>();
		float posed = Float.NaN;
	}

	private final Map<Direction, Flap> flaps = new EnumMap<>(Direction.class);

	public BeltTunnelVisual(VisualizationContext context, BeltTunnelBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		for (Direction side : Iterate.horizontalDirections) {
			LerpedFloat open = blockEntity.flaps.get(side);
			Flap flap = flaps.get(side);
			if (open == null) {
				if (flap != null)
					flaps.remove(side).strips.forEach(this::remove);
				continue;
			}
			if (flap == null) {
				flaps.put(side, flap = new Flap());
				for (int i = 0; i < FlapStuffs.FLAP_COUNT; i++)
					flap.strips.add(part(AllPartialModels.BELT_TUNNEL_FLAP));
			}
			float value = open.getValue(partialTick);
			if (value == flap.posed)
				continue;
			flap.posed = value;
			FlapStuffs.pose(flap.strips, visualPos, FlapStuffs.TUNNEL_PIVOT, side, value, 0);
		}
	}

}
