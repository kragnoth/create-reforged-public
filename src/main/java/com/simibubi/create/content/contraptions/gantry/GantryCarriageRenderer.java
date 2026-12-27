package com.simibubi.create.content.contraptions.gantry;

import net.minecraft.world.level.block.Blocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class GantryCarriageRenderer extends KineticBlockEntityRenderer<GantryCarriageBlockEntity> {
	public static class State extends KineticRenderState {
		BlockState carriage = Blocks.AIR.defaultBlockState();
		float cogAngle;
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(GantryCarriageBlockEntity be, KineticRenderState renderState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = (State) renderState;
		BlockState blockState = be.getBlockState();
		state.carriage = blockState;
		state.cogAngle = cogAngle(be);
	}

	static float cogAngle(GantryCarriageBlockEntity be) {
		Direction facing = be.getBlockState()
			.getValue(GantryCarriageBlock.FACING);
		Axis rotationAxis = getRotationAxisOf(be);
		BlockPos visualPos = facing.getAxisDirection() == AxisDirection.POSITIVE ? be.getBlockPos()
			: be.getBlockPos()
				.relative(facing.getOpposite());
		float angleForBE = getAngleForBE(be, visualPos, rotationAxis);

		Axis gantryAxis = Axis.X;
		for (Axis axis : Iterate.axes)
			if (axis != rotationAxis && axis != facing.getAxis())
				gantryAxis = axis;

		if (gantryAxis == Axis.X)
			if (facing == Direction.UP)
				angleForBE *= -1;
		if (gantryAxis == Axis.Y)
			if (facing == Direction.NORTH || facing == Direction.EAST)
				angleForBE *= -1;
		return angleForBE;
	}

	public GantryCarriageRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, ms, collector, camera);
		State state = (State) kineticState;
		BlockState blockState = state.carriage;
		if (!blockState.hasProperty(GantryCarriageBlock.FACING))
			return;
		Direction facing = blockState.getValue(GantryCarriageBlock.FACING);
		Boolean alongFirst = blockState.getValue(GantryCarriageBlock.AXIS_ALONG_FIRST_COORDINATE);
		CachedBuffers.partial(AllPartialModels.GANTRY_COGS, blockState)
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.rotateYDegrees(alongFirst ^ facing.getAxis() == Axis.X ? 0 : 90)
			.translate(0, -9 / 16f, 0)
			.rotateXDegrees(-state.cogAngle)
			.translate(0, 9 / 16f, 0)
			.uncenter()
			.light(state.lightCoords)
			.submit(ms, collector);
	}

	public static float getAngleForBE(KineticBlockEntity be, final BlockPos pos, Axis axis) {
		float time = AnimationTickHolder.getRenderTime(be.getLevel());
		float offset = getRotationOffsetForPosition(be, pos, axis);
		return (time * be.getSpeed() * 3f / 20 + offset) % 360;
	}

	@Override
	protected BlockState getRenderedBlockState(GantryCarriageBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

}
