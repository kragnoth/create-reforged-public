package com.simibubi.create.api.schematic.state;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.registry.SimpleRegistry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SchematicStateFilterRegistry {
	public static final SimpleRegistry<Block, StateFilter> REGISTRY = SimpleRegistry.create();

	@FunctionalInterface
	public interface StateFilter {
		BlockState filterStates(@Nullable BlockEntity be, BlockState state);
	}

	private SchematicStateFilterRegistry() {
		throw new AssertionError("This class should not be instantiated");
	}
}
