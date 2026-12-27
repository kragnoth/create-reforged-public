package com.simibubi.create.content.fluids;

import java.lang.ref.WeakReference;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.api.math.BlockFace;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public abstract class FlowSource {

	BlockFace location;

	public FlowSource(BlockFace location) {
		this.location = location;
	}

	public FluidStack provideFluid(Predicate<FluidStack> extractionPredicate) {
		ResourceHandler<FluidResource> tank = provideHandler();
		if (tank == null)
			return FluidStack.EMPTY;
		for (int i = 0; i < tank.size(); i++) {
			FluidResource contained = tank.getResource(i);
			if (contained.isEmpty())
				continue;
			FluidStack candidate = contained.toStack(1);
			if (!extractionPredicate.test(candidate))
				continue;
			try (Transaction transaction = Transaction.openRoot()) {
				if (tank.extract(i, contained, 1, transaction) == 1)
					return candidate;
			}
		}
		return FluidStack.EMPTY;
	}

	public void keepAlive() {}

	public abstract boolean isEndpoint();

	public void manageSource(Level world, BlockEntity networkBE) {}

	public void whileFlowPresent(Level world, boolean pulling) {}

	public @Nullable ResourceHandler<FluidResource> provideHandler() {
		return null;
	}

	public static class FluidHandler extends FlowSource {
		@Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, @Nullable Direction> fluidHandlerCache;
		private @Nullable BlockEntity cacheOwner;

		public FluidHandler(BlockFace location) {
			super(location);
		}

		@Override
		public void manageSource(Level level, BlockEntity networkBE) {
			if (fluidHandlerCache != null && cacheOwner == networkBE || !(level instanceof ServerLevel serverLevel))
				return;
			fluidHandlerCache = null;
			BlockEntity blockEntity = level.getBlockEntity(location.getConnectedPos());
			if (blockEntity == null)
				return;
			cacheOwner = networkBE;
			fluidHandlerCache = BlockCapabilityCache.create(Capabilities.Fluid.BLOCK, serverLevel,
				blockEntity.getBlockPos(), location.getOppositeFace(), () -> !networkBE.isRemoved(),
				() -> {
					if (cacheOwner == networkBE)
						fluidHandlerCache = null;
				});
		}

		@Override
		public @Nullable ResourceHandler<FluidResource> provideHandler() {
			if (fluidHandlerCache == null || cacheOwner == null || cacheOwner.isRemoved())
				return null;
			return fluidHandlerCache.getCapability();
		}

		@Override
		public boolean isEndpoint() {
			return true;
		}
	}

	public static class OtherPipe extends FlowSource {
		@Nullable WeakReference<FluidTransportBehaviour> cached;

		public OtherPipe(BlockFace location) {
			super(location);
		}

		@Override
		public void manageSource(Level world, BlockEntity networkBE) {
			if (cached != null && cached.get() != null && !cached.get().blockEntity.isRemoved())
				return;
			cached = null;
			FluidTransportBehaviour fluidTransportBehaviour =
				BlockEntityBehaviour.get(world, location.getConnectedPos(), FluidTransportBehaviour.TYPE);
			if (fluidTransportBehaviour != null)
				cached = new WeakReference<>(fluidTransportBehaviour);
		}

		@Override
		public FluidStack provideFluid(Predicate<FluidStack> extractionPredicate) {
			if (cached == null || cached.get() == null)
				return FluidStack.EMPTY;
			FluidTransportBehaviour behaviour = cached.get();
			FluidStack providedOutwardFluid = behaviour.getProvidedOutwardFluid(location.getOppositeFace());
			return extractionPredicate.test(providedOutwardFluid) ? providedOutwardFluid : FluidStack.EMPTY;
		}

		@Override
		public boolean isEndpoint() {
			return false;
		}

	}

	public static class Blocked extends FlowSource {

		public Blocked(BlockFace location) {
			super(location);
		}

		@Override
		public boolean isEndpoint() {
			return false;
		}

	}

}
