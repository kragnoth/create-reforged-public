package com.simibubi.create.api.behaviour.movement;

import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import com.simibubi.create.infrastructure.config.AllConfigs;
public interface MovementBehaviour {
	SimpleRegistry<Block, MovementBehaviour> REGISTRY = SimpleRegistry.create();

	static <B extends Block> java.util.function.Consumer<? super B> movementBehaviour(MovementBehaviour behaviour) {
		return b -> REGISTRY.register(b, behaviour);
	}

	default boolean isActive(MovementContext context) {
		return !context.disabled;
	}

	default void tick(MovementContext context) {}

	default void startMoving(MovementContext context) {}

	default void visitNewPosition(MovementContext context, BlockPos pos) {}

	default Vec3 getActiveAreaOffset(MovementContext context) {
		return Vec3.ZERO;
	}

	@Nullable
	default ItemStack canBeDisabledVia(MovementContext context) {
		Block block = context.state.getBlock();
		if (block == null)
			return null;
		return new ItemStack(block);
	}

	default void onDisabledByControls(MovementContext context) {
		cancelStall(context);
	}

	default boolean mustTickWhileDisabled() {
		return false;
	}

	@ScheduledForRemoval(inVersion = "1.21.1+ Port")
	@Deprecated(since = "6.0.9", forRemoval = true)
	default void dropItem(MovementContext context, ItemStack stack) {
		collectOrDropItem(context, stack);
	}

	default void collectOrDropItem(MovementContext context, ItemStack stack) {
		ItemStack remainder;
		if (AllConfigs.moveItemsToStorage())
			remainder = Slots.insert(context.contraption.getStorage()
				.getItemHandler(), stack, false);
		else
			remainder = stack;
		if (remainder.isEmpty())
			return;

		Vec3 vec = context.position;
		if (vec == null)
			return;

		ItemEntity itemEntity = new ItemEntity(context.world, vec.x, vec.y, vec.z, remainder);
		itemEntity.setDeltaMovement(context.motion.add(0, 0.5f, 0)
			.scale(context.world.getRandom().nextFloat() * .3f));
		context.world.addFreshEntity(itemEntity);
	}

	default void onSpeedChanged(MovementContext context, Vec3 oldMotion, Vec3 motion) {}

	default void stopMoving(MovementContext context) {}

	default void cancelStall(MovementContext context) {
		context.stall = false;
	}

	default void writeExtraData(MovementContext context) {}

	default boolean disableBlockEntityRendering() {
		return false;
	}


	default com.simibubi.create.content.contraptions.render.@Nullable ActorVisual createVisual(
		dev.engine_room.flywheel.api.visualization.VisualizationContext visualizationContext,
		com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld simulationWorld, MovementContext movementContext) {
		return null;
	}

}
