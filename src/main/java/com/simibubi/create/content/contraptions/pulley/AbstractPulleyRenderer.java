package com.simibubi.create.content.contraptions.pulley;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractPulleyRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

	public enum Part {
		ROPE, MAGNET, HALF_ROPE, HALF_MAGNET
	}

	public record Segment(Part part, float offset, int light) {
	}

	public static class State extends KineticRenderState {
		public @Nullable BlockState pulleyState;
		public Axis shaftAxis = Axis.X;
		public float offset;
		public final List<Segment> segments = new ArrayList<>();
	}

	private final Partial halfRope;
	private final Partial halfMagnet;

	public AbstractPulleyRenderer(BlockEntityRendererProvider.Context context, Partial halfRope, Partial halfMagnet) {
		super(context);
		this.halfRope = halfRope;
		this.halfMagnet = halfMagnet;
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return AllConfigs.maxRopeLength();
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T be, KineticRenderState renderState, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = (State) renderState;
		state.pulleyState = be.getBlockState();
		state.shaftAxis = getShaftAxis(be);
		state.segments.clear();

		float offset = getOffset(be, partialTicks);
		boolean running = isRunning(be);
		state.offset = offset;
		Level world = be.getLevel();
		BlockPos pos = be.getBlockPos();
		if (world == null)
			return;

		forEachSegment(offset, running, (part, y) -> state.segments.add(segment(world, part, y, pos)));
	}

	@FunctionalInterface
	public interface SegmentConsumer {
		void accept(Part part, float offset);
	}

	public static void forEachSegment(float offset, boolean running, SegmentConsumer consumer) {
		if (running || offset == 0)
			consumer.accept(offset > .25f ? Part.MAGNET : Part.HALF_MAGNET, offset);

		float f = offset % 1;
		if (offset > .75f && (f < .25f || f > .75f))
			consumer.accept(Part.HALF_ROPE, f > .75f ? f - 1 : f);

		if (!running)
			return;

		for (int i = 0; i < offset - 1.25f; i++)
			consumer.accept(Part.ROPE, offset - i - 1);
	}

	private static Segment segment(Level world, Part part, float offset, BlockPos pulleyPos) {
		BlockPos actualPos = pulleyPos.below((int) offset);
		return new Segment(part, offset, LevelRenderer.getLightCoords(world, actualPos));
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack poseStack, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, poseStack, collector, camera);
		State state = (State) kineticState;
		BlockState blockState = state.pulleyState;
		if (blockState == null)
			return;

		scrollCoil(CachedBuffers.partialFacing(getCoil(), blockState, Direction.get(AxisDirection.POSITIVE, state.shaftAxis)),
			getCoilShift(), state.offset, 1)
			.light(state.lightCoords)
			.submit(poseStack, collector);

		for (Segment segment : state.segments) {
			SuperByteBuffer buffer = switch (segment.part()) {
				case ROPE -> renderRope(blockState);
				case MAGNET -> renderMagnet(blockState);
				case HALF_ROPE -> CachedBuffers.partial(halfRope, blockState);
				case HALF_MAGNET -> CachedBuffers.partial(halfMagnet, blockState);
			};
			buffer.translate(0, -segment.offset(), 0)
				.light(segment.light())
				.submit(poseStack, collector);
		}
	}

	protected abstract Axis getShaftAxis(T be);

	protected abstract Partial getCoil();

	protected abstract SpriteShiftEntry getCoilShift();

	protected abstract SuperByteBuffer renderRope(BlockState pulleyState);

	protected abstract SuperByteBuffer renderMagnet(BlockState pulleyState);

	protected abstract float getOffset(T be, float partialTicks);

	protected abstract boolean isRunning(T be);

	@Override
	protected BlockState getRenderedBlockState(T be) {
		return shaft(getShaftAxis(be));
	}

	public static SuperByteBuffer scrollCoil(SuperByteBuffer sbb, SpriteShiftEntry coilShift, float offset,
		float speedModifier) {
		if (offset == 0)
			return sbb;
		float spriteSize = coilShift.getTarget()
			.getV1()
			- coilShift.getTarget()
				.getV0();
		offset *= speedModifier / 2;
		double coilScroll = -(offset + 3 / 16f) - Math.floor((offset + 3 / 16f) * -2) / 2;
		return sbb.shiftUVScrolling(coilShift, (float) coilScroll * spriteSize);
	}

}
