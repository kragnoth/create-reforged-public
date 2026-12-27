package com.simibubi.create.content.logistics.depot;


import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record EjectorElytraPacket(BlockPos pos) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, EjectorElytraPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
			EjectorElytraPacket::new, EjectorElytraPacket::pos
	);

	public static final Type<EjectorElytraPacket> TYPE = new Type<>(Create.asResource("ejector_elytra"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(EjectorElytraPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer player) {
		Level world = player.level();
		if (!world.isLoaded(pos))
			return;
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof EjectorBlockEntity)
			((EjectorBlockEntity) blockEntity).deployElytra(player);
	}
}
