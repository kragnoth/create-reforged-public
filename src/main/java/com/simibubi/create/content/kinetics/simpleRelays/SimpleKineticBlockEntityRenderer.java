package com.simibubi.create.content.kinetics.simpleRelays;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;

public class SimpleKineticBlockEntityRenderer extends KineticBlockEntityRenderer<SimpleKineticBlockEntity> {

	public SimpleKineticBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void extractModel(SimpleKineticBlockEntity be, KineticRenderState state) {
		if (!ICogWheel.isLargeCog(be.getBlockState())) {
			super.extractModel(be, state);
			return;
		}

		state.renderBlockModel = false;
		state.partial = null;
		state.orientedPart = AllPartialModels.SHAFTLESS_LARGE_COGWHEEL.get(state.axis);
		state.secondaryPart = AllPartialModels.COGWHEEL_SHAFT.get(state.axis);
		state.secondaryAngle = getAngleForLargeCogShaft(be, state.axis, state.partialTicks);
	}

	public static float getAngleForLargeCogShaft(SimpleKineticBlockEntity be, Axis axis, float partialTicks) {
		BlockPos pos = be.getBlockPos();
		float offset = getShaftAngleOffset(axis, pos);
		float time = getRenderTime(be.getLevel(), partialTicks);
		return ((time * be.getSpeed() * 3f / 10 + offset) % 360) / 180 * (float) Math.PI;
	}

	public static float getShaftAngleOffset(Axis axis, BlockPos pos) {
		return shouldOffset(axis, pos) ? 22.5f : 0;
	}

}
