package com.simibubi.create.foundation.blockEntity;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RemoveBlockEntityPacket(BlockPos pos) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, RemoveBlockEntityPacket> STREAM_CODEC =
		BlockPos.STREAM_CODEC.map(RemoveBlockEntityPacket::new, RemoveBlockEntityPacket::pos);
	public static final Type<RemoveBlockEntityPacket> TYPE = new Type<>(Create.asResource("remove_block_entity"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(RemoveBlockEntityPacket packet, IPayloadContext context) {
		Client.handle(packet);
	}

	private static class Client {
		static void handle(RemoveBlockEntityPacket packet) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.level == null)
				return;
			mc.level.removeBlockEntity(packet.pos);
		}
	}
}
