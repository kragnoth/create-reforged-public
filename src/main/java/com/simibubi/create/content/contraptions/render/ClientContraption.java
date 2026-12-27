package com.simibubi.create.content.contraptions.render;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class ClientContraption {

	public final Contraption contraption;
	public volatile @Nullable Object renderCache;
	public volatile boolean structureDirty = true;
	public volatile int structureVersion;
	private volatile @Nullable VirtualRenderWorld renderLevel;
	private volatile java.util.List<BlockEntity> renderedBlockEntities = java.util.List.of();

	public ClientContraption(Contraption contraption) {
		this.contraption = contraption;
	}

	public void resetRenderLevel() {
		structureVersion++;
		renderLevel = null;
		structureDirty = true;
	}

	public void invalidateStructure() {
		structureVersion++;
		structureDirty = true;
	}

	public void invalidateChildren() {}

	public java.util.List<BlockEntity> getRenderedBlockEntities() {
		getRenderLevel();
		return renderedBlockEntities;
	}

	public @Nullable BlockEntity getBlockEntity(BlockPos localPos) {
		return getRenderLevel().getBlockEntity(localPos);
	}

	public VirtualRenderWorld getRenderLevel() {
		VirtualRenderWorld out = renderLevel;
		if (out == null) {
			synchronized (this) {
				out = renderLevel;
				if (out == null) {
					out = createRenderLevel();
					renderLevel = out;
				}
			}
		}
		return out;
	}

	private VirtualRenderWorld createRenderLevel() {
		Level level = contraption.entity.level();
		int minY = VirtualRenderWorld.nextMultipleOf16(Mth.floor(contraption.bounds.minY - 1));
		int height = VirtualRenderWorld.nextMultipleOf16(Mth.ceil(contraption.bounds.maxY + 1)) - minY;
		VirtualRenderWorld world = new ContraptionRenderWorld(level, minY, height, contraption.anchor, this::invalidateStructure);
		renderedBlockEntities = ClientContraptionBlockEntities.fill(world, contraption);
		return world;
	}

}
