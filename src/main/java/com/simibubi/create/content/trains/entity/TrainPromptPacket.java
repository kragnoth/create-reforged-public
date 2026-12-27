package com.simibubi.create.content.trains.entity;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.TrainHUD;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TrainPromptPacket(Component text, boolean shadow) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, TrainPromptPacket> STREAM_CODEC =
		StreamCodec.composite(ComponentSerialization.STREAM_CODEC, TrainPromptPacket::text, ByteBufCodecs.BOOL,
			TrainPromptPacket::shadow, TrainPromptPacket::new);

	public static final Type<TrainPromptPacket> TYPE = new Type<>(Create.asResource("train_prompt"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(TrainPromptPacket packet, IPayloadContext context) {
		TrainHUD.currentPrompt = packet.text;
		TrainHUD.currentPromptShadow = packet.shadow;
		TrainHUD.promptKeepAlive = 30;
	}
}
