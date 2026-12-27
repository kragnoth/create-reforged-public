package com.simibubi.create.api.contraption.storage.item;

import com.google.common.collect.ImmutableMap;
import com.simibubi.create.foundation.item.CombinedItemHandler;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

@SuppressWarnings("removal")
public class MountedItemStorageWrapper extends CombinedItemHandler {
	public final ImmutableMap<BlockPos, MountedItemStorage> storages;

	public MountedItemStorageWrapper(ImmutableMap<BlockPos, MountedItemStorage> storages) {
		super(storages.values().toArray(IItemHandlerModifiable[]::new));
		this.storages = storages;
	}
}
