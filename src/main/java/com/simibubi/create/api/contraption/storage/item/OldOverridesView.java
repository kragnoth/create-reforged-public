package com.simibubi.create.api.contraption.storage.item;

import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

record OldOverridesView(MountedItemStorage storage) implements ResourceHandler<ItemResource>, IndexModifier<ItemResource> {
	@Override
	@SuppressWarnings("deprecation")
	public int size() {
		return storage.old.size() ? storage.getSlots() : storage.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return storage.old.contents() ? storage.oldMethods().getResource(index) : storage.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return storage.old.contents() ? storage.oldMethods().getAmountAsLong(index) : storage.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return storage.old.capacity() ? storage.oldMethods().getCapacityAsLong(index, resource) : storage.getCapacityAsLong(index, resource);
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isValid(int index, ItemResource resource) {
		return storage.old.valid() ? storage.isItemValid(index, resource.toStack()) : storage.isValid(index, resource);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void set(int index, ItemResource resource, int amount) {
		if (storage.old.set())
			storage.setStackInSlot(index, resource.toStack(amount));
		else
			storage.set(index, resource, amount);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return storage.old.insert() ? storage.oldMethods().insert(index, resource, amount, transaction)
			: storage.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return storage.old.extract() ? storage.oldMethods().extract(index, resource, amount, transaction)
			: storage.extract(index, resource, amount, transaction);
	}
}
