package com.simibubi.create.foundation.render;

import org.joml.FrustumIntersection;

import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;

public interface AnimatedVisual extends SimpleDynamicVisual {

	void animate(float partialTick);

	boolean isVisible(FrustumIntersection frustum);

	boolean doDistanceLimitThisFrame(DynamicVisual.Context context);

	@Override
	default void beginFrame(DynamicVisual.Context context) {
		if (isVisible(context.frustum()) && !doDistanceLimitThisFrame(context))
			animate(context.partialTick());
	}

}
