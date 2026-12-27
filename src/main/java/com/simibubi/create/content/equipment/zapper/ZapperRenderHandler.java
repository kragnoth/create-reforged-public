package com.simibubi.create.content.equipment.zapper;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.foundation.lib.outliner.Outliner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ZapperRenderHandler extends ShootableGadgetRenderHandler {

	private final List<LaserBeam> beams = new ArrayList<>();

	@Override
	protected boolean appliesTo(ItemStack stack) {
		return stack.getItem() instanceof ZapperItem;
	}

	@Override
	public void tick() {
		super.tick();
		beams.removeIf(b -> b.intensity < .1f);
		for (LaserBeam beam : beams) {
			Outliner.getInstance()
				.endChasingLine(beam, beam.start, beam.end, 1 - beam.intensity, false)
				.disableLineNormals()
				.colored(0xffffff)
				.lineWidth(beam.intensity * 1 / 8f);
			beam.intensity *= .6f;
		}
	}

	@Override
	protected void transformTool(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {
		ms.translate(flip * -0.1f, 0.1f, -0.4f);
		ms.mulPose(Axis.YP.rotationDegrees(flip * 5.0F));
	}

	@Override
	protected void transformHand(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {}

	@Override
	protected void playSound(InteractionHand hand, Vec3 position) {
		float pitch = hand == InteractionHand.MAIN_HAND ? 0.1f : 0.9f;
		Minecraft mc = Minecraft.getInstance();
		AllSoundEvents.WORLDSHAPER_PLACE.play(mc.level, mc.player, position, 0.1f, pitch);
	}

	public void addBeam(LaserBeam beam) {
		ClientLevel world = Minecraft.getInstance().level;
		RandomSource random = world.getRandom();
		Vec3 end = beam.end;
		for (int i = 0; i < 10; i++) {
			world.addParticle(ParticleTypes.END_ROD, end.x, end.y, end.z, spread(random), spread(random),
				spread(random));
			world.addParticle(ParticleTypes.FIREWORK, end.x + spread(random), end.y + spread(random),
				end.z + spread(random), 0, 0, 0);
		}
		beams.add(beam);
	}

	private static double spread(RandomSource random) {
		return (random.nextDouble() - .5d) * .2f;
	}

	public static class LaserBeam {
		float intensity = 1;
		final Vec3 start;
		final Vec3 end;

		public LaserBeam(Vec3 start, Vec3 end) {
			this.start = start;
			this.end = end;
		}
	}

}
