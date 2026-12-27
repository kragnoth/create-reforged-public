package com.simibubi.create.api.contraption.train;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.trains.track.AllPortalTracks;

import net.createmod.catnip.api.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface PortalTrackProvider {
	SimpleRegistry<Block, PortalTrackProvider> REGISTRY = SimpleRegistry.create();

	Exit findExit(ServerLevel level, BlockFace face);

	static boolean isSupportedPortal(BlockState state) {
		return REGISTRY.get(state) != null;
	}

	@Nullable
	static Exit getOtherSide(ServerLevel level, BlockFace inboundTrack) {
		BlockPos portalPos = inboundTrack.getConnectedPos();
		BlockState portalState = level.getBlockState(portalPos);
		PortalTrackProvider provider = REGISTRY.get(portalState);
		return provider == null ? null : provider.findExit(level, inboundTrack);
	}

	static Exit fromPortal(ServerLevel level, BlockFace face, ResourceKey<Level> firstDimension,
							   ResourceKey<Level> secondDimension, Portal portal) {
		return AllPortalTracks.fromPortal(level, face, firstDimension, secondDimension, portal);
	}

	record Exit(ServerLevel level, BlockFace face) {
	}
}
