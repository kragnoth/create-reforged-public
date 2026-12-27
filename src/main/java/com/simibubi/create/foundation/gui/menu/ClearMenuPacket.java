package com.simibubi.create.foundation.gui.menu;

import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public enum ClearMenuPacket implements CustomPacketPayload {
	INSTANCE;

	public static final Type<ClearMenuPacket> TYPE = new Type<>(Create.asResource("clear_container"));
	public static final StreamCodec<ByteBuf, ClearMenuPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ClearMenuPacket packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player
			&& !player.isSpectator() && player.containerMenu.stillValid(player)
			&& player.containerMenu instanceof IClearableMenu menu)
			menu.clearContents();
	}
}
