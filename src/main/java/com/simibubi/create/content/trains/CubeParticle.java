package com.simibubi.create.content.trains;

import org.joml.Quaternionf;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class CubeParticle extends SingleQuadParticle {

	private static final Quaternionf[] FACES = { new Quaternionf(), new Quaternionf().rotateY(Mth.PI),
		new Quaternionf().rotateY(Mth.HALF_PI), new Quaternionf().rotateY(-Mth.HALF_PI),
		new Quaternionf().rotateX(Mth.HALF_PI), new Quaternionf().rotateX(-Mth.HALF_PI) };

	protected float scale;
	protected boolean hot;
	private boolean billowing = false;

	public CubeParticle(ClientLevel world, double x, double y, double z, double motionX, double motionY,
		double motionZ, SpriteSet sprites) {
		super(world, x, y, z, sprites.first());
		this.xd = motionX;
		this.yd = motionY;
		this.zd = motionZ;
		setScale(0.2F);
	}

	public void setScale(float scale) {
		this.scale = scale;
		this.setSize(scale * 0.5f, scale * 0.5f);
	}

	public void averageAge(int age) {
		this.lifetime = (int) (age + (random.nextDouble() * 2D - 1D) * 8);
	}

	public void setHot(boolean hot) {
		this.hot = hot;
	}

	@Override
	public void tick() {
		if (this.hot && this.age > 0) {
			if (this.yo == this.y) {
				billowing = true;
				if (this.xd == 0 && this.zd == 0) {
					Vec3 diff = Vec3.atLowerCornerOf(BlockPos.containing(x, y, z))
						.add(0.5, 0.5, 0.5)
						.subtract(x, y, z);
					this.xd = -diff.x * 0.1;
					this.zd = -diff.z * 0.1;
				}
				this.xd *= 1.1;
				this.yd *= 0.9;
				this.zd *= 1.1;
			} else if (billowing) {
				this.yd *= 1.2;
			}
		}
		super.tick();
	}

	@Override
	protected Layer getLayer() {
		return Layer.OPAQUE;
	}

	@Override
	protected int getLightCoords(float partialTicks) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
		Vec3 cam = camera.position();
		float px = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cam.x());
		float py = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cam.y());
		float pz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cam.z());
		double ageMultiplier = 1 - Math.pow(Mth.clamp(age + partialTicks, 0, lifetime), 3) / Math.pow(lifetime, 3);
		float half = (float) (scale * ageMultiplier);
		quadSize = half;
		for (Quaternionf face : FACES) {
			Vec3 normal = new Vec3(face.transform(new org.joml.Vector3f(0, 0, 1)));
			extractRotatedQuad(state, face, px + (float) normal.x * half, py + (float) normal.y * half,
				pz + (float) normal.z * half, partialTicks);
		}
	}

	public static class Factory implements ParticleProvider<CubeParticleData> {
		private final SpriteSet sprites;

		public Factory(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(CubeParticleData data, ClientLevel world, double x, double y, double z,
			double motionX, double motionY, double motionZ, RandomSource random) {
			CubeParticle particle = new CubeParticle(world, x, y, z, motionX, motionY, motionZ, sprites);
			particle.setColor(data.r, data.g, data.b);
			particle.setScale(data.scale);
			particle.averageAge(data.avgAge);
			particle.setHot(data.hot);
			return particle;
		}
	}
}
