package com.simibubi.create.content.contraptions;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ContraptionRelocationPacket(int entityId) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionRelocationPacket> STREAM_CODEC =
		ByteBufCodecs.INT.map(ContraptionRelocationPacket::new, ContraptionRelocationPacket::entityId);

	public static final Type<ContraptionRelocationPacket> TYPE = new Type<>(Create.asResource("contraption_relocation"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ContraptionRelocationPacket packet, IPayloadContext context) {
		if (Minecraft.getInstance().level.getEntity(packet.entityId()) instanceof OrientedContraptionEntity oce)
			oce.nonDamageTicks = 10;
	}
}
