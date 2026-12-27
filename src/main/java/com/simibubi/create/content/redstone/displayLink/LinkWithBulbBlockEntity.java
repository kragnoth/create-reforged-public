package com.simibubi.create.content.redstone.displayLink;

import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class LinkWithBulbBlockEntity extends SmartBlockEntity {

	private LerpedFloat glow;
	private boolean sendPulse;

	public LinkWithBulbBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		glow = LerpedFloat.linear()
			.startWithValue(0);
		glow.chase(0, 0.5f, Chaser.EXP);
	}

	@Override
	public void tick() {
		super.tick();
		if (isVirtual() || level.isClientSide())
			glow.tickChaser();
	}

	public float getGlow(float partialTicks) {
		return glow.getValue(partialTicks);
	}

	public void sendPulseNextSync() {
		sendPulse = true;
	}

	public void pulse() {
		glow.setValue(2);
	}

	@Override
	protected void write(ValueOutput tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		if (clientPacket && sendPulse) {
			sendPulse = false;
			tag.putBoolean("Pulse", true);
		}
	}

	@Override
	protected void read(ValueInput tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		if (clientPacket && tag.getBooleanOr("Pulse", false))
			pulse();
	}

	public Vec3 getBulbOffset(BlockState state) {
		return Vec3.ZERO;
	}

	public Direction getBulbFacing(BlockState state) {
		return state.getValue(DisplayLinkBlock.FACING);
	}

}
