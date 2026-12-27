package com.simibubi.create.content.kinetics.belt.transport;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class ItemHandlerBeltSegment implements ResourceHandler<ItemResource> {

	private final Supplier<@Nullable BeltInventory> source;
	final int offset;
	private final Journal journal = new Journal();

	public ItemHandlerBeltSegment(BeltInventory beltInventory, int offset) {
		this(() -> beltInventory, offset);
	}

	public ItemHandlerBeltSegment(Supplier<@Nullable BeltInventory> source, int offset) {
		this.source = source;
		this.offset = offset;
	}

	private @Nullable TransportedItemStack getStack() {
		BeltInventory beltInventory = source.get();
		return beltInventory == null ? null : beltInventory.getStackAtOffset(offset);
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public ItemResource getResource(int index) {
		TransportedItemStack stackAtOffset = getStack();
		return stackAtOffset == null ? ItemResource.EMPTY : ItemResource.of(stackAtOffset.stack);
	}

	@Override
	public long getAmountAsLong(int index) {
		TransportedItemStack stackAtOffset = getStack();
		return stackAtOffset == null ? 0 : stackAtOffset.stack.getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return Item.ABSOLUTE_MAX_STACK_SIZE;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		BeltInventory beltInventory = source.get();
		if (beltInventory == null || resource.isEmpty() || amount <= 0 || !beltInventory.canInsertAt(offset))
			return 0;
		int inserted = Math.min(amount, resource.getMaxStackSize());
		journal.updateSnapshots(transaction);
		TransportedItemStack newStack = new TransportedItemStack(resource.toStack(inserted));
		newStack.insertedAt = offset;
		newStack.beltPosition = offset + .5f + (beltInventory.beltMovementPositive ? -1 : 1) / 16f;
		newStack.prevBeltPosition = newStack.beltPosition;
		beltInventory.addItem(newStack);
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		BeltInventory beltInventory = source.get();
		if (beltInventory == null)
			return 0;
		TransportedItemStack transported = beltInventory.getStackAtOffset(offset);
		if (transported == null || amount <= 0 || !resource.matches(transported.stack))
			return 0;
		journal.updateSnapshots(transaction);
		int extracted = Math.min(amount, transported.stack.getCount());
		transported.stack.shrink(extracted);
		if (transported.stack.isEmpty())
			beltInventory.toRemove.add(transported);
		return extracted;
	}

	private record State(BeltInventory inventory, @Nullable TransportedItemStack target, ItemStack targetStack,
		List<TransportedItemStack> toInsert, List<TransportedItemStack> toRemove) {
	}

	private class Journal extends SnapshotJournal<State> {

		@Override
		protected State createSnapshot() {
			BeltInventory beltInventory = Objects.requireNonNull(source.get());
			TransportedItemStack target = beltInventory.getStackAtOffset(offset);
			return new State(beltInventory, target, target == null ? ItemStack.EMPTY : target.stack.copy(),
				new ArrayList<>(beltInventory.toInsert), new ArrayList<>(beltInventory.toRemove));
		}

		@Override
		protected void revertToSnapshot(State snapshot) {
			BeltInventory beltInventory = snapshot.inventory();
			if (snapshot.target() != null)
				snapshot.target().stack = snapshot.targetStack()
					.copy();
			beltInventory.toInsert.clear();
			beltInventory.toInsert.addAll(snapshot.toInsert());
			beltInventory.toRemove.clear();
			beltInventory.toRemove.addAll(snapshot.toRemove());
		}

		@Override
		protected void onRootCommit(State originalState) {
			originalState.inventory().belt.notifyUpdate();
		}
	}

}
