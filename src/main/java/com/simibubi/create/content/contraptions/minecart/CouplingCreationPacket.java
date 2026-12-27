package com.simibubi.create.content.contraptions.minecart;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;

public record CouplingCreationPacket(int id1, int id2) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, CouplingCreationPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CouplingCreationPacket::id1,
			ByteBufCodecs.VAR_INT, CouplingCreationPacket::id2,
			CouplingCreationPacket::new
	);

	public CouplingCreationPacket(AbstractMinecart cart1, AbstractMinecart cart2) {
		this(cart1.getId(), cart2.getId());
	}

	public static final Type<CouplingCreationPacket> TYPE = new Type<>(Create.asResource("minecart_coupling_creation"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(CouplingCreationPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer player) {
		CouplingHandler.tryToCoupleCarts(player, player.level(), id1, id2);
	}
}
