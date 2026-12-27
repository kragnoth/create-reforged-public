package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public abstract class BlockEntityConfigurationPacket<BE extends SmartBlockEntity> implements CustomPacketPayload {
	protected final BlockPos pos;

	public BlockEntityConfigurationPacket(BlockPos pos) {
		this.pos = pos;
	}

	public static void handle(BlockEntityConfigurationPacket<?> packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player)
			packet.handle(player);
	}

	@SuppressWarnings("unchecked")
	public void handle(ServerPlayer player) {
		if (player == null || player.isSpectator() || !player.mayBuild())
			return;
		Level world = player.level();
		if (!world.isLoaded(this.pos))
			return;
		if (!player.isWithinBlockInteractionRange(this.pos, maxRange()))
			return;
		BlockEntity blockEntity = world.getBlockEntity(this.pos);
		if (blockEntity instanceof SmartBlockEntity) {
			applySettings(player, (BE) blockEntity);
			if (!causeUpdate())
				return;
			((SmartBlockEntity) blockEntity).sendData();
			blockEntity.setChanged();
		}
	}

	protected int maxRange() {
		return 20;
	}

	protected boolean causeUpdate() {
		return true;
	}

	protected abstract void applySettings(ServerPlayer player, BE be);
}
