package com.simibubi.create.foundation.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.resource.ResourceStack;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@SuppressWarnings("removal")
public class ItemHandlerResourceAdapter implements ResourceHandler<ItemResource> {
	private static final String TRANSACTIONS = "net.neoforged.neoforge.transfer.transaction.TransactionManager";
	private static final Set<Class<?>> WARNED = ConcurrentHashMap.newKeySet();

	protected IItemHandler wrapped;
	private final Int2ObjectMap<SlotJournal> journals = new Int2ObjectOpenHashMap<>();
	private final Int2ObjectMap<ResourceStack<ItemResource>> pending = new Int2ObjectOpenHashMap<>();
	private final List<ItemStack> withoutSpace = new ArrayList<>();
	private final RootCommitJournal transferred = new RootCommitJournal(this::onTransferred);
	private boolean writeOnCommit;

	public ItemHandlerResourceAdapter(IItemHandler wrapped) {
		this.wrapped = wrapped;
	}

	@SuppressWarnings("unchecked")
	public static ResourceHandler<ItemResource> of(IItemHandler handler) {
		if (handler instanceof LegacyItemHandlerAdapter adapter)
			return adapter.getWrapped();
		if (handler instanceof MountedItemStorage storage)
			return storage.resourceHandler();
		if (handler instanceof ResourceHandler<?>)
			return (ResourceHandler<ItemResource>) handler;
		if (handler instanceof InvWrapper inventory)
			return VanillaContainerWrapper.of(inventory.getInv());
		return new ItemHandlerResourceAdapter(handler);
	}

	public static boolean opensOwnTransaction(IllegalStateException e, Object handler) {
		StackTraceElement[] trace = e.getStackTrace();
		if (trace.length == 0 || !TRANSACTIONS.equals(trace[0].getClassName()))
			return false;
		if (WARNED.add(handler.getClass()))
			Create.LOGGER.warn("{} opens its own root transaction in an old transfer method. Changes to it will be written when the"
				+ " running transaction ends", handler.getClass()
					.getName());
		return true;
	}

	protected boolean canTransfer() {
		return true;
	}

	protected void onTransferred() {}

	@Override
	public int size() {
		return wrapped.getSlots();
	}

	@Override
	public ItemResource getResource(int index) {
		ResourceStack<ItemResource> waiting = pending.get(index);
		return waiting != null ? waiting.resource() : ItemResource.of(wrapped.getStackInSlot(index));
	}

