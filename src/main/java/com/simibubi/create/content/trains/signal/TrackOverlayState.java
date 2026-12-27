package com.simibubi.create.content.trains.signal;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import dev.engine_room.flywheel.lib.transform.TransformStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TrackOverlayState {

	private final PoseStack transform = new PoseStack();
	private @Nullable Partial model;
	private BlockState trackState;
	private int light;

	public void clear() {
		model = null;
	}

	public void extract(BlockPos origin, Level level, TrackTargetingBehaviour<?> target, RenderedTrackOverlayType type) {
		model = null;
		BlockPos targetPosition = target.getGlobalPosition();
		trackState = level.getBlockState(targetPosition);
		if (!(trackState.getBlock() instanceof ITrackBlock track))
			return;
		while (!transform.isEmpty())
			transform.popPose();
		transform.setIdentity();
		BlockPos offset = targetPosition.subtract(origin);
		transform.translate(offset.getX(), offset.getY(), offset.getZ());
		model = track.prepareTrackOverlay(TransformStack.of(transform), level, targetPosition, trackState,
			target.getTargetBezier(), target.getTargetDirection(), type);
		light = LevelRenderer.getLightCoords(level, targetPosition);
	}

	public void submit(PoseStack ms, SubmitNodeCollector collector) {
		if (model == null)
			return;
		ms.pushPose();
		ms.mulPose(transform.last()
			.pose());
		CachedBuffers.partial(model, trackState)
			.light(light)
			.submit(ms, collector);
		ms.popPose();
	}

}
