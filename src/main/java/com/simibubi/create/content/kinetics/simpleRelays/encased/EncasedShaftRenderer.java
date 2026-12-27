package com.simibubi.create.content.kinetics.simpleRelays.encased;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class EncasedShaftRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

	public EncasedShaftRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected BlockState getRenderedBlockState(T be) {
		return AllBlocks.SHAFT.get()
			.defaultBlockState()
			.setValue(ShaftBlock.AXIS, getRotationAxisOf(be));
	}

}
