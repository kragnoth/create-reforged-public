package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class BlockEntityDataPacket<BE extends SmartBlockEntity> implements CustomPacketPayload {
	protected final BlockPos pos;

	public BlockEntityDataPacket(BlockPos pos) {
		this.pos = pos;
	}

	public static void handle(BlockEntityDataPacket<?> packet, IPayloadContext context) {
		packet.handle(context.player());
	}

	@SuppressWarnings("unchecked")
	public void handle(Player player) {
		if (player == null)
			return;
		BlockEntity blockEntity = player.level()
			.getBlockEntity(pos);

		if (blockEntity instanceof SmartBlockEntity) {
			handlePacket((BE) blockEntity);
		}
	}

	protected abstract void handlePacket(BE blockEntity);
}
