package com.simibubi.create.content.trains.track;

import com.simibubi.create.Create;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllTags;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public record PlaceExtendedCurvePacket(boolean mainHand, boolean ctrlDown) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, PlaceExtendedCurvePacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, PlaceExtendedCurvePacket::mainHand,
			ByteBufCodecs.BOOL, PlaceExtendedCurvePacket::ctrlDown,
	        PlaceExtendedCurvePacket::new
	);

	public void handle(ServerPlayer player) {
		ServerPlayer sender = player;
		ItemStack stack = sender.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
		if (!AllTags.AllBlockTags.TRACKS.matches(stack) || !stack.has(AllDataComponents.TRACK_CONNECTING_FROM.get()))
			return;
		stack.set(AllDataComponents.TRACK_EXTENDED_CURVE.get(), true);
	}

	public static final Type<PlaceExtendedCurvePacket> TYPE = new Type<>(Create.asResource("place_extended_curve"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PlaceExtendedCurvePacket packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player)
			packet.handle(player);
	}
}
