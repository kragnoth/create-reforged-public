package com.simibubi.create.content.fluids.tank.storage.creative;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidTank;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class CreativeFluidTankMountedStorage extends WrapperMountedFluidStorage<MountedFluidTank> {

	public static final MapCodec<CreativeFluidTankMountedStorage> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity")
			.forGetter(storage -> storage.wrapped.getCapacity()),
		FluidStack.OPTIONAL_CODEC.fieldOf("fluid")
			.forGetter(storage -> storage.wrapped.getFluid()))
		.apply(i, CreativeFluidTankMountedStorage::new));

	protected CreativeFluidTankMountedStorage(int capacity, FluidStack fluid) {
		super(AllMountedStorageTypes.CREATIVE_FLUID_TANK.get(), new MountedFluidTank(capacity, fluid));
	}

	public static CreativeFluidTankMountedStorage fromTank(CreativeFluidTankBlockEntity tank) {
		SmartFluidTank inventory = tank.getTankInventory();
		return new CreativeFluidTankMountedStorage(inventory.getCapacity(), inventory.getFluid()
			.copy());
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return amount;
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return !resource.isEmpty() && resource.equals(this.getResource(index)) ? Math.min(amount, this.getAmountAsInt(index)) : 0;
	}

	@Override
	@Deprecated
	public int fill(FluidStack resource, FluidAction action) {
		return resource.getAmount();
	}

	@Override
	@Deprecated
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return super.drain(resource, FluidAction.SIMULATE);
	}

	@Override
	@Deprecated
	public FluidStack drain(int maxDrain, FluidAction action) {
		return super.drain(maxDrain, FluidAction.SIMULATE);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
	}

}
