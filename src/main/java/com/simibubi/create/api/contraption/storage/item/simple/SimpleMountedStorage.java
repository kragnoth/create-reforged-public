package com.simibubi.create.api.contraption.storage.item.simple;

import java.util.Optional;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.contraption.storage.item.MountedItemStacks;
import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.AllTags;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.foundation.item.LegacyItemHandlerAdapter;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class SimpleMountedStorage extends WrapperMountedItemStorage<MountedItemStacks> {
	public static final MapCodec<SimpleMountedStorage> CODEC = codec(SimpleMountedStorage::new);

	public SimpleMountedStorage(MountedItemStorageType<?> type, IItemHandler handler) {
		super(type, MountedItemStacks.copyOf(ItemHandlerResourceAdapter.of(handler)));
	}

	public SimpleMountedStorage(IItemHandler handler) {
		this(AllMountedStorageTypes.SIMPLE.get(), handler);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
		if (be == null)
			return;

		ResourceHandler<ItemResource> cap = level.getCapability(Capabilities.Item.BLOCK, pos, null);
		if (cap != null) {
			validate(LegacyItemHandlerAdapter.of(cap)).ifPresent(target -> {
				if (!(target instanceof LegacyItemHandlerAdapter adapter)) {
					for (int i = 0; i < target.getSlots(); i++)
						target.setStackInSlot(i, this.getStackInSlot(i));
					return;
				}
				ResourceHandler<ItemResource> handler = adapter.getWrapped();
				for (int i = 0; i < handler.size(); i++)
					Slots.set(handler, i, this.getResource(i), this.getAmountAsInt(i));
			});
		}
	}

	protected Optional<IItemHandlerModifiable> validate(IItemHandler handler) {
		if (handler.getSlots() == this.getSlots() && handler instanceof IItemHandlerModifiable modifiable) {
			return Optional.of(modifiable);
		} else {
			return Optional.empty();
		}
	}

	public static <T extends SimpleMountedStorage> MapCodec<T> codec(Function<IItemHandler, T> factory) {
		return MountedItemStacks.CODEC.xmap(factory::apply, storage -> storage.wrapped).fieldOf("value");
	}
}
