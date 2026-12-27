package com.simibubi.create.foundation.block.render;

import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class MultiPosDestructionClient {

	@SubscribeEvent
	static void registerExtensions(RegisterClientExtensionsEvent event) {
		event.registerBlock(new BeltExtensions(), AllBlocks.BELT.get());
		event.registerBlock(new TrackExtensions(), AllBlocks.TRACK.get());
		event.registerBlock(new WaterWheelStructureExtensions(), AllBlocks.WATER_WHEEL_STRUCTURAL.get());
		event.registerBlock(new ReducedDestroyEffects(), AllBlocks.CHUTE.get(), AllBlocks.SMART_CHUTE.get(),
			AllBlocks.ANDESITE_FUNNEL.get(), AllBlocks.ANDESITE_BELT_FUNNEL.get(), AllBlocks.BRASS_FUNNEL.get(),
			AllBlocks.BRASS_BELT_FUNNEL.get());
	}

	private static class BeltExtensions extends ReducedDestroyEffects implements MultiPosDestructionHandler {
		@Override
		public @Nullable Set<BlockPos> getExtraPositions(ClientLevel level, BlockPos pos, BlockState blockState,
			int progress) {
			if (level.getBlockEntity(pos) instanceof BeltBlockEntity belt)
				return new HashSet<>(BeltBlock.getBeltChain(level, belt.getController()));
			return null;
		}
	}

	private static class TrackExtensions extends ReducedDestroyEffects implements MultiPosDestructionHandler {
		@Override
		public @Nullable Set<BlockPos> getExtraPositions(ClientLevel level, BlockPos pos, BlockState blockState,
			int progress) {
			if (level.getBlockEntity(pos) instanceof TrackBlockEntity track)
				return new HashSet<>(track.getConnections()
					.keySet());
			return null;
		}
	}

	private static class WaterWheelStructureExtensions implements IClientBlockExtensions, MultiPosDestructionHandler {
		@Override
		public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
			return true;
		}

		@Override
		public @Nullable Set<BlockPos> getExtraPositions(ClientLevel level, BlockPos pos, BlockState blockState,
			int progress) {
			if (!AllBlocks.WATER_WHEEL_STRUCTURAL.get()
				.stillValid(level, pos, blockState, false))
				return null;
			Set<BlockPos> positions = new HashSet<>();
			positions.add(WaterWheelStructuralBlock.getMaster(level, pos, blockState));
			return positions;
		}
	}

}
