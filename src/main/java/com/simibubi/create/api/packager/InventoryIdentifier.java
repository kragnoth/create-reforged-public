package com.simibubi.create.api.packager;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.logistics.packager.AllInventoryIdentifiers;

import net.createmod.catnip.api.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

@FunctionalInterface
public interface InventoryIdentifier {
	SimpleRegistry<Block, Finder> REGISTRY = SimpleRegistry.create();

	boolean contains(BlockFace face);

	@Nullable
	static InventoryIdentifier get(Level level, BlockFace face) {
		BlockState state = level.getBlockState(face.getPos());
		Finder finder = REGISTRY.get(state);
		Finder toQuery = finder != null ? finder : AllInventoryIdentifiers::fallback;
		return toQuery.find(level, state, face);
	}

	@FunctionalInterface
	interface Finder {
		@Nullable
		InventoryIdentifier find(Level level, BlockState state, BlockFace face);
	}


	record Single(BlockPos pos) implements InventoryIdentifier {
		@Override
		public boolean contains(BlockFace face) {
			return this.pos.equals(face.getPos());
		}
	}

	record Pair(BlockPos first, BlockPos second) implements InventoryIdentifier {
		public Pair(BlockPos first, BlockPos second) {
			boolean isFirstLower = first.compareTo(second) < 0;
			this.first = isFirstLower ? first : second;
			this.second = isFirstLower ? second : first;
		}

		@Override
		public boolean contains(BlockFace face) {
			BlockPos pos = face.getPos();
			return this.first.equals(pos) || this.second.equals(pos);
		}
	}

	record Bounds(BoundingBox bounds) implements InventoryIdentifier {
		@Override
		public boolean contains(BlockFace face) {
			return this.bounds.isInside(face.getPos());
		}
	}

	record MultiFace(BlockPos pos, Set<Direction> sides) implements InventoryIdentifier {
		@Override
		public boolean contains(BlockFace face) {
			return this.pos.equals(face.getPos()) && this.sides.contains(face.getFace());
		}
	}
}
