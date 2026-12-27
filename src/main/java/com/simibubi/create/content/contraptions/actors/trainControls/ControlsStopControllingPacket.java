package com.simibubi.create.content.contraptions.actors.trainControls;


import com.simibubi.create.Create;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public enum ControlsStopControllingPacket implements CustomPacketPayload {
	INSTANCE;

	public static final StreamCodec<ByteBuf, ControlsStopControllingPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	public static final Type<ControlsStopControllingPacket> TYPE = new Type<>(Create.asResource("controls_abort"));

	public static void handle(ControlsStopControllingPacket packet, IPayloadContext context) {
		ControlsHandler.stopControlling();
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
