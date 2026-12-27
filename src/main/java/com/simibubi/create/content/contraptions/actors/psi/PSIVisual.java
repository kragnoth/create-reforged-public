package com.simibubi.create.content.contraptions.actors.psi;

import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;

public class PSIVisual extends PartsVisual<PortableStorageInterfaceBlockEntity> implements AnimatedVisual {

	private final TransformedInstance middle, top;

	public PSIVisual(VisualizationContext context, PortableStorageInterfaceBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		middle = part(PortableStorageInterfaceRenderer.getMiddleForState(blockState, false));
		top = part(PortableStorageInterfaceRenderer.getTopForState(blockState));
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float progress = blockEntity.getExtensionDistance(partialTick);
		boolean lit = blockEntity.isConnected();
		if (!changed(progress, lit ? 1 : 0))
			return;
		swap(middle, PortableStorageInterfaceRenderer.getMiddleForState(blockState, lit));
		pose(middle, progress * 0.5f + 0.375f);
		pose(top, progress);
	}

	private void pose(TransformedInstance part, float height) {
		Direction facing = blockState.getValue(PortableStorageInterfaceBlock.FACING);
		place(part).center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.uncenter()
			.translate(0, height, 0)
			.setChanged();
	}

	@Override
	protected float reach() {
		return 2;
	}

}
