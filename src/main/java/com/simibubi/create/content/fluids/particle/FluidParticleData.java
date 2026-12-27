package com.simibubi.create.content.fluids.particle;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllParticleTypes;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidParticleData implements ParticleOptions {

	public static final MapCodec<FluidParticleData> CODEC = codec(() -> AllParticleTypes.FLUID_PARTICLE.get());
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> STREAM_CODEC =
		streamCodec(() -> AllParticleTypes.FLUID_PARTICLE.get());

	public static final MapCodec<FluidParticleData> BASIN_CODEC = codec(() -> AllParticleTypes.BASIN_FLUID.get());
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> BASIN_STREAM_CODEC =
		streamCodec(() -> AllParticleTypes.BASIN_FLUID.get());

	public static final MapCodec<FluidParticleData> DRIP_CODEC = codec(() -> AllParticleTypes.FLUID_DRIP.get());
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> DRIP_STREAM_CODEC =
		streamCodec(() -> AllParticleTypes.FLUID_DRIP.get());

	private final ParticleType<FluidParticleData> type;
	final FluidStack fluid;

	public FluidParticleData(ParticleType<FluidParticleData> type, FluidStack fluid) {
		this.type = type;
		this.fluid = fluid;
	}

	private static MapCodec<FluidParticleData> codec(Supplier<ParticleType<FluidParticleData>> type) {
		return FluidStack.CODEC.fieldOf("fluid")
			.xmap(fluid -> new FluidParticleData(type.get(), fluid), data -> data.fluid);
	}

	private static StreamCodec<RegistryFriendlyByteBuf, FluidParticleData> streamCodec(
		Supplier<ParticleType<FluidParticleData>> type) {
		return FluidStack.STREAM_CODEC.map(fluid -> new FluidParticleData(type.get(), fluid), data -> data.fluid);
	}

	@Override
	public ParticleType<?> getType() {
		return type;
	}

}
