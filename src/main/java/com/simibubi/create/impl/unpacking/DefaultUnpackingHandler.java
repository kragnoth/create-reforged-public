package com.simibubi.create.impl.unpacking;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public enum DefaultUnpackingHandler implements UnpackingHandler {
	INSTANCE;

	@Override
	public boolean unpack(Level level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
		BlockEntity targetBE = level.getBlockEntity(pos);
		if (targetBE == null)
			return false;

		ResourceHandler<ItemResource> targetInv = level.getCapability(Capabilities.Item.BLOCK, pos, state, targetBE, side);
		if (targetInv == null)
			return false;

		try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
			for (int i = 0; i < items.size(); i++) {
				ItemStack toInsert = items.get(i);
				if (toInsert.isEmpty())
					continue;
				int inserted = ResourceHandlerUtil.insertStacking(targetInv, ItemResource.of(toInsert), toInsert.getCount(), tx);
				items.set(i, toInsert.copyWithCount(toInsert.getCount() - inserted));
			}

			for (ItemStack stack : items)
				if (!stack.isEmpty())
					return false;

			if (!simulate)
				tx.commit();
			return true;
		}
	}
}
