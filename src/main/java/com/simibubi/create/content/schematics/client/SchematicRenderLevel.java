package com.simibubi.create.content.schematics.client;

import net.createmod.catnip.api.level.wrapper.SchematicLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;

public class SchematicRenderLevel extends SchematicLevel implements BlockAndTintGetter {

	public SchematicRenderLevel(Level original) {
		super(original);
	}

	@Override
	public CardinalLighting cardinalLighting() {
		return CardinalLighting.DEFAULT;
	}

	@Override
	public int getBlockTint(BlockPos pos, ColorResolver resolver) {
		return resolver.getColor(getBiome(pos).value(), pos.getX(), pos.getZ());
	}
}
