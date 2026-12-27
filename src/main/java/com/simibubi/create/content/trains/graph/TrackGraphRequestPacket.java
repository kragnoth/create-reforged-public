package com.simibubi.create.content.trains.graph;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public record TrackGraphRequestPacket(int netId) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, TrackGraphRequestPacket> STREAM_CODEC = ByteBufCodecs.INT.map(
			TrackGraphRequestPacket::new, TrackGraphRequestPacket::netId
	);

	public void handle(ServerPlayer player) {
		for (TrackGraph trackGraph : Create.RAILWAYS.trackNetworks.values()) {
			if (trackGraph.netId == netId) {
				Create.RAILWAYS.sync.sendFullGraphTo(trackGraph, player);
				break;
			}
		}
	}

	public static final Type<TrackGraphRequestPacket> TYPE = new Type<>(Create.asResource("track_graph_request"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(TrackGraphRequestPacket packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player)
			packet.handle(player);
	}
}
