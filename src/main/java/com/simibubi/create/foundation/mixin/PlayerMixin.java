package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.minecraft.world.entity.player.Player;

@Mixin(Player.class)
public abstract class PlayerMixin {
	@ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/player/Player;isPassenger()Z"))
	private boolean create$contraptionsDoNotWidenPickup(boolean original) {
		return original && !(((Player) (Object) this).getVehicle() instanceof AbstractContraptionEntity);
	}
}
