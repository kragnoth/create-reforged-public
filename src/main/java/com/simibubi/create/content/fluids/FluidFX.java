package com.simibubi.create.content.fluids;

import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.foundation.fluid.FluidHelper;
import net.createmod.catnip.api.math.VecHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidFX {

	static RandomSource r = RandomSource.create();

	public static void splash(ServerLevel level, BlockPos pos, FluidStack fluidStack) {
		BlockState blockState = fluidStack.getFluid()
			.defaultFluidState()
			.createLegacyBlock();
		if (blockState.isAir())
			return;
		Vec3 center = VecHelper.getCenterOf(pos);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), center.x, center.y, center.z, 20,
			.25, .25, .25, 0);
	}

	public static ParticleOptions getFluidParticle(FluidStack fluid) {
		return new FluidParticleData(AllParticleTypes.FLUID_PARTICLE.get(), fluid);
	}

	public static ParticleOptions getDrippingParticle(FluidStack fluid) {
		if (FluidHelper.isWater(fluid.getFluid()))
			return ParticleTypes.DRIPPING_WATER;
		if (FluidHelper.isLava(fluid.getFluid()))
			return ParticleTypes.DRIPPING_LAVA;
		return new FluidParticleData(AllParticleTypes.FLUID_DRIP.get(), fluid);
	}

	public static void spawnRimParticles(Level world, BlockPos pos, Direction side, int amount, ParticleOptions particle,
		float rimRadius) {
		Vec3 directionVec = Vec3.atLowerCornerOf(side.getUnitVec3i());
		for (int i = 0; i < amount; i++) {
			Vec3 vec = VecHelper.offsetRandomly(Vec3.ZERO, r, 1)
				.normalize();
			vec = VecHelper.clampComponentWise(vec, rimRadius)
				.multiply(VecHelper.axisAlingedPlaneOf(directionVec))
				.add(directionVec.scale(.45 + r.nextFloat() / 16f));
			Vec3 m = vec.scale(.05f);
			vec = vec.add(VecHelper.getCenterOf(pos));

			world.addAlwaysVisibleParticle(particle, vec.x, vec.y - 1 / 16f, vec.z, m.x, m.y, m.z);
		}
	}

	public static void spawnPouringLiquid(Level world, BlockPos pos, int amount, ParticleOptions particle,
		float rimRadius, Vec3 directionVec, boolean inbound) {
		for (int i = 0; i < amount; i++) {
			Vec3 vec = VecHelper.offsetRandomly(Vec3.ZERO, r, rimRadius * .75f);
			vec = vec.multiply(VecHelper.axisAlingedPlaneOf(directionVec))
				.add(directionVec.scale(.5 + r.nextFloat() / 4f));
			Vec3 m = vec.scale(1 / 4f);
			Vec3 centerOf = VecHelper.getCenterOf(pos);
			vec = vec.add(centerOf);
			if (inbound) {
				vec = vec.add(m);
				m = centerOf.add(directionVec.scale(.5))
					.subtract(vec)
					.scale(1 / 16f);
			}
			world.addAlwaysVisibleParticle(particle, vec.x, vec.y - 1 / 16f, vec.z, m.x, m.y, m.z);
		}
	}

}
