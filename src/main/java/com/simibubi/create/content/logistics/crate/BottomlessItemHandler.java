package com.simibubi.create.content.logistics.crate;

import java.util.function.Supplier;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BottomlessItemHandler implements ResourceHandler<ItemResource> {

	private final Supplier<ItemStack> suppliedItemStack;

	public BottomlessItemHandler(Supplier<ItemStack> suppliedItemStack) {
		this.suppliedItemStack = suppliedItemStack;
	}

	private ItemStack supplied(int slot) {
		ItemStack stack = slot == 0 ? suppliedItemStack.get() : ItemStack.EMPTY;
		return stack == null ? ItemStack.EMPTY : stack;
	}

	@Override
	public int size() {
		return 2;
	}

	@Override
	public ItemResource getResource(int slot) {
		return ItemResource.of(supplied(slot));
	}

	@Override
	public long getAmountAsLong(int slot) {
		ItemStack stack = supplied(slot);
		return stack.isEmpty() ? 0 : stack.getMaxStackSize();
	}

	@Override
	public long getCapacityAsLong(int slot, ItemResource resource) {
		return resource.isEmpty() ? 64 : resource.getMaxStackSize();
	}

	@Override
	public boolean isValid(int slot, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
		return amount;
	}

	@Override
	public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
		ItemStack stack = supplied(slot);
		return stack.isEmpty() || !resource.matches(stack) ? 0 : Math.min(amount, stack.getMaxStackSize());
	}

}
