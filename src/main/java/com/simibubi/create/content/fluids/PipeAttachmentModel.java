package com.simibubi.create.content.fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.createmod.catnip.api.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class PipeAttachmentModel extends DelegateBlockStateModel {

	private final boolean ao;

	public static PipeAttachmentModel withAO(BlockStateModel template) {
		return new PipeAttachmentModel(template, true);
	}

	public static PipeAttachmentModel withoutAO(BlockStateModel template) {
		return new PipeAttachmentModel(template, false);
	}

	public PipeAttachmentModel(BlockStateModel template, boolean ao) {
		super(template);
		this.ao = ao;
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	static class Events {

		@SubscribeEvent
		static void wrapModels(ModelEvent.ModifyBakingResult event) {
			Map<BlockState, BlockStateModel> models = event.getBakingResult()
				.blockStateModels();
			for (Block block : List.of(AllBlocks.FLUID_PIPE.get(), AllBlocks.ENCASED_FLUID_PIPE.get(),
				AllBlocks.GLASS_FLUID_PIPE.get(), AllBlocks.MECHANICAL_PUMP.get(), AllBlocks.SMART_FLUID_PIPE.get(),
				AllBlocks.FLUID_VALVE.get()))
				for (BlockState state : block.getStateDefinition()
					.getPossibleStates())
					models.computeIfPresent(state, (s, model) -> withAO(model));
		}
	}

	public static @Nullable PipeModelData getData(BlockAndTintGetter level, BlockPos pos) {
		if (!(level instanceof Level)) {
			PipeModelData data = level.getModelData(pos)
				.get(PipeModelData.PROPERTY);
			if (data != null || level instanceof RenderSectionRegion)
				return data;
		}
		return level.getBlockEntity(pos) instanceof SmartBlockEntity be ? PipeModelData.of(be) : null;
	}

	public static void refreshAround(Level level, BlockPos pos) {
		refresh(level, pos);
		for (Direction side : Iterate.directions)
			refresh(level, pos.relative(side));
	}

	private static void refresh(Level level, BlockPos pos) {
		if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SmartBlockEntity be
			&& be.getBehaviour(FluidTransportBehaviour.TYPE) != null)
			be.requestModelDataUpdate();
	}

	public static void addBracket(PipeModelData data, RandomSource random, List<BlockStateModelPart> parts) {
		if (data.bracket() != null)
			modelOf(data.bracket()).collectParts(random, parts);
	}

	public static BlockStateModel modelOf(BlockState state) {
		return Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		int first = parts.size();
		super.collectParts(level, pos, state, random, parts);
		PipeModelData data = getData(level, pos);
		if (data != null)
			addParts(data, random, parts);
		if (!ao)
			parts.subList(first, parts.size())
				.replaceAll(FlatPart::new);
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		int flags = super.materialFlags(level, pos, state);
		PipeModelData data = getData(level, pos);
		if (data == null)
			return flags;
		List<BlockStateModelPart> parts = new ArrayList<>();
		addParts(data, RandomSource.create(42L), parts);
		for (BlockStateModelPart part : parts)
			flags |= part.materialFlags();
		return flags;
	}

	protected void addParts(PipeModelData data, RandomSource random, List<BlockStateModelPart> parts) {
		addAttachments(data, random, parts);
	}

	public static void addAttachments(PipeModelData data, RandomSource random, List<BlockStateModelPart> parts) {
		for (Direction side : Iterate.directions)
			for (ComponentPartials partial : data.attachments()
				.get(side.get3DDataValue()).partials)
				add(AllPartialModels.PIPE_ATTACHMENTS.get(partial)
					.get(side)
					.get(), parts);
		addBracket(data, random, parts);
		if (data.encased())
			add(AllPartialModels.FLUID_PIPE_CASING.get(), parts);
	}

	private static void add(@Nullable BlockStateModelPart part, List<BlockStateModelPart> parts) {
		if (part != null)
			parts.add(part);
	}

	private record FlatPart(BlockStateModelPart delegate) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return delegate.getQuads(direction);
		}

		@Override
		public boolean useAmbientOcclusion() {
			return false;
		}

		@Override
		public TriState ambientOcclusion() {
			return TriState.FALSE;
		}

		@Override
		public Material.Baked particleMaterial() {
			return delegate.particleMaterial();
		}

		@Override
		@BakedQuad.MaterialFlags
		public int materialFlags() {
			return delegate.materialFlags();
		}
	}

}
