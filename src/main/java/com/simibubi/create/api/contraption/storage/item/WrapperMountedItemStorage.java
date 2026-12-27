package com.simibubi.create.api.contraption.storage.item;

import com.simibubi.create.foundation.item.Slots;
import org.jetbrains.annotations.NotNull;

import org.jspecify.annotations.Nullable;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.transfer.IndexModifier;

public abstract class WrapperMountedItemStorage<T extends IItemHandlerModifiable> extends MountedItemStorage {
	protected final T wrapped;
	private final @Nullable ResourceHandler<ItemResource> handler;

	@SuppressWarnings("unchecked")
	protected WrapperMountedItemStorage(MountedItemStorageType<?> type, T wrapped) {
		this(type, wrapped, wrapped instanceof ResourceHandler<?> ? (ResourceHandler<ItemResource>) wrapped : null);
	}

	protected WrapperMountedItemStorage(MountedItemStorageType<?> type, T wrapped, @Nullable ResourceHandler<ItemResource> handler) {
		super(type);
		this.wrapped = wrapped;
		this.handler = handler;
	}

	@Override
	public int size() {
		return handler == null || old.size() ? super.size() : handler.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return handler == null || old.contents() ? super.getResource(index) : handler.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return handler == null || old.contents() ? super.getAmountAsLong(index) : handler.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return handler == null || old.capacity() ? super.getCapacityAsLong(index, resource)
			: handler.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return handler == null || old.valid() ? super.isValid(index, resource) : handler.isValid(index, resource);
	}

	@Override
	public void set(int index, ItemResource resource, int amount) {
		if (!(handler instanceof IndexModifier<?>) || old.set())
			super.set(index, resource, amount);
		else
			Slots.set(handler, index, resource, amount);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return handler == null || old.insert() ? super.insert(index, resource, amount, transaction)
			: handler.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return handler == null || old.extract() ? super.extract(index, resource, amount, transaction)
			: handler.extract(index, resource, amount, transaction);
	}

	@Override
	@Deprecated
	public void setStackInSlot(int slot, @NotNull ItemStack stack) {
		this.wrapped.setStackInSlot(slot, stack);
	}

	@Override
	@Deprecated
	public int getSlots() {
		return this.wrapped.getSlots();
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack getStackInSlot(int slot) {
		return this.wrapped.getStackInSlot(slot);
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
		return this.wrapped.insertItem(slot, stack, simulate);
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		return this.wrapped.extractItem(slot, amount, simulate);
	}

	@Override
	@Deprecated
	public int getSlotLimit(int slot) {
		return this.wrapped.getSlotLimit(slot);
	}

	@Override
	@Deprecated
	public boolean isItemValid(int slot, @NotNull ItemStack stack) {
		return this.wrapped.isItemValid(slot, stack);
	}

	@Deprecated
	public static ItemStackHandler copyToItemStackHandler(IItemHandler handler) {
		ItemStackHandler copy = new ItemStackHandler(handler.getSlots());
		for (int i = 0; i < handler.getSlots(); i++) {
			copy.setStackInSlot(i, handler.getStackInSlot(i).copy());
		}
		return copy;
	}
}
