package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public final class ContraptionBlockEntityRenders {

	public record Draw(BlockEntityRenderState state, BlockPos localPos) {}

	private static final Map<BlockEntity, Boolean> ERRORED = Collections.synchronizedMap(new WeakHashMap<>());

	private ContraptionBlockEntityRenders() {}

	public static @Nullable List<Draw> extract(AbstractContraptionEntity entity, ClientContraption client,
		float partialTicks) {
		List<BlockEntity> blockEntities = client.getRenderedBlockEntities();
		if (blockEntities.isEmpty())
			return null;
		Minecraft mc = Minecraft.getInstance();
		VirtualRenderWorld renderLevel = client.getRenderLevel();
		boolean visualized = dev.engine_room.flywheel.api.visualization.VisualizationManager
			.supportsVisualization(renderLevel);
		Level level = entity.level();
		Vec3 localCamera = entity.toLocalVector(mc.gameRenderer.getMainCamera()
			.position(), partialTicks);
		BlockPos.MutableBlockPos global = new BlockPos.MutableBlockPos();
		List<Draw> draws = null;
		for (BlockEntity be : blockEntities) {
			if (ERRORED.containsKey(be))
				continue;
			if (visualized && dev.engine_room.flywheel.lib.visualization.VisualizationHelper.skipVanillaRender(be))
				continue;
			Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(be.getBlockPos()), partialTicks);
			global.set(at.x, at.y, at.z);
			int light = level.hasChunkAt(global) ? LevelRenderer.getLightCoords(level, global) : 0;
			renderLevel.setExternalLight(light);
			try {
				BlockEntityRenderState state = extractOne(be, partialTicks, localCamera);
				if (state == null)
					continue;
				if (draws == null)
					draws = new ArrayList<>();
				draws.add(new Draw(state, be.getBlockPos()));
			} catch (Throwable t) {
				ERRORED.put(be, Boolean.TRUE);
				Create.LOGGER.error("Contraption: skipping block entity {} at {}", be.getType(), be.getBlockPos(), t);
			} finally {
				renderLevel.resetExternalLight();
			}
		}
		return draws;
	}

	private static <E extends BlockEntity, S extends BlockEntityRenderState> @Nullable S extractOne(E be,
		float partialTicks, Vec3 localCamera) {
		BlockEntityRenderer<E, S> renderer = Minecraft.getInstance()
			.getBlockEntityRenderDispatcher()
			.getRenderer(be);
		if (renderer == null || !be.getType()
			.isValid(be.getBlockState()) || !renderer.shouldRender(be, localCamera))
			return null;
		S state = renderer.createRenderState();
		renderer.extractRenderState(be, state, partialTicks, localCamera, null);
		return state;
	}

	public static void submit(List<Draw> draws, PoseStack poseStack, Matrix4f localTransform,
		SubmitNodeCollector collector, CameraRenderState camera) {
		var dispatcher = Minecraft.getInstance()
			.getBlockEntityRenderDispatcher();
		poseStack.pushPose();
		poseStack.mulPose(localTransform);
		for (Draw draw : draws) {
			BlockPos pos = draw.localPos();
			poseStack.pushPose();
			poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
			try {
				dispatcher.submit(draw.state(), poseStack, collector, camera);
			} catch (Throwable t) {
				Create.LOGGER.error("Contraption: block entity {} failed to draw", draw.state().blockEntityType, t);
			}
			poseStack.popPose();
		}
		poseStack.popPose();
	}
}
