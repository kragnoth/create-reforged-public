package com.simibubi.create.content.contraptions.behaviour.dispenser;


import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.contraption.dispenser.DefaultMountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedDispenseBehavior;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;


public class DropperMovementBehaviour implements MovementBehaviour {
	@Override
	public void visitNewPosition(MovementContext context, BlockPos pos) {
		if (context.world.isClientSide())
			return;

		MountedItemStorage storage = context.getItemStorage();
		if (storage == null)
			return;

		int slot = getSlot(storage, context.world.getRandom(), context.contraption.getStorage().getItemHandler());
		if (slot == -1) {
			failDispense(context, pos);
			return;
		}

		ItemStack stack = Slots.stack(storage, slot);
		MountedDispenseBehavior behavior = getDispenseBehavior(context, pos, stack);
		ItemStack remainder = behavior.dispense(stack, context, pos);
		storage.set(slot, ItemResource.of(remainder), remainder.getCount());
	}

	protected MountedDispenseBehavior getDispenseBehavior(MovementContext context, BlockPos pos, ItemStack stack) {
		return DefaultMountedDispenseBehavior.INSTANCE;
	}

	private static int getSlot(MountedItemStorage storage, RandomSource random, ResourceHandler<ItemResource> contraptionInventory) {
		IntList filledSlots = new IntArrayList();
		for (int i = 0; i < storage.size(); i++) {
			ItemResource resource = storage.getResource(i);
			if (resource.isEmpty())
				continue;

			if (storage.getAmountAsInt(i) == 1 && resource.getMaxStackSize() != 1
				&& !tryTopOff(storage, i, resource, contraptionInventory))
				continue;

			filledSlots.add(i);
		}

		return switch (filledSlots.size()) {
			case 0 -> -1;
			case 1 -> filledSlots.getInt(0);
			default -> Util.getRandom(filledSlots, random);
		};
	}

	private static boolean tryTopOff(MountedItemStorage storage, int slot, ItemResource resource, ResourceHandler<ItemResource> from) {
		try (Transaction transaction = Slots.open()) {
			if (storage.extract(slot, resource, 1, transaction) != 1)
				return false;
			int extracted = from.extract(resource, resource.getMaxStackSize() - 1, transaction);
			if (extracted == 0 || storage.insert(slot, resource, extracted + 1, transaction) != extracted + 1)
				return false;
			transaction.commit();
			return true;
		}
	}

	private static void failDispense(MovementContext ctx, BlockPos pos) {
		ctx.world.levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, pos, 0);
	}
}
