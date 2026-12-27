package com.simibubi.create.api.contraption.storage.item;

import com.mojang.serialization.Codec;
import com.simibubi.create.foundation.item.DualItemHandler;
import com.simibubi.create.foundation.item.ItemSlots;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class MountedItemStacks extends ItemStacksResourceHandler implements DualItemHandler {
	public static final Codec<MountedItemStacks> CODEC = Codec.lazyInitialized(() -> ItemSlots.CODEC
		.xmap(MountedItemStacks::fromSlots, MountedItemStacks::toSlots));

	public MountedItemStacks(int size) {
		super(size);
	}

	public static MountedItemStacks copyOf(ResourceHandler<ItemResource> handler) {
		MountedItemStacks copy = new MountedItemStacks(handler.size());
		for (int i = 0; i < copy.size(); i++) {
			ItemResource resource = handler.getResource(i);
			if (!resource.isEmpty())
				copy.stacks.set(i, resource.toStack(handler.getAmountAsInt(i)));
		}
		return copy;
	}

	private static MountedItemStacks fromSlots(ItemSlots slots) {
		MountedItemStacks items = new MountedItemStacks(slots.getSize());
		slots.forEach(items.stacks::set);
		return items;
	}

	private ItemSlots toSlots() {
		ItemSlots slots = new ItemSlots();
		slots.setSize(size());
		for (int i = 0; i < size(); i++)
			slots.set(i, stacks.get(i)
				.copy());
		return slots;
	}

	@Override
	@Deprecated
	public ItemStack getStackInSlot(int slot) {
		return stacks.get(slot);
	}

	@Override
	@Deprecated
	public void setStackInSlot(int slot, ItemStack stack) {
		ItemStack previous = stacks.set(slot, stack);
		onContentsChanged(slot, previous);
	}

}
