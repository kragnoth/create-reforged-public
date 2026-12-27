package com.simibubi.create.content.trains.entity;

import com.simibubi.create.Create;
import com.simibubi.create.CreateClient;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AddTrainPacket(Train train) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, AddTrainPacket> STREAM_CODEC =
		Train.STREAM_CODEC.map(AddTrainPacket::new, AddTrainPacket::train);

	public static final Type<AddTrainPacket> TYPE = new Type<>(Create.asResource("add_train"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(AddTrainPacket packet, IPayloadContext context) {
		CreateClient.RAILWAYS.trains.put(packet.train.id, packet.train);
	}
}
