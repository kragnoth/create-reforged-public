package com.simibubi.create.foundation.model;

import java.util.List;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;

public record CollectedBlockStateModel(BlockStateModel source, List<BlockStateModelPart> parts)
	implements BlockStateModel {

	@Override
	public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
		output.addAll(parts);
	}

	@Override
	public Material.Baked particleMaterial() {
		return source.particleMaterial();
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags() {
		int flags = 0;
		for (BlockStateModelPart part : parts)
			flags |= part.materialFlags();
		return flags;
	}

}
