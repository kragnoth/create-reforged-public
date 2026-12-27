package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

@Mixin(FlowingFluid.class)
public abstract class WaterWheelFluidSpreadMixin {
	@Inject(method = "canMaybePassThrough", at = @At("RETURN"), cancellable = true)
	private void create$notOffTheSidesOfWaterWheels(BlockGetter level, BlockPos sourcePos, BlockState sourceState,
		Direction direction, BlockPos testPos, BlockState testState, FluidState testFluidState,
		CallbackInfoReturnable<Boolean> cir) {
		if (direction.getAxis() == Axis.Y || !cir.getReturnValueZ())
			return;

		BlockPos belowPos = sourcePos.below();
		BlockState below = level.getBlockState(belowPos);
		if (below.is(AllBlocks.WATER_WHEEL_STRUCTURAL.get())) {
			if (AllBlocks.WATER_WHEEL_STRUCTURAL.get()
				.stillValid(level, belowPos, below, false))
				below = level.getBlockState(WaterWheelStructuralBlock.getMaster(level, belowPos, below));
		} else if (!below.is(AllBlocks.WATER_WHEEL.get()))
			return;

		if (below.getBlock() instanceof IRotate wheel && wheel.getRotationAxis(below) == direction.getAxis())
			cir.setReturnValue(false);
	}
}
