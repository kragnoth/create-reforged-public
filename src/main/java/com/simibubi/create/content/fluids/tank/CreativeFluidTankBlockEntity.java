package com.simibubi.create.content.fluids.tank;

import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class CreativeFluidTankBlockEntity extends FluidTankBlockEntity {

	public CreativeFluidTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Fluid.BLOCK, AllBlockEntityTypes.CREATIVE_FLUID_TANK.get(),
			(be, context) -> be.currentCapability());
	}

	@Override
	protected SmartFluidTank createInventory() {
		return new CreativeSmartFluidTank(getCapacityMultiplier(), this::onFluidStackChanged);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return false;
	}

	public static class CreativeSmartFluidTank extends SmartFluidTank {

		public CreativeSmartFluidTank(int capacity, Consumer<FluidStack> updateCallback) {
			super(capacity, updateCallback);
		}

		public void setContainedFluid(FluidStack fluidStack) {
			setFluid(fluidStack.isEmpty() ? FluidStack.EMPTY : fluidStack.copyWithAmount(getCapacity()));
		}

		@Override
		public void setCapacity(int capacity) {
			super.setCapacity(capacity);
			if (!getFluid().isEmpty())
				stacks.set(0, getFluid().copyWithAmount(capacity));
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			return amount;
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			return resource.matches(getFluid()) ? Math.min(amount, getCapacity()) : 0;
		}

	}

}
