package com.simibubi.create.foundation.item;

import java.util.List;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ItemHelper {

	public static boolean canItemStackAmountsStack(ItemStack a, ItemStack b) {
		return ItemStack.isSameItemSameComponents(a, b) && a.getCount() + b.getCount() <= a.getMaxStackSize();
	}

	public static boolean sameItem(ItemStack a, ItemStack b) {
		return !a.isEmpty() && a.is(b.getItem());
	}

	public static void addToList(ItemStack stack, List<ItemStack> stacks) {
		for (ItemStack s : stacks) {
			if (!ItemStack.isSameItemSameComponents(stack, s))
				continue;
			int transferred = Math.min(s.getMaxStackSize() - s.getCount(), stack.getCount());
			s.grow(transferred);
			stack.shrink(transferred);
		}
		if (stack.getCount() > 0)
			stacks.add(stack);
	}

	public static void dropContents(Level level, BlockPos pos, ResourceHandler<ItemResource> handler) {
		for (int i = 0; i < handler.size(); i++) {
			ItemResource resource = handler.getResource(i);
			int amount = handler.getAmountAsInt(i);
			if (resource.isEmpty() || amount <= 0)
				continue;
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), resource.toStack(amount));
		}
	}

	public static int calcRedstoneFromInventory(ResourceHandler<ItemResource> inv) {
		if (inv == null)
			return 0;
		int slots = inv.size();
		if (slots == 0)
			return 0;
		float fullness = 0;
		int used = 0;
		for (int slot = 0; slot < slots; slot++) {
			ItemResource resource = inv.getResource(slot);
			int amount = inv.getAmountAsInt(slot);
			if (resource.isEmpty() || amount <= 0)
				continue;
			long limit = inv.getCapacityAsLong(slot, resource);
			if (limit <= 0)
				continue;
			fullness += Math.min(1f, (float) amount / Math.min(resource.getMaxStackSize(), limit));
			used++;
		}
		if (used == 0)
			return 0;
		fullness /= slots;
		return Mth.floor(fullness * 14) + 1;
	}


	public static enum ExtractionCountMode {
		EXACTLY, UPTO
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test, boolean simulate) {
		return extract(inv, test, ExtractionCountMode.UPTO, Item.ABSOLUTE_MAX_STACK_SIZE, simulate);
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test, int exactAmount,
		boolean simulate) {
		return extract(inv, test, ExtractionCountMode.EXACTLY, exactAmount, simulate);
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test,
		ExtractionCountMode mode, int amount, boolean simulate) {
		try (Transaction tx = Transaction.open(null)) {
			ItemStack extracted = extract(inv, test, mode, amount, tx);
			if (!simulate)
				tx.commit();
			return extracted;
		}
	}

	public static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test,
		ExtractionCountMode mode, int amount, TransactionContext transaction) {
		if (amount <= 0)
			return ItemStack.EMPTY;
		boolean exact = mode == ExtractionCountMode.EXACTLY;
		Predicate<ItemStack> currentTest = test;

		while (true) {
			try (Transaction tx = Transaction.open(transaction)) {
				ItemStack extracting = ItemStack.EMPTY;
				boolean potentialOtherMatch = false;
				int limit = amount;

				for (int slot = 0; slot < inv.size(); slot++) {
					ItemResource resource = inv.getResource(slot);
					int inSlot = inv.getAmountAsInt(slot);
					if (resource.isEmpty() || inSlot <= 0)
						continue;
					if (!extracting.isEmpty() && !resource.matches(extracting)) {
						if (exact && !potentialOtherMatch && currentTest.test(resource.toStack(1)))
							potentialOtherMatch = true;
						continue;
					}
					if (extracting.isEmpty()) {
						if (!currentTest.test(resource.toStack(Math.min(inSlot, resource.getMaxStackSize()))))
							continue;
						limit = Math.min(amount, resource.getMaxStackSize());
					}
					int toTake = Math.min(limit - extracting.getCount(), inSlot);
					int taken = inv.extract(slot, resource, toTake, tx);
					if (taken <= 0)
						continue;
					if (extracting.isEmpty())
						extracting = resource.toStack(taken);
					else
						extracting.grow(taken);
					if (extracting.getCount() >= limit)
						break;
				}

				if (exact && extracting.getCount() < amount) {
					if (extracting.isEmpty() || !potentialOtherMatch)
						return ItemStack.EMPTY;
					ItemStack blackListed = extracting.copy();
					currentTest = currentTest.and(i -> !ItemStack.isSameItemSameComponents(i, blackListed));
					continue;
				}

				tx.commit();
				return extracting;
			}
		}
	}

	public static ItemStack insertItemStacked(@Nullable ResourceHandler<ItemResource> inv, ItemStack stack,
		boolean simulate) {
		if (inv == null || stack.isEmpty())
			return stack;
		try (Transaction tx = Transaction.open(null)) {
			int inserted = ResourceHandlerUtil.insertStacking(inv, ItemResource.of(stack), stack.getCount(), tx);
			if (!simulate)
				tx.commit();
			return inserted == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
		}
	}

	public static ItemStack insertItemStacked(ResourceHandler<ItemResource> inv, ItemStack stack,
		TransactionContext transaction) {
		if (stack.isEmpty())
			return stack;
		int inserted = ResourceHandlerUtil.insertStacking(inv, ItemResource.of(stack), stack.getCount(), transaction);
		return inserted == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
	}

	public static ItemStack fromItemEntity(Entity entityIn) {
		if (!entityIn.isAlive())
			return ItemStack.EMPTY;
		if (entityIn instanceof com.simibubi.create.content.logistics.box.PackageEntity packageEntity)
			return packageEntity.getBox();
		return entityIn instanceof ItemEntity itemEntity ? itemEntity.getItem() : ItemStack.EMPTY;
	}

	public static ItemStack limitCountToMaxStackSize(ItemStack stack, boolean simulate) {
		int count = stack.getCount();
		int max = stack.getMaxStackSize();
		if (count <= max)
			return ItemStack.EMPTY;
		ItemStack remainder = stack.copyWithCount(count - max);
		if (!simulate)
			stack.setCount(max);
		return remainder;
	}


	public static void fillItemStackHandler(ItemContainerContents contents, ItemStackHandler inv) {
		List<ItemStack> itemStacks = contents.allItemsCopyStream().toList();
		for (int i = 0; i < itemStacks.size() && i < inv.getSlots(); i++)
			inv.setStackInSlot(i, itemStacks.get(i));
	}

	public static ItemContainerContents containerContentsFromHandler(ItemStackHandler handler) {
		List<ItemStack> stacks = new java.util.ArrayList<>(handler.getSlots());
		for (int i = 0; i < handler.getSlots(); i++)
			stacks.add(handler.getStackInSlot(i));
		return ItemContainerContents.fromItems(stacks);
	}

	public static List<ItemStack> getNonEmptyStacks(ItemStackHandler handler) {
		List<ItemStack> stacks = new java.util.ArrayList<>();
		for (int i = 0; i < handler.getSlots(); i++) {
			ItemStack stack = handler.getStackInSlot(i);
			if (!stack.isEmpty())
				stacks.add(stack);
		}
		return stacks;
	}

}
