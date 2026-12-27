package com.simibubi.create.foundation.gui.menu;



import com.simibubi.create.Create;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryMenu;
import com.simibubi.create.content.logistics.filter.FilterItem;
public record GhostItemSubmitPacket(ItemStack item, int slot) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, GhostItemSubmitPacket> STREAM_CODEC = StreamCodec.composite(
	        ItemStack.OPTIONAL_STREAM_CODEC, GhostItemSubmitPacket::item,
			ByteBufCodecs.INT, GhostItemSubmitPacket::slot,
	        GhostItemSubmitPacket::new
	);

	public void handle(ServerPlayer player) {
		handleStockKeeper(player, item, slot);
		if (player.containerMenu instanceof GhostItemMenu<?> menu) {
			menu.ghostInventory.setStackInSlot(slot, item);
			menu.getSlot(36 + slot)
					.setChanged();
		}
	}

	private static void handleStockKeeper(ServerPlayer player, ItemStack item, int slot) {
		if (player.containerMenu instanceof StockKeeperCategoryMenu menu
			&& (item.isEmpty() || item.getItem() instanceof FilterItem)) {
			menu.proxyInventory.setStackInSlot(slot, item);
			menu.getSlot(36 + slot)
				.setChanged();
		}
	}
	public static final Type<GhostItemSubmitPacket> TYPE = new Type<>(Create.asResource("submit_ghost_item"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(GhostItemSubmitPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}
}
