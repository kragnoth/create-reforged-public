package com.simibubi.create.content.kinetics.steamEngine;

import java.util.List;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class SteamEngineVisual extends PartsVisual<SteamEngineBlockEntity> implements AnimatedVisual {

	private final TransformedInstance piston, linkage, connector;

	public SteamEngineVisual(VisualizationContext context, SteamEngineBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		piston = part(AllPartialModels.ENGINE_PISTON);
		linkage = part(AllPartialModels.ENGINE_LINKAGE);
		connector = part(AllPartialModels.ENGINE_CONNECTOR);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		Float target = blockEntity.getTargetAngle(partialTick);
		PoweredShaftBlockEntity shaft = blockEntity.getShaft();
		Axis axis = shaft == null ? Axis.Y : KineticBlockEntityRenderer.getRotationAxisOf(shaft);
		if (!changed(target == null ? Float.NaN : target, axis.ordinal()))
			return;
		if (target == null) {
			for (TransformedInstance part : List.of(piston, linkage, connector))
				part.setZeroTransform()
					.setChanged();
			return;
		}

		float angle = target;
		Direction facing = SteamEngineBlock.getFacing(blockState);
		Axis facingAxis = facing.getAxis();
		boolean roll90 = facingAxis.isHorizontal() && axis == Axis.Y || facingAxis.isVertical() && axis == Axis.Z;
		float sine = 6 / 16f * Mth.sin(angle);
		float height = sine - Mth.sqrt(Mth.square(14 / 16f) - Mth.square(6 / 16f) * Mth.square(Mth.cos(angle)));
		float tilt = (float) Math.acos(Math.abs(height - sine) / (14 / 16f)) * (Mth.cos(angle) >= 0 ? 1f : -1f);

		onEngine(piston, facing, roll90).translate(0, height + 20 / 16f, 0)
			.setChanged();
		onEngine(linkage, facing, roll90).translate(0, 1 + height + 20 / 16f, 0)
			.translate(0, 4 / 16f, 8 / 16f)
			.rotateX(tilt)
			.translate(0, -4 / 16f, -8 / 16f)
			.setChanged();
		onEngine(connector, facing, roll90).translate(0, 2, 0)
			.rotateXCentered(-(angle + Mth.HALF_PI))
			.setChanged();
	}

	private TransformedInstance onEngine(TransformedInstance part, Direction facing, boolean roll90) {
		return place(part).center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing) + 90)
			.rotateYDegrees(roll90 ? -90 : 0)
			.uncenter();
	}

	@Override
	protected float reach() {
		return 3;
	}

}
