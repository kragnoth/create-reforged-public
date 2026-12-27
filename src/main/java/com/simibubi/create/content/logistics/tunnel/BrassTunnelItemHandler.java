package com.simibubi.create.content.logistics.tunnel;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.Clearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class BrassTunnelItemHandler implements ResourceHandler<ItemResource>, Clearable {
	private final BrassTunnelBlockEntity blockEntity;
	private final Journal journal = new Journal();

	public BrassTunnelItemHandler(BrassTunnelBlockEntity be) {
		this.blockEntity = be;
	}

	@Override
	public void clearContent() {
		blockEntity.stackToDistribute = ItemStack.EMPTY;
	}

	private @Nullable ResourceHandler<ItemResource> belt() {
		return blockEntity.hasDistributionBehaviour() ? null : blockEntity.getBeltCapability();
	}

	@Override
	public int size() {
		ResourceHandler<ItemResource> belt = belt();
		return belt != null ? belt.size() : 1;
	}

	@Override
	public ItemResource getResource(int index) {
		ResourceHandler<ItemResource> belt = belt();
		if (belt != null)
			return belt.getResource(index);
		return index == 0 ? ItemResource.of(blockEntity.stackToDistribute) : ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		ResourceHandler<ItemResource> belt = belt();
		if (belt != null)
			return belt.getAmountAsLong(index);
		return index == 0 ? blockEntity.stackToDistribute.getCount() : 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		ResourceHandler<ItemResource> belt = belt();
		if (belt != null)
			return belt.getCapacityAsLong(index, resource);
		return Item.ABSOLUTE_MAX_STACK_SIZE;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0)
			return 0;
		if (!blockEntity.hasDistributionBehaviour()) {
			ResourceHandler<ItemResource> belt = blockEntity.getBeltCapability();
			return belt == null ? 0 : belt.insert(index, resource, amount, transaction);
		}
		if (index != 0 || !blockEntity.canTakeItems() || journal.pending != null)
			return 0;
		int inserted = Math.min(amount, resource.getMaxStackSize());
		journal.updateSnapshots(transaction);
		journal.pending = resource.toStack(inserted);
		return inserted;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		ResourceHandler<ItemResource> belt = blockEntity.getBeltCapability();
		return belt == null ? 0 : belt.extract(index, resource, amount, transaction);
	}

	private class Journal extends SnapshotJournal<ItemStack> {
		private @Nullable ItemStack pending;

		@Override
		protected ItemStack createSnapshot() {
			return pending == null ? ItemStack.EMPTY : pending;
		}

		@Override
		protected void revertToSnapshot(ItemStack snapshot) {
			pending = snapshot.isEmpty() ? null : snapshot;
		}

		@Override
		protected void onRootCommit(ItemStack originalState) {
			if (pending != null)
				blockEntity.setStackToDistribute(pending, null);
			pending = null;
		}
	}
}
