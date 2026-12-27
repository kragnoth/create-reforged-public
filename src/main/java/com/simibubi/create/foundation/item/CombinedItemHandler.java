package com.simibubi.create.foundation.item;

import java.util.Objects;

import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@SuppressWarnings("removal")
public class CombinedItemHandler extends CombinedInvWrapper implements DualItemHandler {
	private final ResourceHandler<ItemResource>[] handlers;
	private final int[] slotToHandler;
	private final int[] slotOffsets;

	public CombinedItemHandler(IItemHandlerModifiable... handlers) {
		super(handlers);
		this.handlers = Slots.arrayItemResource(handlers.length);
		this.slotToHandler = new int[slotCount];
		this.slotOffsets = new int[handlers.length];
		for (int i = 0; i < handlers.length; i++) {
			this.handlers[i] = ItemHandlerResourceAdapter.of(handlers[i]);
			slotOffsets[i] = i == 0 ? 0 : baseIndex[i - 1];
			for (int slot = slotOffsets[i]; slot < baseIndex[i]; slot++)
				slotToHandler[slot] = i;
		}
	}

	@Override
	protected int getIndexForSlot(int slot) {
		return slot < 0 || slot >= slotToHandler.length ? -1 : slotToHandler[slot];
	}

	@Override
	protected int getSlotFromIndex(int slot, int index) {
		return index < 0 || index >= slotOffsets.length ? slot : slot - slotOffsets[index];
	}

	@Override
	public int size() {
		return slotCount;
	}

	private int handlerOf(int index) {
		return slotToHandler[Objects.checkIndex(index, slotCount)];
	}

	@Override
	public ItemResource getResource(int index) {
		int handler = handlerOf(index);
		return handlers[handler].getResource(index - slotOffsets[handler]);
	}

	@Override
	public long getAmountAsLong(int index) {
		int handler = handlerOf(index);
		return handlers[handler].getAmountAsLong(index - slotOffsets[handler]);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		int handler = handlerOf(index);
		return handlers[handler].getCapacityAsLong(index - slotOffsets[handler], resource);
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		int handler = handlerOf(index);
		return handlers[handler].isValid(index - slotOffsets[handler], resource);
	}

	@Override
	public void set(int index, ItemResource resource, int amount) {
		int handler = handlerOf(index);
		Slots.set(handlers[handler], index - slotOffsets[handler], resource, amount);
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		int handler = handlerOf(index);
		return handlers[handler].insert(index - slotOffsets[handler], resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		int handler = handlerOf(index);
		return handlers[handler].extract(index - slotOffsets[handler], resource, amount, transaction);
	}
}
