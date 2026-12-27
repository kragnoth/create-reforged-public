package com.simibubi.create.content.logistics.depot;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class DepotItemHandler implements ResourceHandler<ItemResource> {

	private static final int MAIN_SLOT = 0;
	private final DepotBehaviour behaviour;
	private final HeldJournal journal = new HeldJournal();

	public DepotItemHandler(DepotBehaviour behaviour) {
		this.behaviour = behaviour;
	}

	@Override
	public int size() {
		return 9;
	}

	@Override
	public ItemResource getResource(int index) {
		if (index == MAIN_SLOT)
			return ItemResource.of(behaviour.getHeldItemStack());
		return behaviour.processingOutputBuffer.getResource(index - 1);
	}

	@Override
	public long getAmountAsLong(int index) {
		if (index == MAIN_SLOT)
			return behaviour.getHeldItemStack()
				.getCount();
		return behaviour.processingOutputBuffer.getAmountAsLong(index - 1);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		if (index != MAIN_SLOT)
			return behaviour.processingOutputBuffer.getCapacityAsLong(index - 1, resource);
		int max = behaviour.maxStackSize.get();
		return max == 0 ? Item.ABSOLUTE_MAX_STACK_SIZE : max;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return index == MAIN_SLOT && behaviour.isItemValid(resource.toStack());
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != MAIN_SLOT || resource.isEmpty() || amount <= 0)
			return 0;
		if (!behaviour.getHeldItemStack()
			.isEmpty() && !behaviour.canMergeItems())
			return 0;
		if (!behaviour.isOutputEmpty() && !behaviour.canMergeItems())
			return 0;

		ItemStack stack = resource.toStack(amount);
		ItemStack remainder = behaviour.insert(new TransportedItemStack(stack), true, false);
		int inserted = amount - remainder.getCount();
		if (inserted <= 0)
			return 0;

		journal.updateSnapshots(transaction);
		behaviour.insert(new TransportedItemStack(resource.toStack(inserted)), false, false);
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != MAIN_SLOT)
			return behaviour.processingOutputBuffer.extract(index - 1, resource, amount, transaction);

		TransportedItemStack held = behaviour.heldItem;
		if (held == null || amount <= 0 || !resource.matches(held.stack))
			return 0;

		journal.updateSnapshots(transaction);
		ItemStack stack = held.stack.copy();
		int extracted = Math.min(amount, stack.getCount());
		stack.shrink(extracted);
		TransportedItemStack updated = copyOf(held);
		updated.stack = stack;
		behaviour.heldItem = stack.isEmpty() ? null : updated;
		return extracted;
	}

	private static TransportedItemStack copyOf(TransportedItemStack held) {
		TransportedItemStack copy = held.copy();
		copy.locked = held.locked;
		copy.lockedExternally = held.lockedExternally;
		return copy;
	}

	private record HeldState(@Nullable TransportedItemStack held, List<TransportedItemStack> incoming) {
	}

	private class HeldJournal extends SnapshotJournal<HeldState> {

		@Override
		protected HeldState createSnapshot() {
			TransportedItemStack held = behaviour.heldItem;
			return new HeldState(held == null ? null : copyOf(held), behaviour.incoming.stream()
				.map(TransportedItemStack::copy)
				.toList());
		}

		@Override
		protected void revertToSnapshot(HeldState snapshot) {
			behaviour.heldItem = snapshot.held() == null ? null : copyOf(snapshot.held());
			behaviour.incoming = new ArrayList<>(snapshot.incoming());
		}

		@Override
		protected void onRootCommit(HeldState originalState) {
			boolean playSound = originalState.held() == null && behaviour.heldItem != null;
			if (playSound) {
				behaviour.playInsertSound(behaviour.heldItem.insertedFrom);
				behaviour.onHeldInserted.accept(behaviour.heldItem.stack);
			}
			behaviour.blockEntity.notifyUpdate();
		}
	}

}
