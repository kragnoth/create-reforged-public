package com.simibubi.create.content.logistics.stockTicker;

import java.util.List;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.BigItemStack;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LogisticalStockResponsePacket(boolean lastPacket, BlockPos pos, List<BigItemStack> items)
	implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, LogisticalStockResponsePacket> STREAM_CODEC =
		StreamCodec.composite(
			ByteBufCodecs.BOOL, LogisticalStockResponsePacket::lastPacket,
			BlockPos.STREAM_CODEC, LogisticalStockResponsePacket::pos,
			CatnipStreamCodecBuilders.list(BigItemStack.STREAM_CODEC), LogisticalStockResponsePacket::items,
			LogisticalStockResponsePacket::new);

	public static final Type<LogisticalStockResponsePacket> TYPE =
		new Type<>(Create.asResource("logistics_stock_response"));

	@Override
	public Type<LogisticalStockResponsePacket> type() {
		return TYPE;
	}

	public static void handle(LogisticalStockResponsePacket packet, IPayloadContext context) {
		if (context.player()
			.level()
			.getBlockEntity(packet.pos) instanceof StockTickerBlockEntity stbe)
			stbe.receiveStockPacket(packet.items, packet.lastPacket);
	}
}
