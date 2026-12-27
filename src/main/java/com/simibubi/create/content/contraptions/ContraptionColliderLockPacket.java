package com.simibubi.create.content.contraptions;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ContraptionColliderLockPacket(int contraption, double offset, int sender) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionColliderLockPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, ContraptionColliderLockPacket::contraption,
		ByteBufCodecs.DOUBLE, ContraptionColliderLockPacket::offset,
		ByteBufCodecs.VAR_INT, ContraptionColliderLockPacket::sender,
		ContraptionColliderLockPacket::new);

	public static final Type<ContraptionColliderLockPacket> TYPE =
		new Type<>(Create.asResource("contraption_collider_lock"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ContraptionColliderLockPacket packet, IPayloadContext context) {
		ContraptionColliderClient.lockPacketReceived(packet.contraption, packet.sender, packet.offset);
	}

	public record ContraptionColliderLockPacketRequest(int contraption, double offset) implements CustomPacketPayload {
		public static final StreamCodec<ByteBuf, ContraptionColliderLockPacketRequest> STREAM_CODEC =
			StreamCodec.composite(
				ByteBufCodecs.VAR_INT, ContraptionColliderLockPacketRequest::contraption,
				ByteBufCodecs.DOUBLE, ContraptionColliderLockPacketRequest::offset,
				ContraptionColliderLockPacketRequest::new);

		public static final Type<ContraptionColliderLockPacketRequest> TYPE =
			new Type<>(Create.asResource("contraption_collider_lock_request"));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public static void handle(ContraptionColliderLockPacketRequest packet, IPayloadContext context) {
			PacketDistributor.sendToPlayersTrackingEntity(context.player(), new ContraptionColliderLockPacket(
				packet.contraption, packet.offset, context.player().getId()));
		}
	}
}
