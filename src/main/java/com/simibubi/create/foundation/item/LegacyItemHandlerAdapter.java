package com.simibubi.create.foundation.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class LegacyItemHandlerAdapter implements IItemHandlerModifiable {
	private final ResourceHandler<ItemResource> handler;

	private LegacyItemHandlerAdapter(ResourceHandler<ItemResource> handler) {
		this.handler = handler;
	}

	public static LegacyItemHandlerAdapter of(ResourceHandler<ItemResource> handler) {
		return new LegacyItemHandlerAdapter(handler);
	}

	public ResourceHandler<ItemResource> getWrapped() {
		return handler;
	}

	@Override
	public int getSlots() {
		return handler.size();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return ItemUtil.getStack(handler, slot);
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		Slots.set(handler, slot, stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack), stack.getCount());
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return Slots.insert(handler, slot, stack, simulate);
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		return Slots.extract(handler, slot, Math.min(amount, handler.getResource(slot)
			.getMaxStackSize()), simulate);
	}

	@Override
	public int getSlotLimit(int slot) {
		return handler.getCapacityAsInt(slot, ItemResource.EMPTY);
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return handler.isValid(slot, ItemResource.of(stack));
	}
}
