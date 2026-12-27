package com.simibubi.create.api.schematic.state;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface SchematicStateFilter {
	BlockState filterStates(@Nullable BlockEntity be, BlockState state);
}
