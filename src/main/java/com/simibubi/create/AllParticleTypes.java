package com.simibubi.create;

import net.minecraft.core.particles.SimpleParticleType;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.foundation.particle.AirParticleData;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticleData;
import com.simibubi.create.content.kinetics.fan.AirFlowParticleData;
import com.simibubi.create.content.kinetics.steamEngine.SteamJetParticleData;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AllParticleTypes {

	public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
		DeferredRegister.create(Registries.PARTICLE_TYPE, Create.ID);

	public static final DeferredHolder<ParticleType<?>, ParticleType<RotationIndicatorParticleData>> ROTATION_INDICATOR =
		register("rotation_indicator", RotationIndicatorParticleData.CODEC, RotationIndicatorParticleData.STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<AirFlowParticleData>> AIR_FLOW =
		register("air_flow", AirFlowParticleData.CODEC, AirFlowParticleData.STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<SteamJetParticleData>> STEAM_JET =
		register("steam_jet", SteamJetParticleData.CODEC, SteamJetParticleData.STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<AirParticleData>> AIR =
		register("air", AirParticleData.CODEC, AirParticleData.STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<FluidParticleData>> FLUID_PARTICLE =
		register("fluid_particle", FluidParticleData.CODEC, FluidParticleData.STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<FluidParticleData>> BASIN_FLUID =
		register("basin_fluid", FluidParticleData.BASIN_CODEC, FluidParticleData.BASIN_STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<FluidParticleData>> FLUID_DRIP =
		register("fluid_drip", FluidParticleData.DRIP_CODEC, FluidParticleData.DRIP_STREAM_CODEC);

	public static final DeferredHolder<ParticleType<?>, ParticleType<com.simibubi.create.content.trains.CubeParticleData>> CUBE =
		register("cube", com.simibubi.create.content.trains.CubeParticleData.CODEC,
			com.simibubi.create.content.trains.CubeParticleData.STREAM_CODEC);
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUL =
		PARTICLE_TYPES.register("soul", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUL_BASE =
		PARTICLE_TYPES.register("soul_base", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUL_PERIMETER =
		PARTICLE_TYPES.register("soul_perimeter", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WIFI =
		PARTICLE_TYPES.register("wifi", () -> new SimpleParticleType(false));
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SOUL_EXPANDING_PERIMETER =
		PARTICLE_TYPES.register("soul_expanding_perimeter", () -> new SimpleParticleType(false));

	private static <T extends ParticleOptions> DeferredHolder<ParticleType<?>, ParticleType<T>> register(String name,
		MapCodec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		return PARTICLE_TYPES.register(name, () -> new ParticleType<T>(false) {
			@Override
			public MapCodec<T> codec() {
				return codec;
			}

			@Override
			public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
				return streamCodec;
			}
		});
	}

	public static void register(IEventBus modEventBus) {
		PARTICLE_TYPES.register(modEventBus);
	}

}
