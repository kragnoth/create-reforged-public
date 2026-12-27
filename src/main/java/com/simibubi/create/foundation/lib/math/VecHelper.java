package com.simibubi.create.foundation.lib.math;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

@Deprecated
public class VecHelper extends net.createmod.catnip.api.math.VecHelper {
	public static Vec3 readNBTCompound(CompoundTag nbt) {
		return readNBT(nbt.getListOrEmpty("V"));
	}
}
