package com.simibubi.create.content.contraptions.actors.seat;

import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;
import com.simibubi.create.infrastructure.config.CClient;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity.ContraptionRotationState;

import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@EventBusSubscriber(value = Dist.CLIENT)
public class ContraptionPlayerPassengerRotation {

	static boolean active;
	static int prevId;
	static float prevYaw;
	static float prevPitch;

	@SubscribeEvent
	public static void onTick(ClientTickEvent.Post event) {
		tick();
	}

	@SubscribeEvent
	public static void onFrame(RenderFrameEvent.Pre event) {
		frame();
	}

	public static void tick() {
		active = CClient.rotateWhenSeated();
	}

	public static void frame() {
		Player player = Minecraft.getInstance().player;
		if (!active)
			return;
		if (player == null || !player.isPassenger()) {
			prevId = 0;
			return;
		}

		Entity vehicle = player.getVehicle();
		if (!(vehicle instanceof AbstractContraptionEntity contraptionEntity))
			return;

		ContraptionRotationState rotationState = contraptionEntity.getRotationState();

		float partialTicks = com.simibubi.create.foundation.lib.animation.AnimationTickHolder.getPartialTicks();
		float yaw = AngleHelper.wrapAngle180((contraptionEntity instanceof com.simibubi.create.content.trains.entity.CarriageContraptionEntity cce)
			? cce.getViewYRot(partialTicks) : rotationState.yRotation);
		float pitch = contraptionEntity instanceof com.simibubi.create.content.trains.entity.CarriageContraptionEntity cce2
			? cce2.getViewXRot(partialTicks) : 0;

		if (prevId != contraptionEntity.getId()) {
			prevId = contraptionEntity.getId();
			prevYaw = yaw;
			prevPitch = pitch;
		}

		float yawDiff = AngleHelper.getShortestAngleDiff(yaw, prevYaw);
		float pitchDiff = AngleHelper.getShortestAngleDiff(pitch, prevPitch);

		prevYaw = yaw;
		prevPitch = pitch;

		float yawRelativeToTrain = Mth.abs(AngleHelper.getShortestAngleDiff(player.getYRot(), -yaw - 90));
		if (yawRelativeToTrain > 120)
			pitchDiff *= -1;
		else if (yawRelativeToTrain > 60)
			pitchDiff *= 0;

		player.setYRot((float) (player.getYRot() + yawDiff));
		player.setXRot((float) (player.getXRot() + pitchDiff));
	}

}