	@Override
	public long getAmountAsLong(int index) {
		ResourceStack<ItemResource> waiting = pending.get(index);
		return waiting != null ? waiting.amount()
			: wrapped.getStackInSlot(index)
				.getCount();
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return resource.isEmpty() ? wrapped.getSlotLimit(index)
			: Math.min(wrapped.getSlotLimit(index), resource.getMaxStackSize());
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return wrapped.isItemValid(index, resource.toStack(1));
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0 || index < 0 || index >= size() || !canTransfer())
			return 0;
		ItemResource present = getResource(index);
		if (!present.isEmpty() && resource.getMaxStackSize() > 1 && !resource.equals(present))
			return 0;
		int stored = getAmountAsInt(index);
		if (!writeOnCommit) {
			journal(index).updateSnapshots(transaction);
			try {
				return moved(amount - wrapped.insertItem(index, resource.toStack(amount), false)
					.getCount(), transaction);
			} catch (IllegalStateException e) {
				switchToWriteOnCommit(e, index, present, stored);
			}
		}
		if (!present.isEmpty() && !resource.equals(present) || !isValid(index, resource))
			return 0;
		int inserted = Math.min(amount, getCapacityAsInt(index, resource) - stored);
		return inserted > 0 ? change(index, resource, stored + inserted, inserted, transaction) : 0;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0 || index < 0 || index >= size() || !canTransfer())
			return 0;
		if (!resource.equals(getResource(index)))
			return 0;
		int stored = getAmountAsInt(index);
		if (!writeOnCommit) {
			journal(index).updateSnapshots(transaction);
			try {
				return moved(wrapped.extractItem(index, amount, false)
					.getCount(), transaction);
			} catch (IllegalStateException e) {
				switchToWriteOnCommit(e, index, resource, stored);
			}
		}
		int extracted = Math.min(amount, stored);
		return extracted > 0 ? change(index, resource, stored - extracted, extracted, transaction) : 0;
	}

	private int moved(int amount, TransactionContext transaction) {
		if (amount > 0)
			transferred.updateSnapshots(transaction);
		return amount;
	}

	private int change(int index, ItemResource resource, int left, int amount, TransactionContext transaction) {
		journal(index).updateSnapshots(transaction);
		pending.put(index, new ResourceStack<>(left == 0 ? ItemResource.EMPTY : resource, left));
		return moved(amount, transaction);
	}

	private void switchToWriteOnCommit(IllegalStateException e, int index, ItemResource resource, int amount) {
		if (!opensOwnTransaction(e, wrapped) || !holds(index, resource, amount) && !write(index, resource, amount).isEmpty()
			|| !holds(index, resource, amount))
			throw e;
		writeOnCommit = true;
	}

	private boolean holds(int index, ItemResource resource, int amount) {
		ItemStack stack = wrapped.getStackInSlot(index);
		return stack.getCount() == amount && (amount == 0 || resource.matches(stack));
	}

	private ItemStack write(int index, ItemResource resource, int amount) {
		if (wrapped instanceof IItemHandlerModifiable modifiable)
			try {
				modifiable.setStackInSlot(index, resource.toStack(amount));
			} catch (IllegalStateException e) {
				if (!opensOwnTransaction(e, wrapped))
					throw e;
			}
		if (holds(index, resource, amount))
			return ItemStack.EMPTY;
		ItemStack present = wrapped.getStackInSlot(index);
		int kept = resource.matches(present) ? Math.min(present.getCount(), amount) : 0;
		int excess = present.getCount() - kept;
		if (excess > 0)
			excess -= wrapped.extractItem(index, excess, false)
				.getCount();
		if (excess > 0)
			Create.LOGGER.error("{} did not let go of {} items in slot {}", wrapped.getClass()
				.getName(), excess, index);
		return kept == amount ? ItemStack.EMPTY : wrapped.insertItem(index, resource.toStack(amount - kept), false);
	}

	private void insertAnywhere(ItemStack stack) {
		for (int i = 0; i < size() && !stack.isEmpty(); i++)
			if (!pending.containsKey(i))
				stack = wrapped.insertItem(i, stack, false);
		if (stack.isEmpty())
			return;
		withoutSpace.add(stack);
		Create.LOGGER.error("{} accepted less than its limits promised, {} will be inserted when there is space", wrapped.getClass()
			.getName(), stack);
	}

	private SlotJournal journal(int index) {
		return journals.computeIfAbsent(index, SlotJournal::new);
	}

	private record SlotState(@Nullable ItemStack stack, @Nullable ResourceStack<ItemResource> pending) {}

	private class SlotJournal extends SnapshotJournal<SlotState> {
		private final int index;

		private SlotJournal(int index) {
			this.index = index;
		}

		@Override
		protected SlotState createSnapshot() {
			return new SlotState(writeOnCommit ? null
				: wrapped.getStackInSlot(index)
					.copy(),
				pending.get(index));
		}

		@Override
		protected void revertToSnapshot(SlotState state) {
			if (state.pending == null)
				pending.remove(index);
			else
				pending.put(index, state.pending);
			if (state.stack != null && !ItemStack.matches(state.stack, wrapped.getStackInSlot(index)))
				insertAnywhere(write(index, ItemResource.of(state.stack), state.stack.getCount()));
		}

		@Override
		protected void onRootCommit(SlotState original) {
			ResourceStack<ItemResource> result = pending.remove(index);
			if (result == null)
				return;
			List<ItemStack> left = new ArrayList<>(withoutSpace);
			withoutSpace.clear();
			left.add(write(index, result.resource(), result.amount()));
			left.forEach(ItemHandlerResourceAdapter.this::insertAnywhere);
		}
	}

}
