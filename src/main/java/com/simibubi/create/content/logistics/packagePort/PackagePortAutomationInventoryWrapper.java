package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PackagePortAutomationInventoryWrapper implements ResourceHandler<ItemResource> {
	private final ResourceHandler<ItemResource> wrapped;
	private final PackagePortBlockEntity ppbe;

	public PackagePortAutomationInventoryWrapper(ResourceHandler<ItemResource> wrapped, PackagePortBlockEntity ppbe) {
		this.wrapped = wrapped;
		this.ppbe = ppbe;
	}

	@Override
	public int size() {
		return wrapped.size();
	}

	@Override
	public ItemResource getResource(int index) {
		return wrapped.getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return wrapped.getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return wrapped.getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return wrapped.isValid(index, resource);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || !PackageItem.isPackage(resource.toStack(1)))
			return 0;
		String filterString = ppbe.getFilterString();
		if (filterString != null && PackageItem.matchAddress(resource.toStack(1), filterString))
			return 0;
		return wrapped.insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || !PackageItem.isPackage(resource.toStack(1)))
			return 0;
		String filterString = ppbe.getFilterString();
		if (filterString == null || !PackageItem.matchAddress(resource.toStack(1), filterString))
			return 0;
		return wrapped.extract(index, resource, amount, transaction);
	}
}
