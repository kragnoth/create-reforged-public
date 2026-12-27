package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class TankManipulationBehaviour
	extends CapManipulationBehaviourBase<ResourceHandler<FluidResource>, TankManipulationBehaviour> {

	public static final BehaviourType<TankManipulationBehaviour> OBSERVE = new BehaviourType<>();

	public TankManipulationBehaviour(SmartBlockEntity be, InterfaceProvider target) {
		super(be, target);
	}

	public FluidStack extractAny() {
		simulateNext = false;
		ResourceHandler<FluidResource> inventory = getInventory();
		if (inventory == null)
			return FluidStack.EMPTY;
		FilteringBehaviour filter = blockEntity.getBehaviour(FilteringBehaviour.TYPE);
		for (int i = 0; i < inventory.size(); i++) {
			FluidResource resource = inventory.getResource(i);
			if (resource.isEmpty())
				continue;
			FluidStack stack = resource.toStack((int) Math.min(Integer.MAX_VALUE, inventory.getAmountAsLong(i)));
			if (stack.isEmpty() || filter != null && !filter.test(stack))
				continue;
			return stack;
		}
		return FluidStack.EMPTY;
	}

	@Override
	protected BlockCapability<ResourceHandler<FluidResource>, @Nullable Direction> capability() {
		return Capabilities.Fluid.BLOCK;
	}

	@Override
	public BehaviourType<?> getType() {
		return OBSERVE;
	}
}
