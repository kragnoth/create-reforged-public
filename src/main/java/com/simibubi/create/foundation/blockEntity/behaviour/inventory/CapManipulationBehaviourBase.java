package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.google.common.base.Predicates;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper.ExtractionCountMode;
import net.createmod.catnip.api.math.BlockFace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

public abstract class CapManipulationBehaviourBase<T, S extends CapManipulationBehaviourBase<?, ?>>
	extends BlockEntityBehaviour {

	private static final Predicate<BlockEntity> ANY_TARGET = Predicates.alwaysTrue();

	protected InterfaceProvider target;
	protected Predicate<BlockEntity> filter;
	protected boolean simulateNext;
	protected boolean bypassSided;

	private @Nullable BlockCapabilityCache<T, @Nullable Direction> cache;
	private @Nullable BlockFace cachedFace;

	public CapManipulationBehaviourBase(SmartBlockEntity be, InterfaceProvider target) {
		super(be);
		this.target = target;
		simulateNext = false;
		bypassSided = false;
		filter = ANY_TARGET;
	}

	protected abstract BlockCapability<T, @Nullable Direction> capability();

	@Override
	public void onNeighborChanged(BlockPos neighborPos) {
		if (getTarget().getConnectedPos()
			.equals(neighborPos))
			findNewCapability();
	}

	@SuppressWarnings("unchecked")
	public S bypassSidedness() {
		bypassSided = true;
		findNewCapability();
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public S simulate() {
		simulateNext = true;
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public S withFilter(Predicate<BlockEntity> filter) {
		this.filter = filter;
		return (S) this;
	}

	public boolean hasInventory() {
		return getInventory() != null;
	}

	public @Nullable T getInventory() {
		Level world = getWorld();
		if (world == null)
			return null;
		BlockFace targetBlockFace = getTarget().getOpposite();
		BlockPos pos = targetBlockFace.getPos();
		boolean filtered = filter != ANY_TARGET;
		if ((filtered || world.isClientSide()) && !world.isLoaded(pos))
			return null;
		if (filtered && !filter.test(world.getBlockEntity(pos)))
			return null;
		Direction side = bypassSided ? null : targetBlockFace.getFace();

		if (!(world instanceof ServerLevel serverLevel))
			return world.getCapability(capability(), pos, side);
		if (cache == null || cachedFace == null || !cachedFace.equals(targetBlockFace)) {
			cache = BlockCapabilityCache.create(capability(), serverLevel, pos, side);
			cachedFace = targetBlockFace;
		}
		return cache.getCapability();
	}

	public BlockFace getTarget() {
		return this.target.getTarget(this.getWorld(), this.blockEntity.getBlockPos(), this.blockEntity.getBlockState());
	}

	public int getAmountFromFilter() {
		int amount = -1;
		FilteringBehaviour filter = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		if (filter != null && !filter.anyAmount())
			amount = filter.getAmount();
		return amount;
	}

	public ExtractionCountMode getModeFromFilter() {
		ExtractionCountMode mode = ExtractionCountMode.UPTO;
		FilteringBehaviour filter = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		if (filter != null && !filter.upTo)
			mode = ExtractionCountMode.EXACTLY;
		return mode;
	}

	public void findNewCapability() {
		cache = null;
		cachedFace = null;
	}

	@Override
	public void tick() {
		super.tick();
		if ((getWorld().getGameTime() + blockEntity.getBlockPos()
			.hashCode()) % 64 == 0)
			findNewCapability();
	}

	@Override
	public void unload() {
		findNewCapability();
		super.unload();
	}

	@FunctionalInterface
	public interface InterfaceProvider {

		public static InterfaceProvider towardBlockFacing() {
			return (w, p, s) -> new BlockFace(p,
				s.hasProperty(BlockStateProperties.FACING) ? s.getValue(BlockStateProperties.FACING)
					: s.getValue(BlockStateProperties.HORIZONTAL_FACING));
		}

		public static InterfaceProvider oppositeOfBlockFacing() {
			return (w, p, s) -> new BlockFace(p,
				(s.hasProperty(BlockStateProperties.FACING) ? s.getValue(BlockStateProperties.FACING)
					: s.getValue(BlockStateProperties.HORIZONTAL_FACING)).getOpposite());
		}

		public BlockFace getTarget(Level world, BlockPos pos, BlockState blockState);
	}

}
