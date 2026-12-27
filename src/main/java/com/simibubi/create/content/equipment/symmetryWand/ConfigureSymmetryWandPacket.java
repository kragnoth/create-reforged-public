package com.simibubi.create.content.equipment.symmetryWand;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ConfigureSymmetryWandPacket(InteractionHand hand, SymmetryMirror mirror) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, ConfigureSymmetryWandPacket> STREAM_CODEC = StreamCodec.composite(
			CatnipStreamCodecs.HAND, ConfigureSymmetryWandPacket::hand,
			SymmetryMirror.STREAM_CODEC, ConfigureSymmetryWandPacket::mirror,
			ConfigureSymmetryWandPacket::new
	);

	public void handle(ServerPlayer player) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getItem() instanceof SymmetryWandItem) {
			SymmetryWandItem.configureSettings(stack, mirror);
		}
	}

	public static final Type<ConfigureSymmetryWandPacket> TYPE = new Type<>(Create.asResource("configure_symmetry_wand"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ConfigureSymmetryWandPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}
}
