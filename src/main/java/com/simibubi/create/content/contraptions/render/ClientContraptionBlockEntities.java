package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.TagValueInput;

public final class ClientContraptionBlockEntities {

	private ClientContraptionBlockEntities() {}

	public static List<BlockEntity> fill(VirtualRenderWorld world, Contraption contraption) {
		List<BlockEntity> rendered = new ArrayList<>();
		for (StructureBlockInfo info : contraption.getBlocks()
			.values()) {
			world.setBlock(info.pos(), info.state(), 0);
			BlockEntity be;
			try {
				be = read(world, info, contraption.getIsLegacy()
					.getBoolean(info.pos()));
			} catch (RuntimeException e) {
				be = null;
			}
			if (be == null)
				continue;
			world.setBlockEntity(be);
			MovementBehaviour behaviour = MovementBehaviour.REGISTRY.get(info.state());
			if (behaviour == null || !behaviour.disableBlockEntityRendering())
				rendered.add(be);
		}
		return List.copyOf(rendered);
	}

	public static @Nullable BlockEntity read(Level level, StructureBlockInfo info, boolean legacy) {
		BlockState state = info.state();
		BlockPos pos = info.pos();
		CompoundTag nbt = info.nbt();

		if (legacy) {
			if (nbt == null)
				return null;
			nbt = nbt.copy();
			nbt.putInt("x", pos.getX());
			nbt.putInt("y", pos.getY());
			nbt.putInt("z", pos.getZ());
			BlockEntity be = BlockEntity.loadStatic(pos, state, nbt, level.registryAccess());
			postprocess(level, be, state);
			return be;
		}

		if (!state.hasBlockEntity() || !(state.getBlock() instanceof EntityBlock entityBlock))
			return null;

		BlockEntity be = entityBlock.newBlockEntity(pos, state);
		postprocess(level, be, state);
		if (be != null && nbt != null)
			be.handleUpdateTag(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), nbt));
		return be;
	}

	private static void postprocess(Level level, @Nullable BlockEntity be, BlockState state) {
		if (be == null)
			return;
		be.setLevel(level);
		be.setBlockState(state);
		if (be instanceof KineticBlockEntity kbe)
			kbe.setSpeed(0);
	}
}
