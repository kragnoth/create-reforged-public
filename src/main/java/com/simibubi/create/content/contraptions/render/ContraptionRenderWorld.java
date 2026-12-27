package com.simibubi.create.content.contraptions.render;

import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationLevel;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class ContraptionRenderWorld extends VirtualRenderWorld implements VisualizationLevel {

	private final Level realLevel;

	public ContraptionRenderWorld(Level level, int minBuildHeight, int height, Vec3i biomeOffset,
		Runnable onBlockUpdated) {
		super(level, minBuildHeight, height, biomeOffset, onBlockUpdated);
		this.realLevel = level;
	}

	@Override
	public boolean supportsVisualization() {
		return VisualizationManager.supportsVisualization(realLevel);
	}

	@Override
	public int getBrightness(LightLayer layer, BlockPos pos) {
		return hasExternalLight() ? super.getBrightness(layer, pos) : 0;
	}
}
