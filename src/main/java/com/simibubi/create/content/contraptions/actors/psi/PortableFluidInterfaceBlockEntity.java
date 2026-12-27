package com.simibubi.create.content.contraptions.actors.psi;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.fluid.FluidHandlerResourceAdapter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class PortableFluidInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity {

	protected ResourceHandler<FluidResource> capability;

	public PortableFluidInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		capability = createEmptyHandler();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Fluid.BLOCK, AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(),
			(be, context) -> be.capability);
	}

	@Override
	public void startTransferringTo(Contraption contraption, float distance) {
		ResourceHandler<FluidResource> fluids = contraption.getStorage()
			.getFluids();
		capability = new InterfaceFluidHandler(fluids);
		invalidateCapability();
		super.startTransferringTo(contraption, distance);
	}

	@Override
	protected void invalidateCapability() {
		invalidateCapabilities();
	}

	@Override
	protected void stopTransferring() {
		capability = createEmptyHandler();
		invalidateCapability();
		super.stopTransferring();
	}

	private ResourceHandler<FluidResource> createEmptyHandler() {
		return new InterfaceFluidHandler(new FluidStacksResourceHandler(1, 0));
	}

	public class InterfaceFluidHandler extends InterfaceHandler<FluidResource> {

		public InterfaceFluidHandler(ResourceHandler<FluidResource> wrapped) {
			super(wrapped);
		}

		@Deprecated
		@SuppressWarnings("removal")
		public InterfaceFluidHandler(IFluidHandler wrapped) {
			this(new FluidHandlerResourceAdapter(wrapped));
		}

		@Override
		protected boolean canInsert() {
			return isConnected();
		}

	}

}
