package com.simibubi.create.content.contraptions.minecart;


import com.simibubi.create.AllAttachmentTypes;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

public class MinecartSim2020 {
	public static Vec3 predictNextPositionOf(AbstractMinecart cart) {
		Vec3 position = cart.position();
		Vec3 motion = VecHelper.clamp(cart.getDeltaMovement(), 1f);
		return position.add(motion);
	}

	public static boolean canAddMotion(AbstractMinecart c) {
		if (c instanceof MinecartFurnace furnace)
			return Mth.equal(furnace.push.x, 0)
				&& Mth.equal(furnace.push.z, 0);

		MinecartController controller = c.getData(AllAttachmentTypes.MINECART_CONTROLLER);
		if (controller.isPresent())
			return !controller.isStalled();
		return true;
	}


	public static float maxSpeed(AbstractMinecart cart) {
		if (cart.level() instanceof ServerLevel level)
			return (float) cart.getBehavior().getMaxSpeed(level);
		return 0.4f;
	}

	public static Vec3 getRailVec(RailShape shape) {
		switch (shape) {
		case ASCENDING_NORTH:
		case ASCENDING_SOUTH:
		case NORTH_SOUTH:
			return new Vec3(0, 0, 1);
		case ASCENDING_EAST:
		case ASCENDING_WEST:
		case EAST_WEST:
			return new Vec3(1, 0, 0);
		case NORTH_EAST:
		case SOUTH_WEST:
			return new Vec3(1, 0, 1).normalize();
		case NORTH_WEST:
		case SOUTH_EAST:
			return new Vec3(1, 0, -1).normalize();
		default:
			return new Vec3(0, 1, 0);
		}
	}

}
