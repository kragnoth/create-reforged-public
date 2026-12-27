package com.simibubi.create.content.kinetics.chainConveyor;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class ChainConveyorConnectionPacket extends BlockEntityConfigurationPacket<ChainLinkBlockEntity> {
	public static final Type<ChainConveyorConnectionPacket> TYPE = new Type<>(Create.asResource("chain_conveyor_connect"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ChainConveyorConnectionPacket> STREAM_CODEC =
		StreamCodec.composite(
			BlockPos.STREAM_CODEC, packet -> packet.pos,
			BlockPos.STREAM_CODEC, packet -> packet.targetPos,
			ByteBufCodecs.BOOL, packet -> packet.connect,
			ChainConveyorConnectionPacket::new);

	private final BlockPos targetPos;
	private final boolean connect;

	public ChainConveyorConnectionPacket(BlockPos pos, BlockPos targetPos, boolean connect) {
		super(pos);
		this.targetPos = targetPos;
		this.connect = connect;
	}

	@Override
	public Type<ChainConveyorConnectionPacket> type() {
		return TYPE;
	}

	@Override
	protected int maxRange() {
		return AllConfigs.maxChainConveyorLength() + 16;
	}

	@Override
	protected void applySettings(ServerPlayer player, ChainLinkBlockEntity be) {
		Level level = be.getLevel();
		BlockPos offset = targetPos.subtract(be.getBlockPos());
		int chainCost = ChainLinkBlockEntity.getChainCost(offset);

		if (!connect) {
			if (!be.connections.contains(offset))
				return;
			if (!player.isCreative())
				ChainLinkBlockEntity.giveChains(player, chainCost);
			level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS);
			be.unlink(targetPos, false);
			return;
		}

		if (!player.isCreative() && !ChainLinkBlockEntity.getChainsFromInventory(player, chainCost, true))
			return;
		if (ChainLinkBlockEntity.link(level, be.getBlockPos(), targetPos) && !player.isCreative())
			ChainLinkBlockEntity.getChainsFromInventory(player, chainCost, false);
	}

}
