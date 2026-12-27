package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.damageTypes.AllDamageTypes;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

@Mixin(EnchantedCountIncreaseFunction.class)
public abstract class EnchantedCountIncreaseFunctionMixin {
	@ModifyExpressionValue(method = "run", at = @At(value = "INVOKE",
		target = "Lnet/neoforged/neoforge/event/EventHooks;getEntityLootEnchantmentLevel(Lnet/minecraft/core/Holder;ILnet/minecraft/world/level/storage/loot/LootContext;)I"))
	private int create$crushingWheelLooting(int level, @Local(argsOnly = true) LootContext context) {
		DamageSource damageSource = context.getOptionalParameter(LootContextParams.DAMAGE_SOURCE);
		if (damageSource != null && damageSource.is(AllDamageTypes.CRUSH))
			return level + 2;
		return level;
	}
}
