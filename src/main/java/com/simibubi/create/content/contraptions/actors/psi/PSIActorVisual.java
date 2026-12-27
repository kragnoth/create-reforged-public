package com.simibubi.create.content.contraptions.actors.psi;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;

public class PSIActorVisual extends ActorVisual {

	private final TransformedInstance middle;
	private final TransformedInstance top;
	private boolean lit;

	public PSIActorVisual(VisualizationContext ctx, BlockGetter world, MovementContext context) {
		super(ctx, world, context);
		middle = instancerProvider.instancer(InstanceTypes.TRANSFORMED,
				Models.partial(PortableStorageInterfaceRenderer.getMiddleForState(context.state, false).flywheel()))
			.createInstance();
		top = instancerProvider.instancer(InstanceTypes.TRANSFORMED,
				Models.partial(PortableStorageInterfaceRenderer.getTopForState(context.state).flywheel()))
			.createInstance();
	}

	@Override
	public void beginFrame() {
		LerpedFloat animation = PortableStorageInterfaceMovement.getAnimation(context);
		boolean nowLit = animation.settled();
		if (nowLit != lit) {
			lit = nowLit;
			instancerProvider.instancer(InstanceTypes.TRANSFORMED,
					Models.partial(PortableStorageInterfaceRenderer.getMiddleForState(context.state, lit).flywheel()))
				.stealInstance(middle);
		}
		float progress = animation.getValue(AnimationTickHolder.getPartialTicks());
		pose(middle, progress * 0.5f + 0.375f);
		pose(top, progress);
	}

	private void pose(TransformedInstance part, float height) {
		Direction facing = context.state.getValue(PortableStorageInterfaceBlock.FACING);
		part.setIdentityTransform()
			.translate(context.localPos)
			.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.uncenter()
			.translate(0, height, 0)
			.setChanged();
	}

	@Override
	protected void _delete() {
		middle.delete();
		top.delete();
	}
}
