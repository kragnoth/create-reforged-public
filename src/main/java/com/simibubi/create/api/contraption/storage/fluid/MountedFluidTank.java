package com.simibubi.create.api.contraption.storage.fluid;

import com.simibubi.create.foundation.fluid.DualFluidHandler;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class MountedFluidTank extends FluidStacksResourceHandler implements DualFluidHandler {

	public MountedFluidTank(int capacity, FluidStack stack) {
		super(1, capacity);
		stacks.set(0, stack);
	}

	public FluidStack getFluid() {
		return stacks.get(0);
	}

	public void setFluid(FluidStack stack) {
		stacks.set(0, stack);
	}

	public int getFluidAmount() {
		return getFluid().getAmount();
	}

	public int getCapacity() {
		return capacity;
	}

	public boolean isEmpty() {
		return getFluid().isEmpty();
	}

	@Override
	@Deprecated
	public FluidStack getFluidInTank(int tank) {
		return stacks.get(tank);
	}

}
