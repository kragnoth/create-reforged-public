package com.simibubi.create.content.equipment.toolbox;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;


import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.item.ItemSlots;

import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.items.ItemStackHandler;

public class ToolboxInventory extends ItemStackHandler {
	public static final int STACKS_PER_COMPARTMENT = 4;
	public static final Codec<ToolboxInventory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		ItemSlots.maxSizeCodec(8 * STACKS_PER_COMPARTMENT).fieldOf("items").forGetter(ItemSlots::fromHandler),
		ItemStack.OPTIONAL_CODEC.listOf().fieldOf("filters").forGetter(toolbox -> toolbox.filters)
	).apply(instance, ToolboxInventory::deserialize));

	public static final StreamCodec<RegistryFriendlyByteBuf, ToolboxInventory> STREAM_CODEC = StreamCodec.composite(
		ItemSlots.STREAM_CODEC, ItemSlots::fromHandler,
		CatnipStreamCodecBuilders.list(ItemStack.OPTIONAL_STREAM_CODEC), toolbox -> toolbox.filters,
		ToolboxInventory::deserialize
	);

	List<ItemStack> filters;
	boolean settling;
	private boolean deferred;
	private final ToolboxBlockEntity blockEntity;

	private boolean limitedMode;

	public ToolboxInventory(ToolboxBlockEntity be) {
		super(8 * STACKS_PER_COMPARTMENT);
		this.blockEntity = be;
		limitedMode = false;
		filters = new ArrayList<>();
		settling = false;
		for (int i = 0; i < 8; i++)
			filters.add(ItemStack.EMPTY);
	}

	public void inLimitedMode(Consumer<ToolboxInventory> action) {
		limitedMode = true;
		action.accept(this);
		limitedMode = false;
	}

	public void settle(int compartment) {
		int totalCount = 0;
		boolean valid = true;
		boolean shouldBeEmpty = false;
		ItemStack sample = ItemStack.EMPTY;

		for (int i = 0; i < STACKS_PER_COMPARTMENT; i++) {
			ItemStack stackInSlot = getStackInSlot(compartment * STACKS_PER_COMPARTMENT + i);
			totalCount += stackInSlot.getCount();
			if (!shouldBeEmpty)
				shouldBeEmpty = stackInSlot.isEmpty() || stackInSlot.getCount() != stackInSlot.getMaxStackSize();
			else if (!stackInSlot.isEmpty()) {
				valid = false;
				sample = stackInSlot;
			}
		}

		if (valid)
			return;

		settling = true;
		if (!sample.isStackable()) {
			for (int i = 0; i < STACKS_PER_COMPARTMENT; i++) {
				if (!getStackInSlot(compartment * STACKS_PER_COMPARTMENT + i).isEmpty())
					continue;
				for (int j = i + 1; j < STACKS_PER_COMPARTMENT; j++) {
					ItemStack stackInSlot = getStackInSlot(compartment * STACKS_PER_COMPARTMENT + j);
					if (stackInSlot.isEmpty())
						continue;
					setStackInSlot(compartment * STACKS_PER_COMPARTMENT + i, stackInSlot);
					setStackInSlot(compartment * STACKS_PER_COMPARTMENT + j, ItemStack.EMPTY);
					break;
				}
			}
		} else {
			for (int i = 0; i < STACKS_PER_COMPARTMENT; i++) {
				ItemStack copy = totalCount <= 0 ? ItemStack.EMPTY
					: sample.copyWithCount(Math.min(totalCount, sample.getMaxStackSize()));
				setStackInSlot(compartment * STACKS_PER_COMPARTMENT + i, copy);
				totalCount -= copy.getCount();
			}
		}
		settling = false;
		notifyUpdate();
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		if (!stack.getItem().canFitInsideContainerItems())
			return false;

		if (slot < 0 || slot >= getSlots())
			return false;
		int compartment = slot / STACKS_PER_COMPARTMENT;
		ItemStack filter = filters.get(compartment);
		if (limitedMode && filter.isEmpty())
			return false;
		if (filter.isEmpty() || ToolboxInventory.canItemsShareCompartment(filter, stack))
			return super.isItemValid(slot, stack);
		return false;
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {
		super.setStackInSlot(slot, stack);
		int compartment = slot / STACKS_PER_COMPARTMENT;
		if (!stack.isEmpty() && filters.get(compartment)
			.isEmpty()) {
			filters.set(compartment, stack.copyWithCount(1));
			notifyUpdate();
		}
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		ItemStack insertItem = super.insertItem(slot, stack, simulate);
		if (insertItem.getCount() != stack.getCount()) {
			int compartment = slot / STACKS_PER_COMPARTMENT;
			if (!stack.isEmpty() && filters.get(compartment)
				.isEmpty()) {
				filters.set(compartment, stack.copyWithCount(1));
				notifyUpdate();
			}
		}
		return insertItem;
	}

	@Override
	public void serialize(ValueOutput output) {
		super.serialize(output);
		output.store("Compartments", ItemStack.OPTIONAL_CODEC.listOf(), filters);
	}

	@Override
	protected void onContentsChanged(int slot) {
		if (deferred)
			return;
		if (!settling && (blockEntity == null || blockEntity.getLevel() == null || !blockEntity.getLevel()
			.isClientSide()))
			settle(slot / STACKS_PER_COMPARTMENT);
		notifyUpdate();
		super.onContentsChanged(slot);
	}

	@Override
	public void deserialize(ValueInput input) {
		filters = new ArrayList<>(input.read("Compartments", ItemStack.OPTIONAL_CODEC.listOf())
			.orElse(List.of()));
		while (filters.size() < 8)
			filters.add(ItemStack.EMPTY);
		stacks.replaceAll(stack -> ItemStack.EMPTY);
		super.deserialize(input);
	}

	void copyFrom(ToolboxInventory other) {
		filters = copy(other.filters);
		for (int i = 0; i < stacks.size(); i++)
			stacks.set(i, other.stacks.get(i)
				.copy());
		notifyUpdate();
	}

	ToolboxInventory isolatedCopy() {
		ToolboxInventory copy = new ToolboxInventory(null);
		copy.copyFrom(this);
		return copy;
	}

	private static List<ItemStack> copy(List<ItemStack> stacks) {
		List<ItemStack> copy = new ArrayList<>(stacks.size());
		for (ItemStack stack : stacks)
			copy.add(stack.copy());
		return copy;
	}

	class Access extends SnapshotJournal<Access.Snapshot> implements ResourceHandler<ItemResource> {

		record Snapshot(List<ItemStack> stacks, List<ItemStack> filters) {}

		@Override
		public int size() {
			return getSlots();
		}

		@Override
		public ItemResource getResource(int index) {
			return ItemResource.of(getStackInSlot(index));
		}

		@Override
		public long getAmountAsLong(int index) {
			return getStackInSlot(index).getCount();
		}

		@Override
		public long getCapacityAsLong(int index, ItemResource resource) {
			return resource.isEmpty() ? getSlotLimit(index) : getStackLimit(index, resource.toStack());
		}

		@Override
		public boolean isValid(int index, ItemResource resource) {
			return !resource.isEmpty() && isItemValid(index, resource.toStack());
		}

		@Override
		public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (resource.isEmpty() || amount <= 0)
				return 0;
			int inserted = amount - insertItem(index, resource.toStack(amount), true).getCount();
			if (inserted <= 0)
				return 0;
			updateSnapshots(transaction);
			stacks.set(index, stacks.get(index)
				.copy());
			deferred = true;
			insertItem(index, resource.toStack(inserted), false);
			deferred = false;
			return inserted;
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (resource.isEmpty() || amount <= 0 || !resource.matches(getStackInSlot(index)))
				return 0;
			updateSnapshots(transaction);
			deferred = true;
			int extracted = extractItem(index, amount, false).getCount();
			deferred = false;
			return extracted;
		}

		@Override
		protected Snapshot createSnapshot() {
			return new Snapshot(new ArrayList<>(stacks), new ArrayList<>(filters));
		}

		@Override
		protected void revertToSnapshot(Snapshot snapshot) {
			for (int i = 0; i < stacks.size(); i++)
				stacks.set(i, snapshot.stacks.get(i));
			filters = snapshot.filters;
		}

		@Override
		protected void onRootCommit(Snapshot original) {
			for (int i = 0; i < 8; i++)
				settle(i);
			notifyUpdate();
		}
	}

	public ItemStack distributeToCompartment(ItemStack stack, int compartment, boolean simulate) {
		if (stack.isEmpty())
			return stack;
		if (filters.get(compartment)
			.isEmpty())
			return stack;

		for (int i = STACKS_PER_COMPARTMENT - 1; i >= 0; i--) {
			int slot = compartment * STACKS_PER_COMPARTMENT + i;
			stack = insertItem(slot, stack, simulate);
			if (stack.isEmpty())
				return ItemStack.EMPTY;
		}

		return stack;
	}

	public ItemStack takeFromCompartment(int amount, int compartment, boolean simulate) {
		if (amount == 0)
			return ItemStack.EMPTY;

		int remaining = amount;
		ItemStack lastValid = ItemStack.EMPTY;

		for (int i = STACKS_PER_COMPARTMENT - 1; i >= 0; i--) {
			int slot = compartment * STACKS_PER_COMPARTMENT + i;
			ItemStack extracted = extractItem(slot, remaining, simulate);
			remaining -= extracted.getCount();
			if (!extracted.isEmpty())
				lastValid = extracted;
			if (remaining == 0)
				return lastValid.copyWithCount(amount);
		}

		if (remaining == amount)
			return ItemStack.EMPTY;

		return lastValid.copyWithCount(amount - remaining);
	}

	public static ItemStack cleanItemNBT(ItemStack stack) {
		if (stack.is(AllItems.BELT_CONNECTOR.get()))
			stack.remove(AllDataComponents.BELT_FIRST_SHAFT.get());
		return stack;
	}

	public static boolean canItemsShareCompartment(ItemStack stack1, ItemStack stack2) {
		if (!stack1.isStackable() && !stack2.isStackable() && stack1.isDamageableItem() && stack2.isDamageableItem())
			return stack1.getItem() == stack2.getItem();
		if (stack1.is(AllItems.BELT_CONNECTOR.get()) && stack2.is(AllItems.BELT_CONNECTOR.get()))
			return true;
		return ItemStack.isSameItemSameComponents(stack1, stack2);
	}

	private void notifyUpdate() {
		if (blockEntity != null && !deferred)
			blockEntity.notifyUpdate();
	}

	private static ToolboxInventory deserialize(ItemSlots slots, List<ItemStack> filters) {
		ToolboxInventory inventory = new ToolboxInventory(null);
		inventory.settling = true;
		slots.forEach(inventory::setStackInSlot);
		inventory.settling = false;
		inventory.filters = new ArrayList<>(filters);
		return inventory;
	}

	@Override
	public final boolean equals(Object o) {
		return o instanceof ToolboxInventory that && ItemStack.listMatches(filters, that.filters)
			&& ItemStack.listMatches(stacks, that.stacks);
	}

	@Override
	public int hashCode() {
		return 31 * ItemStack.hashStackList(filters) + ItemStack.hashStackList(stacks);
	}
}
