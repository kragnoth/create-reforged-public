package com.simibubi.create.content.trains.track;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.PipeModelData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.model.data.ModelData;

import java.util.Iterator;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class CurvedTrackBreakProgress {

	private record Crumbling(BlockPos pos, BlockStateModel model, long seed, int progress) {}

	private static final List<Crumbling> PENDING = new ArrayList<>();

	@SubscribeEvent
	static void extract(ExtractLevelRenderStateEvent event) {
		PENDING.clear();
		ClientLevel level = event.getLevel();
		for (Iterator<BlockBreakingRenderState> it = event.getRenderState().blockBreakingRenderStates.iterator();
			it.hasNext();) {
			BlockBreakingRenderState breaking = it.next();
			ModelData data = level.getModelData(breaking.blockPos());
			if (data.get(PipeModelData.PROPERTY) != null || breaking.blockState()
				.getBlock() instanceof TrackBlock && data.get(TrackBlockEntityTilt.ASCENDING_PROPERTY) != null) {
				add(level, breaking.blockPos(), breaking.blockState(), breaking.progress());
				it.remove();
			}
		}
	}

	private static void add(ClientLevel level, BlockPos pos, BlockState state, int progress) {
		PENDING.add(new Crumbling(pos, snapshot(level, pos, state), state.getSeed(pos), progress));
	}

	@SubscribeEvent
	static void submit(SubmitCustomGeometryEvent event) {
		PoseStack ms = event.getPoseStack();
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		for (Crumbling c : PENDING) {
			BlockPos pos = c.pos();
			ms.pushPose();
			ms.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
			event.getSubmitNodeCollector()
				.submitBreakingBlockModel(ms, c.model(), c.seed(), c.progress());
			ms.popPose();
		}
	}

	private static BlockStateModel snapshot(ClientLevel level, BlockPos pos, BlockState state) {
		BlockStateModel model = Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
		List<BlockStateModelPart> collected = new ArrayList<>();
		model.collectParts(level, pos, state, RandomSource.create(state.getSeed(pos)), collected);
		return new BlockStateModel() {
			@Override
			public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
				parts.addAll(collected);
			}

			@Override
			public Material.Baked particleMaterial() {
				return model.particleMaterial(level, pos, state);
			}

			@Override
			@BakedQuad.MaterialFlags
			public int materialFlags() {
				return model.materialFlags(level, pos, state);
			}
		};
	}

}
