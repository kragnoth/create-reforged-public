package com.simibubi.create.foundation.render;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class PlayerSkyhookRenderer {

	private record HangingPose(boolean isLeftArmMain, float time) {}

	private static final ContextKey<HangingPose> HANGING_POSE = new ContextKey<>(Create.asResource("hanging_pose"));

	private static final Set<UUID> hangingPlayers = new HashSet<>();

	public static void updatePlayerList(Collection<UUID> uuids) {
		hangingPlayers.clear();
		hangingPlayers.addAll(uuids);
	}

	@SubscribeEvent
	public static void extract(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
				if (!hangingPlayers.contains(avatar.getUUID())) {
					state.setRenderData(HANGING_POSE, null);
					return;
				}
				boolean isLeftArmMain = avatar.getMainArm() == HumanoidArm.LEFT ^ !avatar.getMainHandItem()
					.is(ChainConveyorInteractionHandler.CHAIN_RIDEABLE);
				state.setRenderData(HANGING_POSE,
					new HangingPose(isLeftArmMain, AnimationTickHolder.getTicks() + state.partialTick));
			}
		});
	}

	public static void afterSetupAnim(HumanoidRenderState state, HumanoidModel<?> model) {
		HangingPose pose = state.getRenderData(HANGING_POSE);
		if (pose != null)
			setHangingPose(pose.isLeftArmMain, pose.time, model);
	}

	private static void setHangingPose(boolean isLeftArmMain, float time, HumanoidModel<?> model) {
		model.head.x = 0;
		model.body.resetPose();
		model.leftArm.resetPose();
		model.rightArm.resetPose();
		model.leftLeg.resetPose();
		model.rightLeg.resetPose();

		float mainCycle = Mth.sin(((float) ((time + 10) * 0.3f / Math.PI)));
		float limbCycle = Mth.sin(((float) (time * 0.3f / Math.PI)));
		float bodySwing = AngleHelper.rad(15 + (mainCycle * 10));
		float limbSwing = AngleHelper.rad(limbCycle * 15);
		if (isLeftArmMain)
			bodySwing = -bodySwing;
		model.body.zRot = bodySwing;
		model.head.zRot = bodySwing;

		ModelPart hangingArm = isLeftArmMain ? model.leftArm : model.rightArm;
		ModelPart otherArm = isLeftArmMain ? model.rightArm : model.leftArm;
		hangingArm.y -= 3;

		float offsetX = hangingArm.x;
		float offsetY = hangingArm.y;
		float armPivotX =
			offsetX * Mth.cos(bodySwing) - offsetY * Mth.sin(bodySwing) + (isLeftArmMain ? -1 : 1) * 4.5f;
		float armPivotY = offsetX * Mth.sin(bodySwing) + offsetY * Mth.cos(bodySwing) + 2;
		hangingArm.xRot = -AngleHelper.rad(150);
		hangingArm.zRot = (isLeftArmMain ? -1 : 1) * AngleHelper.rad(15);

		swingAround(otherArm, bodySwing);
		otherArm.zRot = (isLeftArmMain ? -1 : 1) * (-AngleHelper.rad(20)) + 0.5f * bodySwing + limbSwing;

		ModelPart leadingLeg = isLeftArmMain ? model.leftLeg : model.rightLeg;
		ModelPart trailingLeg = isLeftArmMain ? model.rightLeg : model.leftLeg;

		leadingLeg.y -= 0.2f;
		swingAround(leadingLeg, bodySwing);
		leadingLeg.xRot = -AngleHelper.rad(25);
		leadingLeg.zRot = (isLeftArmMain ? -1 : 1) * (AngleHelper.rad(10)) + 0.5f * bodySwing + limbSwing;
		trailingLeg.y -= 0.8f;
		swingAround(trailingLeg, bodySwing);
		trailingLeg.xRot = AngleHelper.rad(10);
		trailingLeg.zRot = (isLeftArmMain ? -1 : 1) * (-AngleHelper.rad(10)) + 0.5f * bodySwing + limbSwing;

		for (ModelPart part : new ModelPart[] { model.head, model.body, otherArm, trailingLeg, leadingLeg }) {
			part.x -= armPivotX;
			part.y -= armPivotY;
		}
	}

	private static void swingAround(ModelPart part, float bodySwing) {
		float offsetX = part.x;
		float offsetY = part.y;
		part.x = offsetX * Mth.cos(bodySwing) - offsetY * Mth.sin(bodySwing);
		part.y = offsetX * Mth.sin(bodySwing) + offsetY * Mth.cos(bodySwing);
	}

}
