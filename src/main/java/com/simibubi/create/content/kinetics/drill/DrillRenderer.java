package com.simibubi.create.content.kinetics.drill;

import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class DrillRenderer extends KineticBlockEntityRenderer<DrillBlockEntity> {

	public DrillRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void extractModel(DrillBlockEntity be, KineticRenderState state) {
		super.extractModel(be, state);
		state.renderBlockModel = false;
		state.partial = AllPartialModels.DRILL_HEAD.get();
		state.partialFacing = be.getBlockState()
			.getValue(DrillBlock.FACING);
	}
}
