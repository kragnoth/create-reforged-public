package com.simibubi.create.foundation.mixin.accessor;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.SystemReport;

@Mixin(SystemReport.class)
public interface SystemReportAccessor {
	@Accessor
	Map<String, String> getEntries();
}
