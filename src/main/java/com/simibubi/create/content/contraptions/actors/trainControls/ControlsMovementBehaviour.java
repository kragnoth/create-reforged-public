package com.simibubi.create.content.contraptions.actors.trainControls;


import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import net.minecraft.world.item.ItemStack;


public class ControlsMovementBehaviour implements MovementBehaviour {

	public static class LeverAngles {
		public LerpedFloat steering = LerpedFloat.linear();
		public LerpedFloat speed = LerpedFloat.linear();
		public LerpedFloat equipAnimation = LerpedFloat.linear();
	}

	@Override
	public ItemStack canBeDisabledVia(MovementContext context) {
		return null;
	}

	@Override
	public void stopMoving(MovementContext context) {
		context.contraption.entity.stopControlling(context.localPos);
		MovementBehaviour.super.stopMoving(context);
	}

	@Override
	public void tick(MovementContext context) {
		MovementBehaviour.super.tick(context);
		if (!context.world.isClientSide())
			return;
		if (!(context.temporaryData instanceof LeverAngles))
			context.temporaryData = new LeverAngles();
		LeverAngles angles = (LeverAngles) context.temporaryData;
		angles.steering.tickChaser();
		angles.speed.tickChaser();
		angles.equipAnimation.tickChaser();
	}

}
