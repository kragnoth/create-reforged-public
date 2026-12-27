package com.simibubi.create.content.equipment.extendoGrip;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.item.render.PartialItemModel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.util.Mth;

public class ExtendoGripItemRenderer {

	private static final float COG_OFFSET = 1 / 16f;

	private static void arm(PartialItemModel.Frame frame, AllPartialModels.Partial part, PoseStack ms) {
		ms.translate(0, .5f, .5f);
		frame.part(part, ms);
		ms.translate(0, -.5f, -.5f);
	}

	private static void rotateX(PoseStack ms, float angle) {
		ms.mulPose(Axis.XP.rotationDegrees(angle));
	}

	public static void render(PartialItemModel.Frame frame, PoseStack ms) {
		boolean firstPerson = frame.firstPerson();
		float animation = firstPerson ? ExtendoGripRenderHandler.getAnimation() : .25f;

		animation = animation * animation * animation;
		float extensionAngle = Mth.lerp(animation, 24f, 156f);
		float halfAngle = extensionAngle / 2;
		float oppositeAngle = 180 - extensionAngle;

		ms.pushPose();
		ms.translate(0, 1 / 16f, -7 / 16f);
		ms.scale(1, 1, 1 + animation);
		ms.pushPose();
		rotateX(ms, -halfAngle);
		arm(frame, AllPartialModels.EXTENDO_THIN_SHORT, ms);

		ms.translate(0, 5.5f / 16f, 0);
		rotateX(ms, -oppositeAngle);
		arm(frame, AllPartialModels.EXTENDO_WIDE_LONG, ms);

		ms.translate(0, 11 / 16f, 0);
		rotateX(ms, oppositeAngle);
		ms.translate(0, 0.5f / 16f, 0);
		arm(frame, AllPartialModels.EXTENDO_THIN_SHORT, ms);

		ms.popPose();
		ms.pushPose();

		rotateX(ms, -180 + halfAngle);
		arm(frame, AllPartialModels.EXTENDO_WIDE_SHORT, ms);

		ms.translate(0, 5.5f / 16f, 0);
		rotateX(ms, oppositeAngle);
		arm(frame, AllPartialModels.EXTENDO_THIN_LONG, ms);

		ms.translate(0, 11 / 16f, 0);
		rotateX(ms, -oppositeAngle);
		ms.translate(0, 0.5f / 16f, 0);
		arm(frame, AllPartialModels.EXTENDO_WIDE_SHORT, ms);

		ms.translate(0, 5.5f / 16f, 0);
		rotateX(ms, 180 - halfAngle);
		ms.mulPose(Axis.YP.rotationDegrees(180));
		ms.translate(0, 0, -4 / 16f);
		ms.scale(1, 1, 1 / (1 + animation));
		frame.part(firstPerson ? ExtendoGripRenderHandler.pose : AllPartialModels.DEPLOYER_HAND_POINTING, ms);
		ms.popPose();

		ms.popPose();

		ms.pushPose();
		float angle = AnimationTickHolder.getRenderTime() * -2;
		if (firstPerson)
			angle += 360 * animation;
		angle %= 360;
		ms.translate(0, COG_OFFSET, 0);
		ms.mulPose(Axis.ZP.rotationDegrees(angle));
		ms.translate(0, -COG_OFFSET, 0);
		frame.part(AllPartialModels.EXTENDO_COG, ms);
		ms.popPose();
	}

}
