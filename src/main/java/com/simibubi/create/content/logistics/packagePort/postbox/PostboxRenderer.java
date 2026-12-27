package com.simibubi.create.content.logistics.packagePort.postbox;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.packagePort.PackagePortRenderer;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PostboxRenderer extends PackagePortRenderer<PostboxBlockEntity, PostboxRenderer.State> {

	public static class State extends PackagePortRenderer.State {
		BlockState postbox = Blocks.AIR.defaultBlockState();
		float yRot;
		float flagAngle;
	}

	public PostboxRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PostboxBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.postbox = be.getBlockState();
		state.yRot = 180 - state.postbox.getValue(PostboxBlock.FACING)
			.toYRot();
		state.flagAngle = flagAngle(be, partialTicks);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(state, ms, collector, camera);
		CachedBuffers.partial(AllPartialModels.POSTBOX_FLAG, state.postbox)
			.rotateCentered(Mth.DEG_TO_RAD * state.yRot, Direction.UP)
			.translate(0, 10 / 16f, 2 / 16f)
			.rotateXDegrees(state.flagAngle)
			.translateBack(0, 10 / 16f, 2 / 16f)
			.light(state.lightCoords)
			.submit(ms, collector);
	}

	private static float flagAngle(PostboxBlockEntity be, float partialTicks) {
		float value = be.flag.getValue(partialTicks);
		float progress = (float) (Math.pow(Math.min(value * 5, 1), 2));
		if (be.flag.getChaseTarget() > 0 && !be.flag.settled() && progress == 1) {
			float wiggleProgress = (value - .2f) / .8f;
			progress += (Math.sin(wiggleProgress * (2 * Mth.PI) * 4) / 8f) / Math.max(1, 8f * wiggleProgress);
		}
		return -progress * 90;
	}

}
