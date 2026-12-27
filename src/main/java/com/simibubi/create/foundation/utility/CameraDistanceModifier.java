package com.simibubi.create.foundation.utility;


import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;

public class CameraDistanceModifier {

	private static final LerpedFloat multiplier = LerpedFloat.linear().startWithValue(1);

	public static float getMultiplier() {
		return getMultiplier(AnimationTickHolder.getPartialTicks());
	}

	public static float getMultiplier(float partialTicks) {
		return multiplier.getValue(partialTicks);
	}

	public static void tick() {
		multiplier.tickChaser();
	}

	public static void reset() {
		multiplier.chase(1, 0.1, LerpedFloat.Chaser.EXP);
	}

	public static void zoomOut() {
		zoomOut(com.simibubi.create.infrastructure.config.CClient.mountedZoomMultiplier());
	}
	public static void zoomOut(float targetMultiplier) {
		multiplier.chase(targetMultiplier, 0.075, LerpedFloat.Chaser.EXP);
	}

}
