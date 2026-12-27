package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientboundChainConveyorRidingPacket(Collection<UUID> uuids) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, ClientboundChainConveyorRidingPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.collection(HashSet::new, UUIDUtil.STREAM_CODEC), ClientboundChainConveyorRidingPacket::uuids,
		ClientboundChainConveyorRidingPacket::new
	);

	public static final Type<ClientboundChainConveyorRidingPacket> TYPE =
		new Type<>(Create.asResource("clientbound_chain_conveyor"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ClientboundChainConveyorRidingPacket packet, IPayloadContext context) {
		PlayerSkyhookRenderer.updatePlayerList(packet.uuids);
	}
}
