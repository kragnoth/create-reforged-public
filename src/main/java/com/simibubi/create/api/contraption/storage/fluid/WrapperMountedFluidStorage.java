package com.simibubi.create.api.contraption.storage.fluid;

import org.jspecify.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public abstract class WrapperMountedFluidStorage<T extends IFluidHandler> extends MountedFluidStorage {
	protected final T wrapped;
	private final @Nullable ResourceHandler<FluidResource> handler;

	@SuppressWarnings("unchecked")
	protected WrapperMountedFluidStorage(MountedFluidStorageType<?> type, T wrapped) {
		super(type);
		this.wrapped = wrapped;
		this.handler = wrapped instanceof ResourceHandler<?> ? (ResourceHandler<FluidResource>) wrapped : null;
	}

	@Override
	public int size() {
		return handler == null || old.size() ? super.size() : handler.size();
	}

	@Override
	public FluidResource getResource(int index) {
		return handler == null || old.contents() ? super.getResource(index) : handler.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return handler == null || old.contents() ? super.getAmountAsLong(index) : handler.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return handler == null || old.capacity() ? super.getCapacityAsLong(index, resource)
			: handler.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return handler == null || old.valid() ? super.isValid(index, resource) : handler.isValid(index, resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return handler == null || old.insert() ? super.insert(index, resource, amount, transaction)
			: handler.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return handler == null || old.extract() ? super.extract(index, resource, amount, transaction)
			: handler.extract(index, resource, amount, transaction);
	}

	@Override
	@Deprecated
	public int getTanks() {
		return this.wrapped.getTanks();
	}

	@Override
	@Deprecated
	@NotNull
	public FluidStack getFluidInTank(int tank) {
		return this.wrapped.getFluidInTank(tank);
	}

	@Override
	@Deprecated
	public int getTankCapacity(int tank) {
		return this.wrapped.getTankCapacity(tank);
	}

	@Override
	@Deprecated
	public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
		return this.wrapped.isFluidValid(tank, stack);
	}

	@Override
	@Deprecated
	public int fill(FluidStack resource, FluidAction action) {
		return this.wrapped.fill(resource, action);
	}

	@Override
	@Deprecated
	@NotNull
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return this.wrapped.drain(resource, action);
	}

	@Override
	@Deprecated
	@NotNull
	public FluidStack drain(int maxDrain, FluidAction action) {
		return this.wrapped.drain(maxDrain, action);
	}
}
