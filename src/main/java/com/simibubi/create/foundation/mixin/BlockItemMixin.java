package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
	@Inject(method = "place", at = @At("HEAD"), cancellable = true)
	private void create$deployersOnlyFillTheirTarget(BlockPlaceContext context,
		CallbackInfoReturnable<InteractionResult> cir) {
		if (context.getPlayer() instanceof DeployerFakePlayer && !context.replacingClickedOnBlock())
			cir.setReturnValue(InteractionResult.PASS);
	}
}
