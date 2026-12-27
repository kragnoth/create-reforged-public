package com.simibubi.create.foundation.networking;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.zapper.ZapperInteractionHandler;
import com.simibubi.create.content.equipment.zapper.ZapperItem;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public enum LeftClickPacket implements CustomPacketPayload {
	INSTANCE;

	public static final StreamCodec<ByteBuf, LeftClickPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	public static final Type<LeftClickPacket> TYPE = new Type<>(Create.asResource("left_click"));

	public static void handle(LeftClickPacket packet, IPayloadContext context) {
		leftClickEmpty(context.player());
	}

	public static void leftClickEmpty(Player player) {
		ItemStack stack = player.getMainHandItem();
		if (!player.isSpectator() && stack.getItem() instanceof ZapperItem)
			ZapperInteractionHandler.trySelect(stack, player);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
