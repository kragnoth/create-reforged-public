package com.simibubi.create.content.logistics.depot.storage;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.contraption.storage.item.MountedItemStacks;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.SyncedMountedStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.depot.storage.DepotMountedStorage.Handler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.neoforge.transfer.item.ItemResource;


public class DepotMountedStorage extends WrapperMountedItemStorage<Handler> implements SyncedMountedStorage {
	public static final MapCodec<DepotMountedStorage> CODEC = ItemStack.OPTIONAL_CODEC.xmap(
		DepotMountedStorage::new, DepotMountedStorage::getItem
	).fieldOf("value");

	private boolean dirty;

	protected DepotMountedStorage(ItemStack stack) {
		this(AllMountedStorageTypes.DEPOT.get(), stack);
	}

	protected DepotMountedStorage(MountedItemStorageType<?> type, ItemStack stack) {
		super(type, new Handler(stack));
		this.wrapped.onChange = () -> this.dirty = true;
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
		if (be instanceof DepotBlockEntity depot) {
			depot.setHeldItem(this.getItem());
		}
	}

	@Override
	public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureBlockInfo info) {
		return false;
	}

	@Override
	public boolean isDirty() {
		return this.dirty;
	}

	@Override
	public void markClean() {
		this.dirty = false;
	}

	@Override
	public void afterSync(Contraption contraption, BlockPos localPos) {
		BlockEntity be = contraption.getBlockEntityClientSide(localPos);
		if (be instanceof DepotBlockEntity depot) {
			depot.setHeldItem(this.getItem());
		}
	}

	public void setItem(ItemStack stack) {
		this.set(0, ItemResource.of(stack), stack.getCount());
	}

	public ItemStack getItem() {
		return Slots.stack(this, 0);
	}

	public static DepotMountedStorage fromDepot(DepotBlockEntity depot) {
		ItemStack held = depot.getHeldItem();
		return new DepotMountedStorage(held.copy());
	}


	public static final class Handler extends MountedItemStacks {
		private Runnable onChange = () -> {};

		private Handler(ItemStack stack) {
			super(1);
			stacks.set(0, stack);
		}

		@Override
		protected void onContentsChanged(int slot, ItemStack previous) {
			this.onChange.run();
		}
	}
}
