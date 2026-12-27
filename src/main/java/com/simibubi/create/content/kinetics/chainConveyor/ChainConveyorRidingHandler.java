package com.simibubi.create.content.kinetics.chainConveyor;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity.ConnectionStats;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class ChainConveyorRidingHandler {

	private static @Nullable BlockPos ridingChainConveyor;
	private static float chainPosition;
	private static @Nullable BlockPos ridingConnection;
	private static boolean flipped;
	private static int catchingUp;

	static void reset() {
		ridingChainConveyor = null;
		ridingConnection = null;
	}

	static void embark(BlockPos lift, float position, @Nullable BlockPos connection) {
		Minecraft mc = Minecraft.getInstance();
		if (!(mc.level.getBlockEntity(lift) instanceof ChainConveyorBlockEntity clbe))
			return;
		ridingChainConveyor = lift;
		chainPosition = position;
		ridingConnection = connection;
		catchingUp = 20;
		flipped = clbe.getSpeed() < 0;

		mc.gui.setOverlayMessage(Component.translatable("mount.onboard", mc.options.keyShift.getTranslatedKeyMessage()),
			false);
		mc.getSoundManager()
			.play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_HIT, 1f, 0.5f));
	}

	static void clientTick() {
		if (ridingChainConveyor == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.isPaused())
			return;
		if (!ChainConveyorInteractionHandler.holdsRideable(mc) || mc.player.isShiftKeyDown()
			|| !(mc.level.getBlockEntity(ridingChainConveyor) instanceof ChainConveyorBlockEntity clbe)
			|| ridingConnection != null && !clbe.connections.contains(ridingConnection)) {
			stopRiding(mc);
			return;
		}

		clbe.prepareStats();
		Vec3 playerPosition = mc.player.position()
			.add(0, mc.player.getBoundingBox()
				.getYsize() + 0.5f * mc.player.getScale(), 0);

		updateTargetPosition(mc, clbe);

		if (!(mc.level.getBlockEntity(ridingChainConveyor) instanceof ChainConveyorBlockEntity current))
			return;
		current.prepareStats();

		Vec3 targetPosition;
		if (ridingConnection != null) {
			ConnectionStats stats = current.connectionStats.get(ridingConnection);
			if (stats == null) {
				stopRiding(mc);
				return;
			}
			targetPosition = stats.start()
				.add(stats.end()
					.subtract(stats.start())
					.normalize()
					.scale(Math.min(stats.chainLength(), chainPosition)));
		} else {
			targetPosition = Vec3.atBottomCenterOf(ridingChainConveyor)
				.add(VecHelper.rotate(new Vec3(0, 0.25, 1), chainPosition, Axis.Y));
		}

		if (catchingUp > 0)
			catchingUp--;

		Vec3 diff = targetPosition.subtract(playerPosition);
		if (catchingUp == 0 && (diff.length() > 3 || diff.y < -1)) {
			stopRiding(mc);
			return;
		}

		mc.player.setDeltaMovement(mc.player.getDeltaMovement()
			.scale(0.75)
			.add(diff.scale(0.25)));
		if (AnimationTickHolder.getTicks() % 10 == 0)
			ClientPacketDistributor.sendToServer(new ServerboundChainConveyorRidingPacket(ridingChainConveyor, false));
	}

	private static void stopRiding(Minecraft mc) {
		ClientPacketDistributor.sendToServer(new ServerboundChainConveyorRidingPacket(ridingChainConveyor, true));
		reset();
		mc.getSoundManager()
			.play(SimpleSoundInstance.forUI(SoundEvents.CHAIN_HIT, 0.75f, 0.35f));
	}

	private static void updateTargetPosition(Minecraft mc, ChainConveyorBlockEntity clbe) {
		float serverSpeed = ServerSpeedProvider.get();
		float speed = clbe.getSpeed() / 360f;
		float radius = 1.5f;
		float distancePerTick = Math.abs(speed);
		float degreesPerTick = (speed / (Mth.PI * radius)) * 360f;

		if (ridingConnection != null) {
			ConnectionStats stats = clbe.connectionStats.get(ridingConnection);

			if (flipped != clbe.getSpeed() < 0) {
				flipped = clbe.getSpeed() < 0;
				ridingChainConveyor = clbe.getBlockPos()
					.offset(ridingConnection);
				chainPosition = stats.chainLength() - chainPosition;
				ridingConnection = ridingConnection.multiply(-1);
				return;
			}

			chainPosition += serverSpeed * distancePerTick;
			chainPosition = Math.min(stats.chainLength(), chainPosition);
			if (chainPosition < stats.chainLength())
				return;

			if (mc.level.getBlockEntity(clbe.getBlockPos()
				.offset(ridingConnection)) instanceof ChainConveyorBlockEntity clbe2) {
				chainPosition = clbe.wrapAngle(stats.tangentAngle() + 180 + 2 * 35 * (clbe.reversed ? -1 : 1));
				ridingChainConveyor = clbe2.getBlockPos();
				ridingConnection = null;
			}

			return;
		}

		float prevChainPosition = chainPosition;
		chainPosition += serverSpeed * degreesPerTick;
		chainPosition = clbe.wrapAngle(chainPosition);

		BlockPos nearestLooking = null;
		double bestDiff = Double.MAX_VALUE;
		Vec3 look = mc.player.getLookAngle()
			.normalize();
		for (BlockPos connection : clbe.connections) {
			double diff = Vec3.atLowerCornerOf(connection)
				.normalize()
				.distanceToSqr(look);
			if (diff > bestDiff)
				continue;
			nearestLooking = connection;
			bestDiff = diff;
		}

		if (nearestLooking == null)
			return;

		float offBranchAngle = clbe.connectionStats.get(nearestLooking)
			.tangentAngle();
		if (!clbe.loopThresholdCrossed(chainPosition, prevChainPosition, offBranchAngle))
			return;

		chainPosition = 0;
		ridingConnection = nearestLooking;
	}

}
