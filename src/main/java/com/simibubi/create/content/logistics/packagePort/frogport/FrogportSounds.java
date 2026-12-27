package com.simibubi.create.content.logistics.packagePort.frogport;

import com.simibubi.create.AllSoundEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class FrogportSounds {

	public void open(Level level, BlockPos pos) {
		AllSoundEvents.FROGPORT_OPEN.playAt(level, pos, 0.5f, 1, false);
	}

	public void close(Level level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		play(level, pos, AllSoundEvents.FROGPORT_CLOSE.get(), 1.0f, 1.25f + level.getRandom()
			.nextFloat() * 0.25f, true);
	}

	public void catchPackage(Level level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		play(level, pos, AllSoundEvents.FROGPORT_CATCH.get(), 1, 1, false);
	}

	public void depositPackage(Level level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		play(level, pos, AllSoundEvents.FROGPORT_DEPOSIT.get(), 1, 1, false);
	}

	private void play(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch, boolean fade) {
		level.playLocalSound(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, sound, SoundSource.BLOCKS, volume, pitch,
			fade);
	}

	private boolean isPlayerNear(BlockPos pos) {
		return pos.closerThan(Minecraft.getInstance().player.blockPosition(), 20);
	}

}
