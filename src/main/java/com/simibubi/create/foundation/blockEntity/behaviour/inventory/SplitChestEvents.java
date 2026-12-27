package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber
class SplitChestEvents {

	@SubscribeEvent
	public static void onChunkUnloaded(ChunkEvent.Unload event) {
		if (!(event.getChunk() instanceof LevelChunk chunk) || !(chunk.getLevel() instanceof ServerLevel level))
			return;
		for (BlockEntity blockEntity : chunk.getBlockEntities()
			.values()) {
			BlockState state = blockEntity.getBlockState();
			if (!(state.getBlock() instanceof ChestBlock) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE)
				continue;
			BlockPos otherHalf = blockEntity.getBlockPos()
				.relative(ChestBlock.getConnectedDirection(state));
			if (!chunk.getPos()
				.contains(otherHalf))
				level.invalidateCapabilities(otherHalf);
		}
	}

}
