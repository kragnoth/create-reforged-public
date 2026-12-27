package com.simibubi.create.foundation.lib.animation;


import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.LevelAccessor;
import org.jspecify.annotations.Nullable;

public class AnimationTickHolder {

	private static int ticks;
	private static int pausedTicks;

	public static void reset() {
		ticks = 0;
		pausedTicks = 0;
	}

	public static void tick(Minecraft mc) {
		if (mc.isPaused()) {
			pausedTicks = (pausedTicks + 1) % 1_728_000;
		} else {
			ticks = (ticks + 1) % 1_728_000;
		}
	}

	public static int getTicks() {
		return getTicks(false);
	}

	public static int getTicks(boolean includePaused) {
		return includePaused ? ticks + pausedTicks : ticks;
	}

	public static int getTicks(@Nullable LevelAccessor level) {
		return getTicks();
	}

	public static float getPartialTicks(@Nullable LevelAccessor level) {
		return getPartialTicks();
	}

	public static float getRenderTime() {
		return getTicks() + getPartialTicks();
	}

	public static float getRenderTime(@Nullable LevelAccessor level) {
		return getTicks(level) + getPartialTicks(level);
	}

	public static float getPartialTicks() {
		Minecraft mc = Minecraft.getInstance();
		return mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
	}

	public static float getPartialTicksUI(DeltaTracker timer) {
		return timer.getGameTimeDeltaPartialTick(true);
	}
}
