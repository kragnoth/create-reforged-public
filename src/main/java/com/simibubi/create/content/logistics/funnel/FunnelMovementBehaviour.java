package com.simibubi.create.content.logistics.funnel;

import java.util.List;
import java.util.function.Predicate;

import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.item.ItemHelper;

import java.util.Set;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;


public class FunnelMovementBehaviour implements MovementBehaviour {

	private final boolean hasFilter;

	public static FunnelMovementBehaviour andesite() {
		return new FunnelMovementBehaviour(false);
	}

	public static FunnelMovementBehaviour brass() {
		return new FunnelMovementBehaviour(true);
	}

	private FunnelMovementBehaviour(boolean hasFilter) {
		this.hasFilter = hasFilter;
	}

	@Override
	public Vec3 getActiveAreaOffset(MovementContext context) {
		Direction facing = FunnelBlock.getFunnelFacing(context.state);
		Vec3 vec = Vec3.atLowerCornerOf(facing.getUnitVec3i());
		if (facing != Direction.UP)
			return vec.scale(context.state.getValue(FunnelBlock.EXTRACTING) ? .15 : .65);

		return vec.scale(.65);
	}

	@Override
	public void visitNewPosition(MovementContext context, BlockPos pos) {
		MovementBehaviour.super.visitNewPosition(context, pos);

		if (context.state.getValue(FunnelBlock.EXTRACTING))
			extract(context, pos);
		else
			succ(context, pos);

	}

	private void extract(MovementContext context, BlockPos pos) {
		Level world = context.world;

		Vec3 entityPos = context.position;
		if (context.state.getValue(FunnelBlock.FACING) != Direction.DOWN)
			entityPos = entityPos.add(0, -.5f, 0);

		if (!world.getBlockState(pos)
			.getCollisionShape(world, pos)
			.isEmpty())
			return;

		if (!world.getEntitiesOfClass(ItemEntity.class, new AABB(BlockPos.containing(entityPos)))
			.isEmpty())
			return;

		FilterItemStack filter = context.getFilterFromBE();
		int filterAmount = context.blockEntityData.getIntOr("FilterAmount", 0);
		boolean upTo = context.blockEntityData.getBooleanOr("UpTo", false);
		filterAmount = hasFilter ? filterAmount : 1;

		ItemStack extract = extract(context.contraption.getStorage().getItemHandler(), s -> filter.test(world, s), upTo,
			filterAmount);

		if (extract.isEmpty())
			return;

		if (world.isClientSide())
			return;

		ItemEntity entity = new ItemEntity(world, entityPos.x, entityPos.y, entityPos.z, extract);
		entity.setDeltaMovement(Vec3.ZERO);
		entity.setPickUpDelay(5);
		world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 1 / 16f, .1f);
		world.addFreshEntity(entity);
	}

	private static ItemStack extract(ResourceHandler<ItemResource> inv, Predicate<ItemStack> test, boolean upTo, int amount) {
		if (amount <= 0)
			return ItemStack.EMPTY;
		Set<ItemResource> tried = new HashSet<>();
		for (int slot = 0; slot < inv.size(); slot++) {
			ItemResource resource = inv.getResource(slot);
			if (resource.isEmpty() || tried.contains(resource) || !resource.test(test))
				continue;
			int limit = Math.min(amount, resource.getMaxStackSize());
			try (Transaction transaction = Slots.open()) {
				int extracted = inv.extract(resource, limit, transaction);
				if (extracted == limit || upTo && extracted > 0) {
					transaction.commit();
					return resource.toStack(extracted);
				}
			}
			tried.add(resource);
		}
		return ItemStack.EMPTY;
	}

	private void succ(MovementContext context, BlockPos pos) {
		Level world = context.world;
		List<Entity> items = world.getEntities((Entity) null, new AABB(pos),
			e -> e instanceof ItemEntity || e instanceof com.simibubi.create.content.logistics.box.PackageEntity);
		FilterItemStack filter = context.getFilterFromBE();

		for (Entity entity : items) {
			if (!entity.isAlive())
				continue;
			ItemStack toInsert = ItemHelper.fromItemEntity(entity);
			if (!filter.test(context.world, toInsert))
				continue;
			ItemStack remainder =
				Slots.insertStacked(context.contraption.getStorage().getItemHandler(), toInsert, false);
			if (remainder.getCount() == toInsert.getCount())
				continue;
			if (remainder.isEmpty()) {
				entity.discard();
				continue;
			}

			if (entity instanceof ItemEntity item)
				item.setItem(remainder);
		}
	}

}
