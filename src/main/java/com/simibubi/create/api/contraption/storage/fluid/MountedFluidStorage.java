package com.simibubi.create.api.contraption.storage.fluid;

import com.simibubi.create.foundation.fluid.DualFluidHandler;
import com.simibubi.create.foundation.fluid.FluidHandlerResourceAdapter;
import com.simibubi.create.impl.contraption.storage.MethodOverrides;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;


public abstract class MountedFluidStorage implements DualFluidHandler {
	public static final Codec<MountedFluidStorage> CODEC = MountedFluidStorageType.CODEC.dispatch(
		storage -> storage.type, type -> type.codec
	);

	@SuppressWarnings("deprecation")
	public static final StreamCodec<RegistryFriendlyByteBuf, MountedFluidStorage> STREAM_CODEC = StreamCodec.of(
		(b, t) -> b.writeWithCodec(RegistryOps.create(NbtOps.INSTANCE, b.registryAccess()), CODEC, t),
		b -> b.readWithCodecTrusted(RegistryOps.create(NbtOps.INSTANCE, b.registryAccess()), CODEC)
	);

	public final MountedFluidStorageType<? extends MountedFluidStorage> type;

	final Overrides old = Overrides.CACHE.get(getClass());
	private @Nullable FluidHandlerResourceAdapter oldMethods;

	protected MountedFluidStorage(MountedFluidStorageType<?> type) {
		this.type = Objects.requireNonNull(type);
	}

	private FluidHandlerResourceAdapter oldMethods() {
		if (oldMethods == null)
			oldMethods = new FluidHandlerResourceAdapter(this);
		return oldMethods;
	}

	public final ResourceHandler<FluidResource> resourceHandler() {
		return old.hidden() ? oldMethods() : this;
	}

	@Override
	@SuppressWarnings("deprecation")
	public int size() {
		return getTanks();
	}

	@Override
	public FluidResource getResource(int index) {
		return oldMethods().getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return oldMethods().getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		return oldMethods().getCapacityAsLong(index, resource);
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		return oldMethods().isValid(index, resource);
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return oldMethods().insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		return oldMethods().extract(index, resource, amount, transaction);
	}

	public abstract void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be);

	record Overrides(boolean size, boolean contents, boolean capacity, boolean valid, boolean insert, boolean extract,
		boolean hidden) {
		private static final ClassValue<Overrides> CACHE = new ClassValue<>() {
			@Override
			protected Overrides computeValue(Class<?> type) {
				try {
					return compare(type);
				} catch (LinkageError e) {
					return new Overrides(true, true, true, true, true, true, false);
				}
			}

			private Overrides compare(Class<?> type) {
				MethodOverrides methods = new MethodOverrides(type, MountedFluidStorage.class, FluidResource.class);
				Class<?>[] tank = MethodOverrides.parameters(int.class);
				boolean contents = methods.usesOld("getFluidInTank", tank, "getResource", int.class);
				if (contents != methods.usesOld("getFluidInTank", tank, "getAmountAsLong", int.class))
					throw new IllegalStateException(type.getName() + " has to override both getResource and getAmountAsLong");
				boolean insert = methods.usesOldTransfer("fill",
					MethodOverrides.parameters(FluidStack.class, FluidAction.class), "insert");
				boolean extract = methods.usesOldTransfer("drain",
					MethodOverrides.parameters(FluidStack.class, FluidAction.class), "extract");
				return new Overrides(methods.usesOld("getTanks", MethodOverrides.parameters(), "size"), contents,
					methods.usesOld("getTankCapacity", tank, "getCapacityAsLong", int.class, FluidResource.class),
					methods.usesOld("isFluidValid", MethodOverrides.parameters(int.class, FluidStack.class), "isValid", int.class,
						FluidResource.class),
					insert, extract,
					contents && methods.nativeOutside(WrapperMountedFluidStorage.class, "getResource", int.class)
						|| insert && methods.nativeTransferOutside(WrapperMountedFluidStorage.class, "insert")
						|| extract && methods.nativeTransferOutside(WrapperMountedFluidStorage.class, "extract"));
			}
		};
	}
}
