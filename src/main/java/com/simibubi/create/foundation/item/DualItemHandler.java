package com.simibubi.create.foundation.item;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

@SuppressWarnings("removal")
public interface DualItemHandler extends IItemHandlerModifiable, ResourceHandler<ItemResource>, IndexModifier<ItemResource> {

	@Override
	@Deprecated
	default int getSlots() {
		return size();
	}

	@Override
	@Deprecated
	default ItemStack getStackInSlot(int slot) {
		return Slots.stack(this, slot);
	}

	@Override
	@Deprecated
	default void setStackInSlot(int slot, ItemStack stack) {
		set(slot, ItemResource.of(stack), stack.getCount());
	}

	@Override
	@Deprecated
	default ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return Slots.insert(this, slot, stack, simulate);
	}

	@Override
	@Deprecated
	default ItemStack extractItem(int slot, int amount, boolean simulate) {
		return Slots.extract(this, slot, Math.min(amount, getResource(slot).getMaxStackSize()), simulate);
	}

	@Override
	@Deprecated
	default int getSlotLimit(int slot) {
		return getCapacityAsInt(slot, ItemResource.EMPTY);
	}

	@Override
	@Deprecated
	default boolean isItemValid(int slot, ItemStack stack) {
		return isValid(slot, ItemResource.of(stack));
	}

}
