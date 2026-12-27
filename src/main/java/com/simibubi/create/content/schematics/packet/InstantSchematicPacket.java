package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record InstantSchematicPacket(String name, BlockPos origin, BlockPos bounds) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, InstantSchematicPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, InstantSchematicPacket::name,
			BlockPos.STREAM_CODEC, InstantSchematicPacket::origin,
			BlockPos.STREAM_CODEC, InstantSchematicPacket::bounds,
	        InstantSchematicPacket::new
	);

	public static final Type<InstantSchematicPacket> TYPE = new Type<>(Create.asResource("instant_schematic"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(InstantSchematicPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer player) {
		Create.SCHEMATIC_RECEIVER.handleInstantSchematic(player, name, player.level(), origin, bounds);
	}
}
