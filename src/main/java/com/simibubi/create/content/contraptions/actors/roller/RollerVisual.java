package com.simibubi.create.content.contraptions.actors.roller;

import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public class RollerVisual extends PartsVisual<RollerBlockEntity> implements AnimatedVisual {

	private final Direction facing;
	private final TransformedInstance wheel;

	public RollerVisual(VisualizationContext context, RollerBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		facing = blockState.getValue(RollerBlock.FACING);
		wheel = part(AllPartialModels.ROLLER_WHEEL);
		place(part(AllPartialModels.ROLLER_FRAME)).rotateYCenteredDegrees(AngleHelper.horizontalAngle(facing) + 180)
			.setChanged();
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		float angle = RollerRenderer.wheelAngle(level, blockEntity.getAnimatedSpeed());
		if (!changed(angle))
			return;
		place(wheel).translate(0, -.25f, 0)
			.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(17 / 16f))
			.rotateYCenteredDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(-angle)
			.translate(0, -.5f, .5f)
			.rotateYDegrees(90)
			.setChanged();
	}

	@Override
	protected float reach() {
		return 2;
	}

}
