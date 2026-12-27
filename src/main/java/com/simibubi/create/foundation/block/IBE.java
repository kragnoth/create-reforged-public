package com.simibubi.create.foundation.block;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public interface IBE<T extends BlockEntity> extends EntityBlock {

	Class<T> getBlockEntityClass();

	BlockEntityType<? extends T> getBlockEntityType();

	@Override
	default @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return getBlockEntityType().create(pos, state);
	}

	@Override
	default <S extends BlockEntity> @Nullable BlockEntityTicker<S> getTicker(Level level, BlockState state,
		BlockEntityType<S> type) {
		if (!SmartBlockEntity.class.isAssignableFrom(getBlockEntityClass()))
			return null;
		return (l, p, s, be) -> {
			if (!be.hasLevel())
				be.setLevel(l);
			if (be instanceof SmartBlockEntity sbe)
				sbe.tick();
		};
	}


	default void withBlockEntityDo(BlockGetter level, BlockPos pos, Consumer<T> action) {
		getBlockEntityOptional(level, pos).ifPresent(action);
	}

	default InteractionResult onBlockEntityUse(BlockGetter level, BlockPos pos, Function<T, InteractionResult> action) {
		return getBlockEntityOptional(level, pos).map(action)
			.orElse(InteractionResult.PASS);
	}

	default InteractionResult onBlockEntityUseItemOn(BlockGetter level, BlockPos pos,
		Function<T, InteractionResult> action) {
		return getBlockEntityOptional(level, pos).map(action)
			.orElse(InteractionResult.TRY_WITH_EMPTY_HAND);
	}

	default Optional<T> getBlockEntityOptional(BlockGetter level, BlockPos pos) {
		return Optional.ofNullable(getBlockEntity(level, pos));
	}

	default @Nullable T getBlockEntity(BlockGetter level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		Class<T> cls = getBlockEntityClass();
		return cls.isInstance(be) ? cls.cast(be) : null;
	}

}
