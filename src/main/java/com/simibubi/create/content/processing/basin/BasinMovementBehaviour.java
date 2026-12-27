package com.simibubi.create.content.processing.basin;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class BasinMovementBehaviour implements MovementBehaviour {
	public Map<String, ItemStacksResourceHandler> getOrReadInventory(MovementContext context) {
		Map<String, ItemStacksResourceHandler> map = new HashMap<>();
		map.put("InputItems", new ItemStacksResourceHandler(9));
		map.put("OutputItems", new ItemStacksResourceHandler(9));
		ValueInput input =
			TagValueInput.create(ProblemReporter.DISCARDING, context.world.registryAccess(), context.blockEntityData);
		map.forEach((s, h) -> h.deserialize(input.childOrEmpty(s)));
		return map;
	}

	@Override
	public void tick(MovementContext context) {
		MovementBehaviour.super.tick(context);
		if (context.temporaryData == null || (boolean) context.temporaryData) {
			Vec3 facingVec = context.rotation.apply(Vec3.atLowerCornerOf(Direction.UP.getUnitVec3i()));
			facingVec.normalize();
			if (Direction.getApproximateNearest(facingVec.x, facingVec.y, facingVec.z) == Direction.DOWN)
				dump(context, facingVec);
		}
	}

	private void dump(MovementContext context, Vec3 facingVec) {
		getOrReadInventory(context).forEach((key, handler) -> {
			for (int i = 0; i < handler.size(); i++) {
				ItemStack stack = ItemUtil.getStack(handler, i);
				if (stack.isEmpty())
					continue;
				ItemEntity itemEntity = new ItemEntity(context.world, context.position.x, context.position.y,
					context.position.z, stack);
				itemEntity.setDeltaMovement(facingVec.scale(.05));
				context.world.addFreshEntity(itemEntity);
				handler.set(i, ItemResource.EMPTY, 0);
			}
			TagValueOutput output =
				TagValueOutput.createWithContext(ProblemReporter.DISCARDING, context.world.registryAccess());
			handler.serialize(output);
			CompoundTag tag = output.buildResult();
			context.blockEntityData.put(key, tag);
		});
		if (context.contraption.entity.level().isClientSide()) {
			BlockEntity blockEntity = context.contraption.getBlockEntityClientSide(context.localPos);
			if (blockEntity instanceof BasinBlockEntity basin)
				basin.readOnlyItems(context.blockEntityData, context.world.registryAccess());
		}
		context.temporaryData = false;
	}
}
