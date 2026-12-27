package com.simibubi.create.content.fluids.particle;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jspecify.annotations.Nullable;

public class BasinFluidParticle extends FluidStackParticle {

	private final BlockPos basinPos;
	private final @Nullable Vec3 targetPos;
	private final Vec3 centerOfBasin;
	private final float yOffset;

	public BasinFluidParticle(ClientLevel world, FluidStack fluid, double x, double y, double z, double vx, double vy,
		double vz) {
		super(world, fluid, x, y, z, vx, vy, vz);
		gravity = 0;
		xd = 0;
		yd = 0;
		zd = 0;
		yOffset = world.getRandom()
			.nextFloat() * 1 / 32f;
		quadSize = 0;
		lifetime = 60;
		Vec3 currentPos = new Vec3(x, y + yOffset, z);
		basinPos = BlockPos.containing(currentPos);
		centerOfBasin = VecHelper.getCenterOf(basinPos);

		if (vx == 0) {
			targetPos = null;
			return;
		}

		lifetime = 20;
		Vec3 diff = currentPos.subtract(centerOfBasin)
			.multiply(1, 0, 1)
			.normalize()
			.scale(.375);
		targetPos = centerOfBasin.add(diff);
		xo = centerOfBasin.x;
		zo = centerOfBasin.z;
	}

	@Override
	public void tick() {
		super.tick();
		quadSize = targetPos != null ? Math.max(1 / 32f, ((1f * age) / lifetime) / 8)
			: 1 / 8f * (1 - ((Math.abs(age - (lifetime / 2)) / (1f * lifetime))));

		if (age % 2 == 0) {
			if (!(level.getBlockEntity(basinPos) instanceof BasinBlockEntity basin)) {
				remove();
				return;
			}

			float totalUnits = basin.getTotalFluidUnits(0);
			if (totalUnits < 1)
				totalUnits = 0;
			float fluidLevel = Mth.clamp(totalUnits / 2000, 0, 1);
			y = 2 / 16f + basinPos.getY() + 12 / 16f * fluidLevel + yOffset;
		}

		if (targetPos != null) {
			float progress = (1f * age) / lifetime;
			Vec3 currentPos = centerOfBasin.add(targetPos.subtract(centerOfBasin)
				.scale(progress));
			x = currentPos.x;
			z = currentPos.z;
		}
	}

	@Override
	public FacingCameraMode getFacingCameraMode() {
		return (target, camera, partialTick) -> target.set(-1, 0, 0, 1)
			.normalize();
	}

	@Override
	protected boolean canEvaporate() {
		return false;
	}

}
