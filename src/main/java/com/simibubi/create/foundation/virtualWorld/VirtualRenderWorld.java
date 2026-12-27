package com.simibubi.create.foundation.virtualWorld;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.lib.levelWrappers.WrappedLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class VirtualRenderWorld extends WrappedLevel {
	protected final int minBuildHeight;
	protected final int height;
	protected final Vec3i biomeOffset;
	protected final Runnable onBlockUpdated;

	protected final Map<BlockPos, BlockState> blockStates = new HashMap<>();
	protected final Map<BlockPos, BlockEntity> blockEntities = new HashMap<>();

	private int externalPackedLight = 0;
	private boolean useExternalLight;

	public VirtualRenderWorld(Level level, int minBuildHeight, int height, Vec3i biomeOffset, Runnable onBlockUpdated) {
		super(level);
		this.minBuildHeight = nextMultipleOf16(minBuildHeight);
		this.height = nextMultipleOf16(height);
		this.biomeOffset = biomeOffset;
		this.onBlockUpdated = onBlockUpdated;
	}

	public static int nextMultipleOf16(int a) {
		if (a < 0) {
			return -(((Math.abs(a) - 1) | 15) + 1);
		} else {
			return ((a - 1) | 15) + 1;
		}
	}

	public void setExternalLight(int packedLight) {
		this.externalPackedLight = packedLight;
		this.useExternalLight = true;
	}

	public void resetExternalLight() {
		this.externalPackedLight = 0;
		this.useExternalLight = false;
	}

	public boolean hasExternalLight() {
		return useExternalLight;
	}
	public int getExternalLight() {
		return externalPackedLight;
	}

	@Override
	public int getBrightness(net.minecraft.world.level.LightLayer layer, BlockPos pos) {
		if (useExternalLight)
			return layer == net.minecraft.world.level.LightLayer.SKY
				? net.minecraft.util.LightCoordsUtil.sky(externalPackedLight)
				: net.minecraft.util.LightCoordsUtil.block(externalPackedLight);
		return super.getBrightness(layer, pos);
	}
	public void clear() {
		blockStates.clear();
		blockEntities.clear();
	}

	public void setBlockEntities(Collection<BlockEntity> blockEntities) {
		this.blockEntities.clear();
		blockEntities.forEach(this::setBlockEntity);
	}

	public void runLightEngine() {}

	@Override
	public int getMinY() {
		return minBuildHeight;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {
		onBlockUpdated.run();
	}

	@Override
	public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
		return setBlock(pos, newState, flags, 512);
	}

	@Override
	public boolean setBlock(BlockPos pos, BlockState newState, int flags, int recursionLeft) {
		if (pos.getY() < getMinY() || pos.getY() >= getMinY() + getHeight()) {
			return false;
		}
		pos = pos.immutable();
		BlockState oldState = getBlockState(pos);
		if (oldState == newState) {
			return false;
		}
		blockStates.put(pos, newState);
		return true;
	}

	@Override
	public BlockState getBlockState(BlockPos pos) {
		BlockState state = blockStates.get(pos);
		return state != null ? state : Blocks.AIR.defaultBlockState();
	}

	public BlockState getBlockState(int x, int y, int z) {
		return getBlockState(new BlockPos(x, y, z));
	}

	@Override
	public FluidState getFluidState(BlockPos pos) {
		BlockState state = blockStates.get(pos);
		return state != null ? state.getFluidState() : Fluids.EMPTY.defaultFluidState();
	}

	@Override
	public boolean isStateAtPosition(BlockPos pos, java.util.function.Predicate<BlockState> predicate) {
		return predicate.test(getBlockState(pos));
	}

	@Override
	@Nullable
	public BlockEntity getBlockEntity(BlockPos pos) {
		return blockEntities.get(pos);
	}

	@Override
	public void setBlockEntity(BlockEntity blockEntity) {
		blockEntities.put(blockEntity.getBlockPos(), blockEntity);
	}

	@Override
	public void removeBlockEntity(BlockPos pos) {
		blockEntities.remove(pos);
	}
}
