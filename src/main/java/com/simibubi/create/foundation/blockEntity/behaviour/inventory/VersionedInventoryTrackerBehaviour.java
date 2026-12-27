package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;

import org.jspecify.annotations.Nullable;

public class VersionedInventoryTrackerBehaviour extends BlockEntityBehaviour {

	public static final BehaviourType<VersionedInventoryTrackerBehaviour> TYPE = new BehaviourType<>();

	private int ignoredId;
	private int ignoredVersion;
	private @Nullable ItemStack ignoredFilter;
	private int ignoredAmount;
	private boolean ignoredUpTo;
	private @Nullable BlockState ignoredState;

	public VersionedInventoryTrackerBehaviour(SmartBlockEntity be) {
		super(be);
		reset();
	}

	public boolean stillWaiting(InvManipulationBehaviour behaviour) {
		return ignoredState != null && stillWaiting(behaviour.getInventory());
	}

	public boolean stillWaiting(@Nullable ResourceHandler<?> handler) {
		if (ignoredState == null || !(handler instanceof VersionedInventory versioned))
			return false;
		if (versioned.getId() != ignoredId || blockEntity.getBlockState() != ignoredState)
			return false;
		FilteringBehaviour filtering = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		if (filtering != null && (filtering.getFilter() != ignoredFilter || filtering.getAmount() != ignoredAmount || filtering.upTo != ignoredUpTo))
			return false;
		return versioned.getVersion() == ignoredVersion;
	}

	public void awaitNewVersion(InvManipulationBehaviour behaviour) {
		awaitNewVersion(behaviour.getInventory());
	}

	public void awaitNewVersion(@Nullable ResourceHandler<?> handler) {
		if (!(handler instanceof VersionedInventory versioned)) {
			reset();
			return;
		}
		ignoredId = versioned.getId();
		ignoredVersion = versioned.getVersion();
		ignoredState = blockEntity.getBlockState();
		FilteringBehaviour filtering = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		if (filtering != null) {
			ignoredFilter = filtering.getFilter();
			ignoredAmount = filtering.getAmount();
			ignoredUpTo = filtering.upTo;
		}
	}

	public void reset() {
		ignoredState = null;
		ignoredFilter = null;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

}
