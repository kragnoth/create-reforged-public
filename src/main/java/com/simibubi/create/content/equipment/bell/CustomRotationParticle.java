package com.simibubi.create.content.equipment.bell;

import org.joml.Quaternionf;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.util.Mth;

public class CustomRotationParticle extends SimpleAnimatedParticle {

	protected boolean mirror;
	protected int loopLength;

	public CustomRotationParticle(ClientLevel worldIn, double x, double y, double z, SpriteSet spriteSet, float yAccel) {
		super(worldIn, x, y, z, spriteSet, yAccel);
	}

	public void selectSpriteLoopingWithAge(SpriteSet sprite) {
		int loopFrame = age % loopLength;
		this.setSprite(sprite.get(loopFrame, loopLength));
	}

	public Quaternionf getCustomRotation(Camera camera, float partialTicks) {
		Quaternionf quaternion = new Quaternionf(camera.rotation());
		if (roll != 0.0F)
			quaternion.rotateZ(Mth.lerp(partialTicks, oRoll, roll));
		return quaternion;
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float partialTicks) {
		extractRotatedQuad(state, camera, getCustomRotation(camera, partialTicks), partialTicks);
	}

	protected static Quaternionf flat() {
		return new Quaternionf().rotationX(-Mth.HALF_PI);
	}

	@Override
	protected float getU0() {
		return mirror ? super.getU1() : super.getU0();
	}

	@Override
	protected float getU1() {
		return mirror ? super.getU0() : super.getU1();
	}
}
