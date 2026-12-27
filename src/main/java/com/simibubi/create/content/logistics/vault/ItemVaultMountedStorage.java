package com.simibubi.create.content.logistics.vault;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.contraption.storage.item.MountedItemStacks;
import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ItemVaultMountedStorage extends WrapperMountedItemStorage<MountedItemStacks> {
	public static final MapCodec<ItemVaultMountedStorage> CODEC = MountedItemStacks.CODEC.xmap(
		(MountedItemStacks items) -> new ItemVaultMountedStorage(items), storage -> storage.wrapped
	).fieldOf("value");

	protected ItemVaultMountedStorage(MountedItemStorageType<?> type, MountedItemStacks items) {
		super(type, items);
	}

	protected ItemVaultMountedStorage(MountedItemStorageType<?> type, ItemStackHandler handler) {
		this(type, MountedItemStacks.copyOf(ItemHandlerResourceAdapter.of(handler)));
	}

	protected ItemVaultMountedStorage(MountedItemStacks items) {
		this(AllMountedStorageTypes.VAULT.get(), items);
	}

	protected ItemVaultMountedStorage(ItemStackHandler handler) {
		this(AllMountedStorageTypes.VAULT.get(), handler);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
		if (be instanceof ItemVaultBlockEntity vault) {
			ResourceHandler<ItemResource> target = vault.getInventoryOfBlock();
			for (int i = 0; i < target.size(); i++) {
				boolean stored = i < this.size();
				Slots.set(target, i, stored ? this.getResource(i) : ItemResource.EMPTY, stored ? this.getAmountAsInt(i) : 0);
			}
		}
	}

	@Override
	public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureBlockInfo info) {
		return false;
	}

	public static ItemVaultMountedStorage fromVault(ItemVaultBlockEntity vault) {
		return new ItemVaultMountedStorage(MountedItemStacks.copyOf(vault.getInventoryOfBlock()));
	}

}
