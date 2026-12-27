package com.simibubi.create.content.trains.signal;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.OverlayState;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour;
import com.simibubi.create.content.trains.track.TrackTargetingBehaviour.RenderedTrackOverlayType;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SignalVisual extends AbstractBlockEntityVisual<SignalBlockEntity> implements SimpleTickableVisual {
	private final TransformedInstance signalLight;
	private final TransformedInstance signalOverlay;

	private boolean previousIsRedLight;
	private @Nullable OverlayState previousOverlayState;
	private @Nullable BlockPos overlayPos;
	private boolean overlayHidden;

	public SignalVisual(VisualizationContext ctx, SignalBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);

		signalLight = ctx.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.SIGNAL_OFF.flywheel()))
			.createInstance();

		signalOverlay = ctx.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.TRACK_SIGNAL_OVERLAY.flywheel()))
			.createInstance();

		setupVisual();
	}

	@Override
	public void tick(Context context) {
		setupVisual();
	}

	@Override
	public void updateLight(float partialTick) {
		if (!previousIsRedLight)
			relight(signalLight);
		relightOverlay();
	}

	private void relightOverlay() {
		if (overlayPos != null)
			signalOverlay.light(LevelRenderer.getLightCoords(level, overlayPos))
				.setChanged();
	}

	@Override
	protected void _delete() {
		signalLight.delete();
		signalOverlay.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(signalLight);
	}

	private void setupVisual() {
		SignalState signalState = blockEntity.getState();
		boolean isRedLight = signalState.isRedLight(AnimationTickHolder.getRenderTime(blockEntity.getLevel()));

		if (isRedLight != previousIsRedLight) {
			Partial partial = isRedLight ? AllPartialModels.SIGNAL_ON : AllPartialModels.SIGNAL_OFF;
			instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()))
				.stealInstance(signalLight);
			if (isRedLight)
				signalLight.light(LightCoordsUtil.FULL_BRIGHT);
			else
				relight(signalLight);
			previousIsRedLight = isRedLight;
		}

		signalLight.setIdentityTransform()
			.translate(getVisualPosition())
			.setChanged();

		OverlayState overlayState = blockEntity.getOverlay();
		TrackTargetingBehaviour<SignalBoundary> target = blockEntity.edgePoint;
		BlockPos targetPosition = target.getGlobalPosition();
		Level level = blockEntity.getLevel();
		BlockState trackState = level.getBlockState(targetPosition);

		if (!(trackState.getBlock() instanceof ITrackBlock trackBlock) || overlayState == OverlayState.SKIP) {
			hideOverlay();
			return;
		}

		if (overlayState == previousOverlayState && targetPosition.equals(overlayPos))
			return;

		RenderedTrackOverlayType type = overlayState == OverlayState.DUAL ? RenderedTrackOverlayType.DUAL_SIGNAL
			: RenderedTrackOverlayType.SIGNAL;
		signalOverlay.setIdentityTransform()
			.translate(targetPosition.subtract(renderOrigin()));
		Partial partial = trackBlock.prepareTrackOverlay(signalOverlay, level, targetPosition, trackState,
			target.getTargetBezier(), target.getTargetDirection(), type);
		if (partial == null) {
			hideOverlay();
			return;
		}
		instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()))
			.stealInstance(signalOverlay);
		signalOverlay.setChanged();
		overlayHidden = false;
		previousOverlayState = overlayState;
		overlayPos = targetPosition.immutable();
		relightOverlay();
	}

	private void hideOverlay() {
		if (overlayHidden)
			return;
		overlayHidden = true;
		previousOverlayState = null;
		overlayPos = null;
		signalOverlay.setZeroTransform()
			.setChanged();
	}
}
