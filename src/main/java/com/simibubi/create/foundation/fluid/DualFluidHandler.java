package com.simibubi.create.foundation.fluid;

import com.simibubi.create.foundation.item.Slots;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

@SuppressWarnings("removal")
public interface DualFluidHandler extends IFluidHandler, ResourceHandler<FluidResource> {

	@Override
	@Deprecated
	default int getTanks() {
		return size();
	}

	@Override
	@Deprecated
	default FluidStack getFluidInTank(int tank) {
		return Slots.fluid(this, tank);
	}

	@Override
	@Deprecated
	default int getTankCapacity(int tank) {
		return getCapacityAsInt(tank, FluidResource.EMPTY);
	}

	@Override
	@Deprecated
	default boolean isFluidValid(int tank, FluidStack stack) {
		return isValid(tank, FluidResource.of(stack));
	}

	@Override
	@Deprecated
	default int fill(FluidStack resource, FluidAction action) {
		return Slots.fill(this, resource, action.simulate());
	}

	@Override
	@Deprecated
	default FluidStack drain(FluidStack resource, FluidAction action) {
		return Slots.drain(this, resource, action.simulate());
	}

	@Override
	@Deprecated
	default FluidStack drain(int maxDrain, FluidAction action) {
		return Slots.drain(this, maxDrain, action.simulate());
	}

}
