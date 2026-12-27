package com.simibubi.create.content.contraptions.elevator;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ElevatorPulleyRenderer extends KineticBlockEntityRenderer<ElevatorPulleyBlockEntity> {

	enum Part {
		MAGNET, HALF_BELT, BELT
	}

	record Segment(Part part, float offset, int light) {
	}

	public static class State extends KineticRenderState {
		@Nullable BlockState pulley;
		float offset;
		float facingAngle;
		float beltScroll;
		final List<Segment> segments = new ArrayList<>();
	}

	public ElevatorPulleyRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ElevatorPulleyBlockEntity be, KineticRenderState renderState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = (State) renderState;
		state.segments.clear();
		BlockState blockState = be.getBlockState();
		state.pulley = blockState;
		Level world = be.getLevel();
		if (world == null)
			return;
		BlockPos pos = be.getBlockPos();

		float offset = PulleyRenderer.getBlockEntityOffset(partialTicks, be);
		boolean running = PulleyRenderer.isPulleyRunning(be);
		state.offset = offset;
		state.facingAngle = 180 + AngleHelper.horizontalAngle(blockState.getValue(ElevatorPulleyBlock.HORIZONTAL_FACING));

		if (running || offset == 0)
			state.segments.add(segment(world, Part.MAGNET, offset, pos));
		if (offset == 0)
			return;

		SpriteShiftEntry beltShift = AllSpriteShifts.ELEVATOR_BELT;
		float spriteSize = beltShift.getTarget()
			.getV1()
			- beltShift.getTarget()
				.getV0();
		double beltScroll = (-(offset + .5) - Math.floor(-(offset + .5))) / 2;
		state.beltScroll = (float) beltScroll * spriteSize;

		float f = offset % 1;
		if (f < .25f || f > .75f)
			state.segments.add(segment(world, Part.HALF_BELT, f > .75f ? f - 1 : f, pos));

		if (!running)
			return;
		for (int i = 0; i < offset - .25f; i++)
			state.segments.add(segment(world, Part.BELT, offset - i, pos));
	}

	private static Segment segment(Level world, Part part, float offset, BlockPos pulleyPos) {
		return new Segment(part, offset, LevelRenderer.getLightCoords(world, pulleyPos.below((int) offset)));
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, ms, collector, camera);
		State state = (State) kineticState;
		BlockState blockState = state.pulley;
		if (blockState == null)
			return;

		SuperByteBuffer coil = CachedBuffers.partialFacing(AllPartialModels.ELEVATOR_COIL, blockState,
			blockState.getValue(ElevatorPulleyBlock.HORIZONTAL_FACING));
		AbstractPulleyRenderer.scrollCoil(coil, AllSpriteShifts.ELEVATOR_COIL, state.offset, 2)
			.light(state.lightCoords)
			.submit(ms, collector);

		for (Segment segment : state.segments) {
			SuperByteBuffer part = switch (segment.part()) {
			case MAGNET -> CachedBuffers.partial(AllPartialModels.ELEVATOR_MAGNET, blockState);
			case HALF_BELT -> CachedBuffers.partial(AllPartialModels.ELEVATOR_BELT_HALF, blockState)
				.shiftUVScrolling(AllSpriteShifts.ELEVATOR_BELT, state.beltScroll);
			case BELT -> CachedBuffers.partial(AllPartialModels.ELEVATOR_BELT, blockState)
				.shiftUVScrolling(AllSpriteShifts.ELEVATOR_BELT, state.beltScroll);
			};
			part.center()
				.rotateYDegrees(state.facingAngle)
				.uncenter()
				.translate(0, -segment.offset(), 0)
				.light(segment.light())
				.submit(ms, collector);
		}
	}

	@Override
	protected BlockState getRenderedBlockState(ElevatorPulleyBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public AABB getRenderBoundingBox(ElevatorPulleyBlockEntity be) {
		return be.getRenderBoundingBox();
	}

}
