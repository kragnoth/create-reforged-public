package com.simibubi.create.api.contraption;

import com.simibubi.create.impl.contraption.BlockMovementChecksImpl;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BlockMovementChecks {
	public static void registerMovementNecessaryCheck(MovementNecessaryCheck check) {
		BlockMovementChecksImpl.registerMovementNecessaryCheck(check);
	}

	public static void registerMovementAllowedCheck(MovementAllowedCheck check) {
		BlockMovementChecksImpl.registerMovementAllowedCheck(check);
	}

	public static void registerBrittleCheck(BrittleCheck check) {
		BlockMovementChecksImpl.registerBrittleCheck(check);
	}

	public static void registerAttachedCheck(AttachedCheck check) {
		BlockMovementChecksImpl.registerAttachedCheck(check);
	}

	public static void registerNotSupportiveCheck(NotSupportiveCheck check) {
		BlockMovementChecksImpl.registerNotSupportiveCheck(check);
	}


	public static boolean isMovementNecessary(BlockState state, Level world, BlockPos pos) {
		return BlockMovementChecksImpl.isMovementNecessary(state, world, pos);
	}

	public static boolean isMovementAllowed(BlockState state, Level world, BlockPos pos) {
		return BlockMovementChecksImpl.isMovementAllowed(state, world, pos);
	}

	public static boolean isBrittle(BlockState state) {
		return BlockMovementChecksImpl.isBrittle(state);
	}

	public static boolean isBlockAttachedTowards(BlockState state, Level world, BlockPos pos, Direction direction) {
		return BlockMovementChecksImpl.isBlockAttachedTowards(state, world, pos, direction);
	}

	public static boolean isNotSupportive(BlockState state, Direction facing) {
		return BlockMovementChecksImpl.isNotSupportive(state, facing);
	}

	@FunctionalInterface
	public interface MovementNecessaryCheck {
		CheckResult isMovementNecessary(BlockState state, Level world, BlockPos pos);
	}

	@FunctionalInterface
	public interface MovementAllowedCheck {
		CheckResult isMovementAllowed(BlockState state, Level world, BlockPos pos);
	}

	@FunctionalInterface
	public interface BrittleCheck {
		CheckResult isBrittle(BlockState state);
	}

	@FunctionalInterface
	public interface AttachedCheck {
		CheckResult isBlockAttachedTowards(BlockState state, Level world, BlockPos pos, Direction direction);
	}

	@FunctionalInterface
	public interface NotSupportiveCheck {
		CheckResult isNotSupportive(BlockState state, Direction direction);
	}

	public enum CheckResult {
		SUCCESS, FAIL, PASS;

		public boolean toBoolean() {
			if (this == PASS) {
				throw new IllegalStateException("PASS does not have a boolean value");
			}

			return this == SUCCESS;
		}

		public static CheckResult of(boolean b) {
			return b ? SUCCESS : FAIL;
		}

		public static CheckResult of(Boolean b) {
			return b == null ? PASS : (b ? SUCCESS : FAIL);
		}
	}

	private BlockMovementChecks() {
		throw new AssertionError("This class should not be instantiated");
	}
}
