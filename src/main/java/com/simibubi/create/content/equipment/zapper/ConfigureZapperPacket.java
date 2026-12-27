package com.simibubi.create.content.equipment.zapper;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class ConfigureZapperPacket implements CustomPacketPayload {

	protected final InteractionHand hand;
	protected final PlacementPatterns pattern;

	public ConfigureZapperPacket(InteractionHand hand, PlacementPatterns pattern) {
		this.hand = hand;
		this.pattern = pattern;
	}

	public static void handle(ConfigureZapperPacket packet, IPayloadContext context) {
		ItemStack stack = ((ServerPlayer) context.player()).getItemInHand(packet.hand);
		if (stack.getItem() instanceof ZapperItem)
			packet.configureZapper(stack);
	}

	public abstract void configureZapper(ItemStack stack);

}
