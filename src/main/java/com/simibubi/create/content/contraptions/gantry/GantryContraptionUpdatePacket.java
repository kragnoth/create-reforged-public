package com.simibubi.create.content.contraptions.gantry;


import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.api.distmarker.Dist;

public record GantryContraptionUpdatePacket(int entityID, double coord, double motion, double sequenceLimit) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, GantryContraptionUpdatePacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, GantryContraptionUpdatePacket::entityID,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::coord,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::motion,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::sequenceLimit,
			GantryContraptionUpdatePacket::new
	);

	public void handle(LocalPlayer player) {
		GantryContraptionEntity.handlePacket(this);
	}

	public static final Type<GantryContraptionUpdatePacket> TYPE = new Type<>(Create.asResource("gantry_update"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(GantryContraptionUpdatePacket packet, IPayloadContext context) {
		packet.handle((LocalPlayer) context.player());
	}
}
