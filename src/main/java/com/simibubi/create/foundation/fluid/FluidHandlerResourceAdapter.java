package com.simibubi.create.foundation.fluid;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;

import net.createmod.catnip.api.data.Iterate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@SuppressWarnings("removal")
public class FluidHandlerResourceAdapter implements ResourceHandler<FluidResource> {

	protected IFluidHandler wrapped;
	private final List<Op> log = new ArrayList<>();
	private final Journal journal = new Journal();
	private final List<FluidStack> withoutSpace = new ArrayList<>();
	private FluidStack @Nullable [] pending;
	private boolean writeOnCommit;

	public FluidHandlerResourceAdapter(IFluidHandler wrapped) {
		this.wrapped = wrapped;
	}

	protected boolean canTransfer() {
		return true;
	}

	protected void onTransferred() {}

	private FluidStack tank(int index) {
		return pending != null ? pending[index] : wrapped.getFluidInTank(index);
	}

	@Override
	public int size() {
		return wrapped.getTanks();
	}

	@Override
	public FluidResource getResource(int index) {
		return FluidResource.of(tank(index));
	}

	@Override
	public long getAmountAsLong(int index) {
		return tank(index).getAmount();
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return wrapped.getTankCapacity(index);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return wrapped.isFluidValid(index, resource.toStack(1));
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		if (index != 0 || resource.isEmpty() || amount <= 0 || size() == 0 || !canTransfer())
			return 0;
		if (!writeOnCommit) {
			FluidStack[] before = tanks();
			try {
				int filled = wrapped.fill(resource.toStack(amount), FluidAction.EXECUTE);
				if (filled > 0)
					record(transaction, new Op(resource.toStack(filled), true));
				return filled;
			} catch (IllegalStateException e) {
				switchToWriteOnCommit(e, before);
			}
		}
		FluidStack[] tanks = tanks();
		int inserted = 0;
		for (boolean matching : Iterate.trueAndFalse)
			for (int i = 0; i < tanks.length; i++) {
				if (matching ? !resource.matches(tanks[i]) : !tanks[i].isEmpty())
					continue;
				int moved = Math.min(amount - inserted, getCapacityAsInt(i, resource) - tanks[i].getAmount());
				if (moved <= 0 || !isValid(i, resource))
					continue;
				tanks[i] = resource.toStack(tanks[i].getAmount() + moved);
				inserted += moved;
			}
		return change(tanks, inserted, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		if (resource.isEmpty() || amount <= 0 || index < 0 || index >= size() || !canTransfer())
			return 0;
		FluidStack inTank = tank(index);
		if (!resource.matches(inTank))
			return 0;
		int available = Math.min(amount, inTank.getAmount());
		if (!writeOnCommit) {
			FluidStack[] before = tanks();
			try {
				FluidStack drained = wrapped.drain(resource.toStack(available), FluidAction.EXECUTE);
				if (drained.isEmpty())
					return 0;
				record(transaction, new Op(drained.copy(), false));
				return drained.getAmount();
			} catch (IllegalStateException e) {
				switchToWriteOnCommit(e, before);
			}
		}
		FluidStack[] tanks = tanks();
		tanks[index] = resource.toStack(tanks[index].getAmount() - available);
		return change(tanks, available, transaction);
	}

	private void record(TransactionContext transaction, Op op) {
		journal.updateSnapshots(transaction);
		log.add(op);
	}

	private int change(FluidStack[] tanks, int amount, TransactionContext transaction) {
		if (amount > 0) {
			journal.updateSnapshots(transaction);
			pending = tanks;
		}
		return amount;
	}

	private FluidStack[] tanks() {
		FluidStack[] tanks = new FluidStack[size()];
		for (int i = 0; i < tanks.length; i++)
			tanks[i] = tank(i).copy();
		return tanks;
	}

	private void switchToWriteOnCommit(IllegalStateException e, FluidStack[] before) {
		if (!ItemHandlerResourceAdapter.opensOwnTransaction(e, wrapped))
			throw e;
		if (!holds(before))
			write(before);
		if (!holds(before))
			throw e;
		writeOnCommit = true;
	}

	private boolean holds(FluidStack[] tanks) {
		for (int i = 0; i < tanks.length; i++)
			if (!FluidStack.matches(tanks[i], wrapped.getFluidInTank(i)))
				return false;
		return true;
	}

	private void write(FluidStack[] tanks) {
		Map<FluidResource, Integer> changes = new LinkedHashMap<>();
		for (int i = 0; i < tanks.length; i++) {
			FluidStack present = wrapped.getFluidInTank(i);
			if (!present.isEmpty())
				changes.merge(FluidResource.of(present), -present.getAmount(), Integer::sum);
			if (!tanks[i].isEmpty())
				changes.merge(FluidResource.of(tanks[i]), tanks[i].getAmount(), Integer::sum);
		}
		changes.forEach((resource, change) -> {
			if (change >= 0)
				return;
			int drained = wrapped.drain(resource.toStack(-change), FluidAction.EXECUTE)
				.getAmount();
			if (drained < -change)
				Create.LOGGER.error("{} did not let go of {} mB of {}", wrapped.getClass()
					.getName(), -change - drained, resource);
		});
		List<FluidStack> fills = new ArrayList<>(withoutSpace);
		withoutSpace.clear();
		changes.forEach((resource, change) -> {
			if (change > 0)
				fills.add(resource.toStack(change));
		});
		for (FluidStack fluid : fills) {
			int left = fluid.getAmount() - wrapped.fill(fluid.copy(), FluidAction.EXECUTE);
			if (left <= 0)
				continue;
			withoutSpace.add(fluid.copyWithAmount(left));
			Create.LOGGER.error("{} accepted less than its limits promised, {} mB will be inserted when there is space",
				wrapped.getClass()
					.getName(), left);
		}
	}

	private record Op(FluidStack stack, boolean filled) {}

	private record State(int moves, FluidStack @Nullable [] pending) {}

	private class Journal extends SnapshotJournal<State> {

		@Override
		protected State createSnapshot() {
			return new State(log.size(), pending);
		}

		@Override
		protected void revertToSnapshot(State snapshot) {
			pending = snapshot.pending;
			for (int i = log.size() - 1; i >= snapshot.moves; i--) {
				Op op = log.remove(i);
				if (op.filled)
					wrapped.drain(op.stack, FluidAction.EXECUTE);
				else
					wrapped.fill(op.stack, FluidAction.EXECUTE);
			}
		}

		@Override
		protected void onRootCommit(State originalState) {
			boolean moved = !log.isEmpty() || pending != null;
			log.clear();
			FluidStack[] result = pending;
			pending = null;
			if (result != null)
				write(result);
			if (moved)
				onTransferred();
		}
	}

}
