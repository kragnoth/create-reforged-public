package com.simibubi.create.api.contraption.storage.fluid;

import java.util.Objects;

import com.google.common.collect.ImmutableMap;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.DualFluidHandler;

import net.createmod.catnip.api.data.Iterate;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@SuppressWarnings("removal")
public class MountedFluidStorageWrapper extends CombinedTankWrapper implements DualFluidHandler {
	public final ImmutableMap<BlockPos, MountedFluidStorage> storages;
	private final ResourceHandler<FluidResource>[] handlers;

	@SuppressWarnings("unchecked")
	public MountedFluidStorageWrapper(ImmutableMap<BlockPos, MountedFluidStorage> storages) {
		super(storages.values().toArray(IFluidHandler[]::new));
		this.storages = storages;
		this.handlers = storages.values().stream()
			.map(MountedFluidStorage::resourceHandler)
			.toArray(ResourceHandler[]::new);
	}

	@Override
	public int size() {
		return tankCount;
	}

	private int storageOf(int index) {
		return getIndexForSlot(Objects.checkIndex(index, tankCount));
	}

	@Override
	public FluidResource getResource(int index) {
		int storage = storageOf(index);
		return handlers[storage].getResource(getSlotFromIndex(index, storage));
	}

	@Override
	public long getAmountAsLong(int index) {
		int storage = storageOf(index);
		return handlers[storage].getAmountAsLong(getSlotFromIndex(index, storage));
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		int storage = storageOf(index);
		return handlers[storage].getCapacityAsLong(getSlotFromIndex(index, storage), resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		int storage = storageOf(index);
		return handlers[storage].isValid(getSlotFromIndex(index, storage), resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		int storage = storageOf(index);
		return handlers[storage].insert(getSlotFromIndex(index, storage), resource, amount, transaction);
	}

	@Override
	public int insert(FluidResource resource, int amount, TransactionContext transaction) {
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		int inserted = 0;
		boolean fittingHandlerFound = false;
		for (boolean searchPass : Iterate.trueAndFalse) {
			for (ResourceHandler<FluidResource> handler : handlers) {
				if (searchPass && !fittingHandlerFound)
					fittingHandlerFound = contains(handler, resource);
				if (searchPass && !fittingHandlerFound)
					continue;
				int insertedIntoCurrent = handler.insert(resource, amount - inserted, transaction);
				inserted += insertedIntoCurrent;
				if (inserted == amount || fittingHandlerFound && (enforceVariety || insertedIntoCurrent != 0))
					return inserted;
			}
		}
		return inserted;
	}

	private static boolean contains(ResourceHandler<FluidResource> handler, FluidResource resource) {
		for (int i = 0; i < handler.size(); i++)
			if (resource.equals(handler.getResource(i)))
				return true;
		return false;
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		int storage = storageOf(index);
		return handlers[storage].extract(getSlotFromIndex(index, storage), resource, amount, transaction);
	}
}
