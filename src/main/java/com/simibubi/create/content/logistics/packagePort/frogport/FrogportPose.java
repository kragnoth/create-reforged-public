package com.simibubi.create.content.logistics.packagePort.frogport;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

record FrogportPose(float yaw, float headPitch, float tonguePitch, float tongueLength, boolean showPackage,
	Vec3 packageOffset, float packageScale) {

	static FrogportPose of(FrogportBlockEntity be, float partialTicks) {
		float yaw = be.getYaw();

		float headPitch = 80;
		float tonguePitch = 0;
		float tongueLength = 0;
		float headPitchModifier = 1;

		boolean animating = be.isAnimationInProgress();
		boolean depositing = be.currentlyDepositing;

		Vec3 diff = Vec3.ZERO;
		boolean showPackage = false;
		Vec3 offset = Vec3.ZERO;
		float scale = 1;

		if (be.target != null) {
			diff = be.target.getExactTargetLocation(be, be.getLevel(), be.getBlockPos())
				.subtract(0, animating && depositing ? 0 : 0.75, 0)
				.subtract(Vec3.atCenterOf(be.getBlockPos()));
			tonguePitch = (float) Mth.atan2(diff.y, diff.multiply(1, 0, 1)
				.length() + (3 / 16f)) * Mth.RAD_TO_DEG;
			tongueLength = Math.max((float) diff.length(), 1);
			headPitch = Mth.clamp(tonguePitch * 2, 60, 100);
		}

		if (animating) {
			float progress = be.animationProgress.getValue(partialTicks);
			float itemDistance;

			if (depositing) {
				double modifier = Math.max(0, 1 - Math.pow((progress - 0.25) * 4 - 1, 4));
				itemDistance =
					(float) Math.max(tongueLength * Math.min(1, (progress - 0.25) * 3), tongueLength * modifier);
				tongueLength *= Math.max(0, 1 - Math.pow((progress * 1.25 - 0.25) * 4 - 1, 4));
				headPitchModifier = (float) Math.max(0, 1 - Math.pow((progress * 1.25) * 2 - 1, 4));
				scale = 0.25f + progress * 3 / 4;

			} else {
				tongueLength *= Math.pow(Math.max(0, 1 - progress * 1.25), 5);
				headPitchModifier = 1 - (float) Math.min(1, Math.max(0, (Math.pow(progress * 1.5, 2) - 0.5) * 2));
				scale = (float) Math.max(0.5, 1 - progress * 1.25);
				itemDistance = tongueLength;
			}

			showPackage = be.animatedPackage != null && !be.animatedPackage.isEmpty() && scale >= 0.45;
			offset = new Vec3(0, 3 / 16f, 0).add(diff.normalize()
				.scale(itemDistance)
				.subtract(0, depositing ? 0.75 : 0, 0));

		} else {
			tongueLength = 0;
			float anticipation = be.anticipationProgress.getValue(partialTicks);
			headPitchModifier =
				anticipation > 0 ? (float) Math.max(0, 1 - Math.pow((anticipation * 1.25) * 2 - 1, 4)) : 0;
		}

		headPitch *= headPitchModifier;

		float open = be.manualOpenAnimationProgress.getValue(partialTicks);
		headPitch = Math.max(headPitch, open * 60);
		tongueLength = Math.max(tongueLength, open * 0.25f);

		return new FrogportPose(yaw, headPitch, tonguePitch, tongueLength, showPackage, offset, scale);
	}
}
