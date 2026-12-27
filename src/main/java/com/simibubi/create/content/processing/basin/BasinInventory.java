package com.simibubi.create.content.processing.basin;

import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BasinInventory extends SmartInventory {

	private final BasinBlockEntity basin;

	public boolean packagerMode;

	public BasinInventory(int slots, BasinBlockEntity be) {
		super(slots, be, Item.ABSOLUTE_MAX_STACK_SIZE, true);
		this.basin = be;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (!packagerMode) {
			int firstFreeSlot = -1;
			for (int i = 0; i < size(); i++) {
				ItemResource inSlot = getResource(i);
				if (i != index && !inSlot.isEmpty() && inSlot.equals(resource))
					return 0;
				if (inSlot.isEmpty() && firstFreeSlot == -1)
					firstFreeSlot = i;
			}
			if (getResource(index).isEmpty() && firstFreeSlot != index)
				return 0;
		}
		return super.insert(index, resource, amount, transaction);
	}

	@Override
	protected void onContentsChanged(int index, ItemStack previousContents) {
		super.onContentsChanged(index, previousContents);
		basin.notifyChangeOfContents();
	}

}
