package com.simibubi.create.content.redstone.link.controller;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class LinkedControllerPacketBase implements CustomPacketPayload {

	@Nullable
	private final BlockPos lecternPos;

	public LinkedControllerPacketBase(@Nullable BlockPos lecternPos) {
		this.lecternPos = lecternPos;
	}

	public static void handle(LinkedControllerPacketBase packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player)
			packet.handle(player);
	}

	@Nullable
	public BlockPos getLecternPos() {
		return lecternPos;
	}

	public void handle(ServerPlayer player) {
		if (lecternPos != null) {
			BlockEntity be = player.level().getBlockEntity(lecternPos);
			if (!(be instanceof LecternControllerBlockEntity lectern))
				return;
			handleLectern(player, lectern);
		} else {
			ItemStack controller = player.getMainHandItem();
			if (!controller.is(AllItems.LINKED_CONTROLLER.get())) {
				controller = player.getOffhandItem();
				if (!controller.is(AllItems.LINKED_CONTROLLER.get()))
					return;
			}
			handleItem(player, controller);
		}
	}

	protected abstract void handleItem(ServerPlayer player, ItemStack heldItem);

	protected abstract void handleLectern(ServerPlayer player, LecternControllerBlockEntity lectern);
}
