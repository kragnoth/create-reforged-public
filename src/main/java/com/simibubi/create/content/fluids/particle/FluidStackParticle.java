package com.simibubi.create.content.fluids.particle;

import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.lib.render.FluidRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidStackParticle extends SingleQuadParticle {

	private final float uo;
	private final float vo;
	private final FluidStack fluid;
	private final int tint;
	private final SingleQuadParticle.Layer layer;

	public FluidStackParticle(ClientLevel world, FluidStack fluid, double x, double y, double z, double vx, double vy,
		double vz) {
		this(world, fluid, getModel(fluid), x, y, z, vx, vy, vz);
	}

	private FluidStackParticle(ClientLevel world, FluidStack fluid, FluidModel model, double x, double y, double z,
		double vx, double vy, double vz) {
		super(world, x, y, z, vx, vy, vz, model.stillMaterial()
			.sprite());

		this.fluid = fluid;
		this.tint = FluidRenderer.tint(model.fluidTintSource(), fluid);
		this.layer = SingleQuadParticle.Layer.bySprite(sprite);

		gravity = 1.0F;
		rCol = 0.8F * (tint >> 16 & 255) / 255.0F;
		gCol = 0.8F * (tint >> 8 & 255) / 255.0F;
		bCol = 0.8F * (tint & 255) / 255.0F;

		xd = vx;
		yd = vy;
		zd = vz;

		quadSize /= 2.0F;
		uo = random.nextFloat() * 3.0F;
		vo = random.nextFloat() * 3.0F;
	}

	private static FluidModel getModel(FluidStack fluid) {
		return Minecraft.getInstance()
			.getModelManager()
			.getFluidStateModelSet()
			.get(fluid.getFluid()
				.defaultFluidState());
	}

	@Override
	protected int getLightCoords(float partialTick) {
		int light = super.getLightCoords(partialTick);
		int emission = fluid.getFluidType()
			.getLightLevel(fluid);
		return LightCoordsUtil.max(light, LightCoordsUtil.pack(emission, 0));
	}

	@Override
	protected float getU0() {
		return sprite.getU((uo + 1.0F) / 4.0F);
	}

	@Override
	protected float getU1() {
		return sprite.getU(uo / 4.0F);
	}

	@Override
	protected float getV0() {
		return sprite.getV(vo / 4.0F);
	}

	@Override
	protected float getV1() {
		return sprite.getV((vo + 1.0F) / 4.0F);
	}

	@Override
	public void tick() {
		super.tick();
		if (!canEvaporate())
			return;
		if (onGround)
			remove();
		if (!removed)
			return;
		if (!onGround && level.getRandom()
			.nextFloat() < 1 / 8f)
			return;

		level.addParticle(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, tint | 0xFF000000), x, y, z, 0, 0, 0);
	}

	protected boolean canEvaporate() {
		return fluid.getFluid() instanceof PotionFluid;
	}

	@Override
	protected SingleQuadParticle.Layer getLayer() {
		return layer;
	}

	public static class Factory implements ParticleProvider<FluidParticleData> {
		@Override
		public Particle createParticle(FluidParticleData data, ClientLevel world, double x, double y, double z,
			double vx, double vy, double vz, RandomSource random) {
			return new FluidStackParticle(world, data.fluid, x, y, z, vx, vy, vz);
		}
	}

	public static class BasinFactory implements ParticleProvider<FluidParticleData> {
		@Override
		public Particle createParticle(FluidParticleData data, ClientLevel world, double x, double y, double z,
			double vx, double vy, double vz, RandomSource random) {
			return new BasinFluidParticle(world, data.fluid, x, y, z, vx, vy, vz);
		}
	}

}
