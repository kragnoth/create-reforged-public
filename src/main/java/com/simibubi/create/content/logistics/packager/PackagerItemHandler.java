package com.simibubi.create.content.logistics.packager;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class PackagerItemHandler implements ResourceHandler<ItemResource> {

	private final PackagerBlockEntity blockEntity;
	private final Journal journal = new Journal();
	private ItemStack pendingUnwrap = ItemStack.EMPTY;

	public PackagerItemHandler(PackagerBlockEntity blockEntity) {
		this.blockEntity = blockEntity;
	}

	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? blockEntity.heldBox : ItemStack.EMPTY;
	}

	public void setStackInSlot(int slot, ItemStack stack) {
		if (slot != 0)
			return;
		blockEntity.heldBox = stack;
		blockEntity.notifyUpdate();
	}

	@Override
	public int size() {
		return 1;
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
		return 1;
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return PackageItem.isPackage(resource.toStack());
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || resource.isEmpty() || amount <= 0)
			return 0;
		if (!blockEntity.heldBox.isEmpty() || !blockEntity.queuedExitingPackages.isEmpty() || !pendingUnwrap.isEmpty())
			return 0;
		ItemStack stack = resource.toStack(1);
		if (!PackageItem.isPackage(stack))
			return 0;
		if (!blockEntity.unwrapBox(stack, true))
			return 0;
		journal.updateSnapshots(transaction);
		pendingUnwrap = stack;
		return 1;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		ItemStack box = blockEntity.heldBox;
		if (index != 0 || amount <= 0 || box.isEmpty() || blockEntity.animationTicks != 0 || !resource.matches(box))
			return 0;
		int extracted = Math.min(amount, box.getCount());
		journal.updateSnapshots(transaction);
		blockEntity.heldBox = box.copyWithCount(box.getCount() - extracted);
		return extracted;
	}

	private record Snapshot(ItemStack heldBox, ItemStack pending) {}

	private class Journal extends SnapshotJournal<Snapshot> {

		@Override
		protected Snapshot createSnapshot() {
			return new Snapshot(blockEntity.heldBox, pendingUnwrap);
		}

		@Override
		protected void revertToSnapshot(Snapshot snapshot) {
			blockEntity.heldBox = snapshot.heldBox();
			pendingUnwrap = snapshot.pending();
		}

		@Override
		protected void onRootCommit(Snapshot originalState) {
			ItemStack box = pendingUnwrap;
			pendingUnwrap = ItemStack.EMPTY;
			if (!box.isEmpty()) {
				blockEntity.unwrapBox(box, false);
				blockEntity.triggerStockCheck();
			}
			blockEntity.notifyUpdate();
		}
	}

}
