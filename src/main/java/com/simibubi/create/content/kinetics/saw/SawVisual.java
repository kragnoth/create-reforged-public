package com.simibubi.create.content.kinetics.saw;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class SawVisual extends KineticBlockEntityVisual<SawBlockEntity> {

	private final TransformedInstance blade;

	public SawVisual(VisualizationContext context, SawBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		Direction facing = blockState.getValue(SawBlock.FACING);
		if (facing.getAxis()
			.isHorizontal())
			halfShaft(facing.getOpposite());
		else
			shaft();

		blade = part(SawRenderer.bladeModel(blockState, blockEntity.getSpeed()));
		place(blade);
		if (!SawBlock.isHorizontal(blockState) && blockState.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE))
			blade.rotateYCenteredDegrees(90);
		face(blade, facing).setChanged();
	}

	@Override
	public void update(float partialTick) {
		super.update(partialTick);
		swap(blade, SawRenderer.bladeModel(blockState, blockEntity.getSpeed()));
		blade.setChanged();
	}

}
