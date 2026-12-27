package com.simibubi.create.api.schematic.nbt;

import com.simibubi.create.api.registry.SimpleRegistry;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class SafeNbtWriterRegistry {
	public static final SimpleRegistry<BlockEntityType<?>, SafeNbtWriter> REGISTRY = SimpleRegistry.create();

	@FunctionalInterface
	public interface SafeNbtWriter {
		void writeSafe(BlockEntity be, CompoundTag tag, HolderLookup.Provider registries);
	}

	private SafeNbtWriterRegistry() {
		throw new AssertionError("This class should not be instantiated");
	}
}
