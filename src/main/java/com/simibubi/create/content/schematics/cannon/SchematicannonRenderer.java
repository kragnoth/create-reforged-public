package com.simibubi.create.content.schematics.cannon;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForBelt;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForBlockState;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForEntity;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SchematicannonRenderer implements BlockEntityRenderer<SchematicannonBlockEntity, SchematicannonRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public float yaw;
		public float pitch;
		public float recoil;
		public boolean visualized;
		public final List<Flying> flying = new ArrayList<>();
	}

	public record Flying(Vec3 offset, float progress, @Nullable BlockModelRenderState block,
		@Nullable ItemStackRenderState item) {
	}

	private final ItemModelResolver itemModelResolver;
	private final BlockModelResolver blockModelResolver;

	public SchematicannonRenderer(BlockEntityRendererProvider.Context context) {
		itemModelResolver = context.itemModelResolver();
		blockModelResolver = context.blockModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SchematicannonBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		double[] angles = getCannonAngles(be, be.getBlockPos(), partialTicks);
		state.yaw = (float) angles[0];
		state.pitch = (float) angles[1];
		state.recoil = (float) getRecoil(be, partialTicks);
		state.visualized = KineticBlockEntityRenderer.hasVisual(be);
		state.flying.clear();
		for (LaunchedItem launched : be.flyingBlocks)
			if (launched.ticksRemaining != 0)
				extractLaunched(be, launched, state, partialTicks);
	}

	private void extractLaunched(SchematicannonBlockEntity be, LaunchedItem launched, State state, float partialTicks) {
		Vec3 start = Vec3.atCenterOf(be.getBlockPos()
			.above());
		Vec3 target = Vec3.atCenterOf(launched.target);
		Vec3 distance = target.subtract(start);

		double yDifference = target.y - start.y;
		double throwHeight = Math.sqrt(distance.lengthSqr()) * .6f + yDifference;
		Vec3 cannonOffset = distance.add(0, throwHeight, 0)
			.normalize()
			.scale(2);
		start = start.add(cannonOffset);
		yDifference = target.y - start.y;

		float t = ((float) launched.totalTicks - (launched.ticksRemaining + 1 - partialTicks)) / launched.totalTicks;
		Vec3 blockLocationXZ = target.subtract(start)
			.scale(t)
			.multiply(1, 0, 1);

		double yOffset = 2 * (1 - t) * t * throwHeight + t * t * yDifference;
		Vec3 offset = blockLocationXZ.add(0.5, yOffset + 1.5, 0.5)
			.add(cannonOffset);

		if (launched instanceof ForBlockState forBlock) {
			BlockState blockState = launched instanceof ForBelt ? AllBlocks.SHAFT.get()
				.defaultBlockState() : forBlock.state;
			BlockModelRenderState model = new BlockModelRenderState();
			blockModelResolver.update(model, blockState, KineticBlockEntityRenderer.DISPLAY_CONTEXT);
			state.flying.add(new Flying(offset, t, model, null));
		} else if (launched instanceof ForEntity) {
			ItemStackRenderState item = new ItemStackRenderState();
			itemModelResolver.updateForTopItem(item, launched.stack, ItemDisplayContext.GROUND, be.getLevel(), null, 0);
			state.flying.add(new Flying(offset, t, null, item));
		}

		if (launched.ticksRemaining == launched.totalTicks && be.firstRenderTick) {
			start = start.subtract(.5, .5, .5);
			be.firstRenderTick = false;
			RandomSource r = be.getLevel()
				.getRandom();
			for (int i = 0; i < 10; i++) {
				double sX = cannonOffset.x * .01f;
				double sY = (cannonOffset.y + 1) * .01f;
				double sZ = cannonOffset.z * .01f;
				double rX = r.nextFloat() - sX * 40;
				double rY = r.nextFloat() - sY * 40;
				double rZ = r.nextFloat() - sZ * 40;
				be.getLevel()
					.addParticle(ParticleTypes.CLOUD, start.x + rX, start.y + rY, start.z + rZ, sX, sY, sZ);
			}
		}
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		int light = state.lightCoords;
		for (Flying flying : state.flying) {
			ms.pushPose();
			ms.translate(flying.offset.x, flying.offset.y, flying.offset.z);
			ms.translate(.125f, .125f, .125f);
			ms.mulPose(Axis.YP.rotationDegrees(360 * flying.progress));
			ms.mulPose(Axis.XP.rotationDegrees(360 * flying.progress));
			ms.translate(-.125f, -.125f, -.125f);
			float scale = flying.block != null ? .3f : 1.2f;
			ms.scale(scale, scale, scale);
			if (flying.block != null)
				flying.block.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
			else if (flying.item != null)
				flying.item.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();
		}

		if (state.visualized)
			return;
		float yaw = (state.yaw + 90) * Mth.DEG_TO_RAD;
		CachedBuffers.partial(AllPartialModels.SCHEMATICANNON_CONNECTOR, Blocks.AIR.defaultBlockState())
			.translate(.5f, 0, .5f)
			.rotate(yaw, Direction.UP)
			.translate(-.5f, 0, -.5f)
			.light(light)
			.submit(ms, collector);
		CachedBuffers.partial(AllPartialModels.SCHEMATICANNON_PIPE, Blocks.AIR.defaultBlockState())
			.translate(.5f, 15 / 16f, .5f)
			.rotate(yaw, Direction.UP)
			.rotate(state.pitch * Mth.DEG_TO_RAD, Direction.SOUTH)
			.translate(-.5f, -15 / 16f, -.5f)
			.translate(0, -state.recoil / 100, 0)
			.light(light)
			.submit(ms, collector);
	}

	public static double[] getCannonAngles(SchematicannonBlockEntity blockEntity, BlockPos pos, float partialTicks) {
		double yaw;
		double pitch;

		BlockPos target = blockEntity.printer.getCurrentTarget();
		if (target != null) {

			Vec3 diff = Vec3.atLowerCornerOf(target.subtract(pos));
			if (blockEntity.previousTarget != null) {
				diff = (Vec3.atLowerCornerOf(blockEntity.previousTarget)
					.add(Vec3.atLowerCornerOf(target.subtract(blockEntity.previousTarget))
						.scale(partialTicks))).subtract(Vec3.atLowerCornerOf(pos));
			}

			double diffX = diff.x();
			double diffZ = diff.z();
			yaw = Mth.atan2(diffX, diffZ);
			yaw = yaw / Math.PI * 180;

			float distance = Mth.sqrt((float) (diffX * diffX + diffZ * diffZ));
			double yOffset = 0 + distance * 2f;
			pitch = Mth.atan2(distance, diff.y() * 3 + yOffset);
			pitch = pitch / Math.PI * 180 + 10;

		} else {
			yaw = blockEntity.defaultYaw;
			pitch = 40;
		}

		return new double[] { yaw, pitch };
	}

	public static double getRecoil(SchematicannonBlockEntity blockEntity, float partialTicks) {
		double recoil = 0;

		for (LaunchedItem launched : blockEntity.flyingBlocks) {

			if (launched.ticksRemaining == 0)
				continue;

			if ((launched.ticksRemaining + 1 - partialTicks) > launched.totalTicks - 10)
				recoil = Math.max(recoil, (launched.ticksRemaining + 1 - partialTicks) - launched.totalTicks + 10);
		}

		return recoil;
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 128;
	}

	@Override
	public AABB getRenderBoundingBox(SchematicannonBlockEntity be) {
		return AABB.INFINITE;
	}
}
