package com.simibubi.create;

import com.simibubi.create.api.contraption.ContraptionMovementSetting;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.world.level.block.Blocks;

public class AllContraptionMovementSettings {
	public static void registerDefaults() {
		ContraptionMovementSetting.REGISTRY.register(Blocks.SPAWNER, AllConfigs::spawnerMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.TRIAL_SPAWNER, AllConfigs::spawnerMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.BUDDING_AMETHYST, AllConfigs::amethystMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.OBSIDIAN, AllConfigs::obsidianMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.CRYING_OBSIDIAN, AllConfigs::obsidianMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.RESPAWN_ANCHOR, AllConfigs::obsidianMovement);
		ContraptionMovementSetting.REGISTRY.register(Blocks.REINFORCED_DEEPSLATE, AllConfigs::reinforcedDeepslateMovement);
	}
}
