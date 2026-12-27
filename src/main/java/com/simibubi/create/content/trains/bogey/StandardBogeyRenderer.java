package com.simibubi.create.content.trains.bogey;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;

public class StandardBogeyRenderer implements BogeyRenderer {
	@Override
	public void render(CompoundTag bogeyData, float wheelAngle, float partialTick, PoseStack poseStack,
		SubmitNodeCollector collector, int light, int overlay, boolean inContraption) {
		for (int i : Iterate.zeroAndOne) {
			CachedBuffers.block(AllBlocks.SHAFT.get()
					.defaultBlockState()
					.setValue(ShaftBlock.AXIS, Direction.Axis.Z))
				.translate(-.5f, .25f, i * -1)
				.center()
				.rotateZDegrees(wheelAngle)
				.uncenter()
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);
		}
	}

	public static class Small extends StandardBogeyRenderer {
		@Override
		public void render(CompoundTag bogeyData, float wheelAngle, float partialTick, PoseStack poseStack,
			SubmitNodeCollector collector, int light, int overlay, boolean inContraption) {
			super.render(bogeyData, wheelAngle, partialTick, poseStack, collector, light, overlay, inContraption);

			CachedBuffers.partial(AllPartialModels.BOGEY_FRAME, Blocks.AIR.defaultBlockState())
				.scale(1 - 1 / 512f)
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);

			for (int side : Iterate.positiveAndNegative) {
				CachedBuffers.partial(AllPartialModels.SMALL_BOGEY_WHEELS, Blocks.AIR.defaultBlockState())
					.translate(0, 12 / 16f, side)
					.rotateXDegrees(wheelAngle)
					.light(light)
					.overlay(overlay)
					.submit(poseStack, collector);
			}
		}
	}

	public static class Large extends StandardBogeyRenderer {
		public static final float BELT_RADIUS_PX = 5f;
		public static final float BELT_RADIUS_IN_UV_SPACE = BELT_RADIUS_PX / 16f;

		@Override
		public void render(CompoundTag bogeyData, float wheelAngle, float partialTick, PoseStack poseStack,
			SubmitNodeCollector collector, int light, int overlay, boolean inContraption) {
			super.render(bogeyData, wheelAngle, partialTick, poseStack, collector, light, overlay, inContraption);

			for (int i : Iterate.zeroAndOne) {
				CachedBuffers.block(AllBlocks.SHAFT.get()
						.defaultBlockState()
						.setValue(ShaftBlock.AXIS, Direction.Axis.X))
					.translate(-.5f, .25f, .5f + i * -2)
					.center()
					.rotateXDegrees(wheelAngle)
					.uncenter()
					.light(light)
					.overlay(overlay)
					.submit(poseStack, collector);
			}

			CachedBuffers.partial(AllPartialModels.BOGEY_DRIVE, Blocks.AIR.defaultBlockState())
				.scale(1 - 1 / 512f)
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);

			float spriteSize = AllSpriteShifts.BOGEY_BELT.getTarget()
				.getV1() - AllSpriteShifts.BOGEY_BELT.getTarget()
					.getV0();

			float scroll = BELT_RADIUS_IN_UV_SPACE * Mth.DEG_TO_RAD * wheelAngle;
			scroll = scroll - Mth.floor(scroll);
			scroll = scroll * spriteSize * 0.5f;

			CachedBuffers.partial(AllPartialModels.BOGEY_DRIVE_BELT, Blocks.AIR.defaultBlockState())
				.scale(1 - 1 / 512f)
				.light(light)
				.overlay(overlay)
				.shiftUVScrolling(AllSpriteShifts.BOGEY_BELT, scroll)
				.submit(poseStack, collector);

			CachedBuffers.partial(AllPartialModels.BOGEY_PISTON, Blocks.AIR.defaultBlockState())
				.translate(0, 0, 1 / 4f * Math.sin(AngleHelper.rad(wheelAngle)))
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);

			CachedBuffers.partial(AllPartialModels.LARGE_BOGEY_WHEELS, Blocks.AIR.defaultBlockState())
				.translate(0, 1, 0)
				.rotateXDegrees(wheelAngle)
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);

			CachedBuffers.partial(AllPartialModels.BOGEY_PIN, Blocks.AIR.defaultBlockState())
				.translate(0, 1, 0)
				.rotateXDegrees(wheelAngle)
				.translate(0, 1 / 4f, 0)
				.rotateXDegrees(-wheelAngle)
				.light(light)
				.overlay(overlay)
				.submit(poseStack, collector);
		}
	}
}
