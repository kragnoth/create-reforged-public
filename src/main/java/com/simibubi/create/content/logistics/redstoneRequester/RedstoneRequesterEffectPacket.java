package com.simibubi.create.content.logistics.redstoneRequester;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RedstoneRequesterEffectPacket(BlockPos pos, boolean success) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, RedstoneRequesterEffectPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, RedstoneRequesterEffectPacket::pos,
		ByteBufCodecs.BOOL, RedstoneRequesterEffectPacket::success,
		RedstoneRequesterEffectPacket::new
	);

	public static final Type<RedstoneRequesterEffectPacket> TYPE =
		new Type<>(Create.asResource("redstone_requester_effect"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(RedstoneRequesterEffectPacket packet, IPayloadContext context) {
		if (context.player()
			.level()
			.getBlockEntity(packet.pos) instanceof RedstoneRequesterBlockEntity plbe)
			plbe.playEffect(packet.success);
	}
}
