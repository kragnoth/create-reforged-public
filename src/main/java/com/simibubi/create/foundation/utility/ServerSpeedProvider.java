package com.simibubi.create.foundation.utility;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;

public class ServerSpeedProvider {

	private static final LerpedFloat modifier = LerpedFloat.linear();

	private static int clientTimer = 0;
	private static int serverTimer = 0;
	private static boolean initialized = false;

	public static void serverTick() {
		serverTimer++;
		if (serverTimer > getSyncInterval()) {
			PacketDistributor.sendToAllPlayers(Packet.INSTANCE);
			serverTimer = 0;
		}
	}

	public static void clientTick() {
		if (Minecraft.getInstance()
			.hasSingleplayerServer()
			&& Minecraft.getInstance()
				.isPaused())
			return;
		modifier.tickChaser();
		clientTimer++;
	}

	public static Integer getSyncInterval() {
		return AllConfigs.tickrateSyncTimer();
	}

	public static float get() {
		return modifier.getValue();
	}

	public enum Packet implements CustomPacketPayload {
		INSTANCE;

		public static final Type<Packet> TYPE = new Type<>(Create.asResource("server_speed"));
		public static final StreamCodec<ByteBuf, Packet> STREAM_CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public static void handle(Packet packet, IPayloadContext context) {
			if (!initialized) {
				initialized = true;
				clientTimer = 0;
				return;
			}
			float target = ((float) getSyncInterval()) / Math.max(clientTimer, 1);
			modifier.chase(Math.min(target, 1), .25, Chaser.EXP);
			clientTimer = -1;
		}
	}

}
