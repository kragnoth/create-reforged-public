package com.simibubi.create.content.kinetics.simpleRelays;

import java.util.List;
import java.util.Map;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.content.fluids.PipeModelData;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class BracketedKineticBlockModel extends DelegateBlockStateModel {

	public BracketedKineticBlockModel(BlockStateModel template) {
		super(template);
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	static class Events {

		@SubscribeEvent
		static void wrapModels(ModelEvent.ModifyBakingResult event) {
			Map<BlockState, BlockStateModel> models = event.getBakingResult()
				.blockStateModels();
			for (Block block : List.of(AllBlocks.SHAFT.get(), AllBlocks.COGWHEEL.get(), AllBlocks.LARGE_COGWHEEL.get()))
				for (BlockState state : block.getStateDefinition()
					.getPossibleStates())
					models.computeIfPresent(state, (s, model) -> new BracketedKineticBlockModel(model));
		}
	}

	private static boolean isPlaced(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		return level.getBlockState(pos) == state;
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		if (!isPlaced(level, pos, state)) {
			super.collectParts(level, pos, state, random, parts);
			return;
		}
		PipeModelData data = PipeAttachmentModel.getData(level, pos);
		if (data != null)
			PipeAttachmentModel.addBracket(data, random, parts);
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		if (!isPlaced(level, pos, state))
			return super.materialFlags(level, pos, state);
		PipeModelData data = PipeAttachmentModel.getData(level, pos);
		return data == null || data.bracket() == null ? 0 : PipeAttachmentModel.modelOf(data.bracket())
			.materialFlags();
	}

}
