package com.simibubi.create.api.contraption.dispenser;

import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.impl.contraption.dispenser.DispenserBehaviorConverter;

import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;


@FunctionalInterface
public interface MountedDispenseBehavior {
	SimpleRegistry<Item, MountedDispenseBehavior> REGISTRY = Util.make(() -> {
		SimpleRegistry<Item, MountedDispenseBehavior> registry = SimpleRegistry.create();
		registry.registerProvider(DispenserBehaviorConverter.INSTANCE);
		return registry;
	});

	ItemStack dispense(ItemStack stack, MovementContext context, BlockPos pos);


	static Vec3 getDispenserNormal(MovementContext ctx) {
		Direction facing = ctx.state.getValue(DispenserBlock.FACING);
		Vec3 normal = facing.getUnitVec3();
		return ctx.rotation.apply(normal).normalize();
	}

	static Direction getClosestFacingDirection(Vec3 facing) {
		return Direction.getApproximateNearest(facing.x, facing.y, facing.z);
	}

	static void placeItemInInventory(ItemStack stack, MovementContext context, BlockPos pos) {
		ItemStack toInsert = stack.copy();
		MountedItemStorage storage = context.getItemStorage();
		ItemStack remainder = storage == null ? toInsert : Slots.insert(storage, toInsert, false);
		if (!remainder.isEmpty()) {
			ItemStack newRemainder = Slots.insert(context.contraption.getStorage().getItemHandler(), remainder, false);
			if (!newRemainder.isEmpty()) {
				DefaultMountedDispenseBehavior.INSTANCE.dispense(newRemainder, context, pos);
			}
		}
	}
}
