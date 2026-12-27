package com.simibubi.create.foundation.mixin.ponder;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.llamalad7.mixinextras.sugar.Local;

import net.createmod.catnip.impl.neoforge.render.BakedModelBuffererImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

@Mixin(value = BakedModelBuffererImpl.class, remap = false)
public abstract class BakedModelBuffererMixin {
	@Redirect(
		method = "bufferBlocks(Ljava/util/Iterator;Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/PoseStack;ZLnet/createmod/catnip/api/client/render/model/ShadeSeparatedBufferSource;)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;collectParts(Lnet/minecraft/util/RandomSource;Ljava/util/List;)V"))
	private static void create$collectPlacedParts(BlockStateModel model, RandomSource random,
		List<BlockStateModelPart> parts, @Local(argsOnly = true) BlockAndTintGetter level,
		@Local BlockPos pos) {
		model.collectParts(level, pos, level.getBlockState(pos), random, parts);
	}
}
