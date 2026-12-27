package com.simibubi.create.content.redstone.deskBell;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class DeskBellBlockEntity extends SmartBlockEntity {

	public LerpedFloat animation = LerpedFloat.linear()
		.startWithValue(0);

	public boolean ding;

	int blockStateTimer;
	float animationOffset;

	public DeskBellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		blockStateTimer = 0;
	}

	@Override
	public void tick() {
		super.tick();
		animation.tickChaser();

		if (level.isClientSide())
			return;
		if (blockStateTimer == 0)
			return;

		blockStateTimer--;

		if (blockStateTimer > 0)
			return;
		BlockState blockState = getBlockState();
		if (blockState.getValue(DeskBellBlock.POWERED))
			AllBlocks.DESK_BELL.get()
				.unPress(blockState, level, worldPosition);
	}

	@Override
	protected void write(ValueOutput tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		if (clientPacket && ding)
			tag.putBoolean("Ding", true);
		tag.putInt("Timer", blockStateTimer);
		ding = false;
	}

	@Override
	protected void read(ValueInput tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		blockStateTimer = tag.getIntOr("Timer", 0);
		if (clientPacket && tag.getBooleanOr("Ding", false))
			ding();
	}

	public void ding() {
		if (level == null)
			return;
		if (!level.isClientSide()) {
			blockStateTimer = 20;
			ding = true;
			sendData();
			return;
		}

		animationOffset = level.getRandom().nextFloat() * 2 * Mth.PI;
		animation.startWithValue(1)
			.chase(0, 0.05, Chaser.LINEAR);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

}
