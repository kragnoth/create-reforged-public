package com.simibubi.create.content.logistics.crate;

import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class CreativeCrateMountedStorage extends MountedItemStorage {
	public static final MapCodec<CreativeCrateMountedStorage> CODEC = ItemStack.OPTIONAL_CODEC.xmap(
		CreativeCrateMountedStorage::new, storage -> storage.suppliedStack
	).fieldOf("value");

	private final ItemStack suppliedStack;
	private final ItemStack cachedStackInSlot;

	protected CreativeCrateMountedStorage(MountedItemStorageType<?> type, ItemStack suppliedStack) {
		super(type);
		this.suppliedStack = suppliedStack;
		this.cachedStackInSlot = suppliedStack.copyWithCount(suppliedStack.getMaxStackSize());
	}

	public CreativeCrateMountedStorage(ItemStack suppliedStack) {
		this(AllMountedStorageTypes.CREATIVE_CRATE.get(), suppliedStack);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
	}

	@Override
	public int size() {
		return 2;
	}

	@Override
	public ItemResource getResource(int index) {
		return Objects.checkIndex(index, 2) == 0 ? ItemResource.of(this.suppliedStack) : ItemResource.EMPTY;
	}

	@Override
	public long getAmountAsLong(int index) {
		return Objects.checkIndex(index, 2) == 0 ? this.cachedStackInSlot.getCount() : 0;
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return resource.isEmpty() ? 64 : Math.min(64, resource.getMaxStackSize());
	}

	@Override
	public boolean isValid(int index, ItemResource resource) {
		return true;
	}

	@Override
	public void set(int index, ItemResource resource, int amount) {
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		ItemResource present = this.getResource(index);
		return present.isEmpty() || resource.getMaxStackSize() == 1 || resource.equals(present) ? amount : 0;
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return !resource.isEmpty() && resource.equals(this.getResource(index)) ? Math.min(amount, resource.getMaxStackSize()) : 0;
	}

	@Override
	@Deprecated
	public int getSlots() {
		return 2;
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack getStackInSlot(int slot) {
		return slot == 0 ? this.cachedStackInSlot : ItemStack.EMPTY;
	}

	@Override
	@Deprecated
	public void setStackInSlot(int slot, @NotNull ItemStack stack) {
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
		return ItemStack.EMPTY;
	}

	@Override
	@Deprecated
	@NotNull
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (slot == 0 && !this.suppliedStack.isEmpty()) {
			int count = Math.min(amount, this.suppliedStack.getMaxStackSize());
			return this.suppliedStack.copyWithCount(count);
		}

		return ItemStack.EMPTY;
	}

	@Override
	@Deprecated
	public int getSlotLimit(int slot) {
		return 64;
	}

	@Override
	@Deprecated
	public boolean isItemValid(int slot, @NotNull ItemStack stack) {
		return true;
	}
}
