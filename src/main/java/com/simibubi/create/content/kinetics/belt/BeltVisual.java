package com.simibubi.create.content.kinetics.belt;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.ScrollInstance;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

public class BeltVisual extends KineticBlockEntityVisual<BeltBlockEntity> {

	private static final float SCROLL_PER_TICK = 1f / (31.5f * 16f);

	private final boolean diagonal;
	private final ScrollInstance top;
	private final @Nullable ScrollInstance bottom;
	private final TransformedInstance cover;

	public BeltVisual(VisualizationContext context, BeltBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		diagonal = blockState.getValue(BeltBlock.SLOPE)
			.isDiagonal();
		top = surface(false);
		bottom = diagonal ? null : surface(true);

		cover = part(blockState.getValue(BeltBlock.HORIZONTAL_FACING)
			.getAxis() == Axis.X ? AllPartialModels.ANDESITE_BELT_COVER_X : AllPartialModels.ANDESITE_BELT_COVER_Z);
		if (blockEntity.hasPulley())
			spin(AllPartialModels.BELT_PULLEY, Direction.UP, Direction.UP, rotationAxis());
		update(partialTick);
	}

	private void spin(Partial pulley, Direction from, Direction to, Axis axis) {
		spin(Models.partial(pulley.flywheel(), axis, (a, ms) -> {
			ms.translate(.5f, .5f, .5f);
			if (a == Axis.X)
				ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90));
			if (a == Axis.Y)
				ms.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
			ms.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
			ms.translate(-.5f, -.5f, -.5f);
		}), from, to, pos, part -> part.setup(blockEntity));
	}

	private ScrollInstance surface(boolean bottom) {
		ScrollInstance surface = add(AllInstanceTypes.SCROLLING,
			Models.partial(BeltRenderer.getBeltPartial(blockState, bottom || diagonal)
				.flywheel()),
			pos);
		return surface.position(getVisualPosition())
			.rotation(BeltRenderer.rotation(blockState));
	}

	@Override
	public void update(float partialTick) {
		super.update(partialTick);
		scroll(top, diagonal);
		if (bottom != null)
			scroll(bottom, true);
		if (blockState.getValue(BeltBlock.CASING) && blockEntity.covered)
			place(cover);
		else
			cover.setZeroTransform();
		cover.setChanged();
	}

	private void scroll(ScrollInstance surface, boolean bottom) {
		float speed = blockEntity.getSpeed();
		if (speed == 0 && blockEntity.color.isEmpty())
			surface.originalSprite();
		else
			surface.setSpriteShift(
				BeltRenderer.getSpriteShiftEntry(blockEntity.color.orElse(null), diagonal, bottom), 1,
				BeltRenderer.scrollSize(diagonal));
		surface.speed(0, BeltRenderer.scrollDirection(blockState) * speed * SCROLL_PER_TICK)
			.offset(0, bottom ? .5f : 0)
			.setChanged();
	}

}
