package com.simibubi.create.api.schematic.nbt;

import net.minecraft.world.level.storage.ValueOutput;

public interface PartialSafeNBT {
	void writeSafe(ValueOutput output);
}
