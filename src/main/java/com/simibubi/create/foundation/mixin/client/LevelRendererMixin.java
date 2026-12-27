package com.simibubi.create.foundation.mixin.client;

import java.util.Set;
import java.util.SortedSet;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.foundation.block.render.BlockDestructionProgressExtension;
import com.simibubi.create.foundation.block.render.MultiPosDestructionHandler;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

	@Shadow
	private ClientLevel level;

	@Shadow
	@Final
	private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

	@Inject(method = "destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/server/level/BlockDestructionProgress;updateTick(I)V", shift = Shift.AFTER))
	private void create$onDestroyBlockProgress(int breakerId, BlockPos pos, int progress, CallbackInfo ci,
		@Local BlockDestructionProgress entry) {
		BlockState state = level.getBlockState(pos);
		if (!(IClientBlockExtensions.of(state) instanceof MultiPosDestructionHandler handler))
			return;
		Set<BlockPos> extraPositions = handler.getExtraPositions(level, pos, state, progress);
		if (extraPositions == null)
			return;
		extraPositions.remove(pos);
		((BlockDestructionProgressExtension) entry).create$setExtraPositions(extraPositions);
		for (BlockPos extraPos : extraPositions)
			destructionProgress.computeIfAbsent(extraPos.asLong(), l -> Sets.newTreeSet())
				.add(entry);
	}

	@Inject(method = "blockChanged(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;I)V",
		at = @At("HEAD"))
	private void create$onBlockChanged(BlockGetter getter, BlockPos pos, BlockState old, BlockState current,
		int updateFlags, CallbackInfo ci) {
		if (level != null)
			PipeAttachmentModel.refreshAround(level, pos);
	}

	@Inject(method = "removeProgress(Lnet/minecraft/server/level/BlockDestructionProgress;)V", at = @At("RETURN"))
	private void create$onRemoveProgress(BlockDestructionProgress progress, CallbackInfo ci) {
		Set<BlockPos> extraPositions = ((BlockDestructionProgressExtension) progress).create$getExtraPositions();
		if (extraPositions == null)
			return;
		for (BlockPos extraPos : extraPositions) {
			long key = extraPos.asLong();
			Set<BlockDestructionProgress> set = destructionProgress.get(key);
			if (set == null)
				continue;
			set.remove(progress);
			if (set.isEmpty())
				destructionProgress.remove(key);
		}
	}

}
