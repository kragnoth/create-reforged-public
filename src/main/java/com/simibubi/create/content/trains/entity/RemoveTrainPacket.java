package com.simibubi.create.content.trains.entity;

import java.util.UUID;

import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RemoveTrainPacket(UUID id) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, RemoveTrainPacket> STREAM_CODEC =
		UUIDUtil.STREAM_CODEC.map(RemoveTrainPacket::new, RemoveTrainPacket::id);

	public static final Type<RemoveTrainPacket> TYPE = new Type<>(Create.asResource("remove_train"));

	public RemoveTrainPacket(Train train) {
		this(train.id);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(RemoveTrainPacket packet, IPayloadContext context) {
		CreateClient.RAILWAYS.trains.remove(packet.id);
	}
}
