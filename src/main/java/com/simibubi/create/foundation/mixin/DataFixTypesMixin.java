package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Dynamic;
import com.simibubi.create.foundation.data.upgrade.OldWorldUpgrade;

import net.minecraft.util.datafix.DataFixTypes;

@Mixin(DataFixTypes.class)
public abstract class DataFixTypesMixin {
	@Inject(method = "update(Lcom/mojang/datafixers/DataFixer;Lcom/mojang/serialization/Dynamic;II)Lcom/mojang/serialization/Dynamic;",
		at = @At("RETURN"))
	private <T> void create$upgradeCreateData(DataFixer fixer, Dynamic<T> input, int from, int to,
		CallbackInfoReturnable<Dynamic<T>> cir) {
		OldWorldUpgrade.upgrade((DataFixTypes) (Object) this, fixer, cir.getReturnValue()
			.getValue(), from, to);
	}
}
