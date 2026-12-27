package com.simibubi.create.content.logistics.box;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class PackageRenderer extends EntityRenderer<PackageEntity, PackageRenderer.PackageState> {

	public static class PackageState extends EntityRenderState {
		public @Nullable Partial model;
		public float yaw;
		public int id;
		public boolean visualized;
	}

	public PackageRenderer(Context pContext) {
		super(pContext);
		shadowRadius = 0.5f;
	}

	@Override
	public PackageState createRenderState() {
		return new PackageState();
	}

	@Override
	public void extractRenderState(PackageEntity entity, PackageState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		ItemStack box = entity.box;
		if (box.isEmpty() || !PackageItem.isPackage(box))
			box = new ItemStack(AllBlocks.CARDBOARD_BLOCK.get());
		state.model = AllPartialModels.PACKAGES.get(BuiltInRegistries.ITEM.getKey(box.getItem()));
		state.yaw = entity.getYRot(partialTicks);
		state.id = entity.getId();
		state.visualized = dev.engine_room.flywheel.api.visualization.VisualizationManager
			.supportsVisualization(entity.level());
	}

	@Override
	public void submit(PackageState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.visualized)
			renderBox(state.id, state.yaw, ms, collector, state.lightCoords, state.model);
		super.submit(state, ms, collector, camera);
	}

	public static void renderBox(int entityId, float yaw, PoseStack ms, SubmitNodeCollector collector, int light,
		@Nullable Partial model) {
		if (model == null)
			return;
		CachedBuffers.partial(model, Blocks.AIR.defaultBlockState())
			.translate(-.5, 0, -.5)
			.rotateCentered(-AngleHelper.rad(yaw + 90), Direction.UP)
			.light(light)
			.nudge(entityId)
			.submit(ms, collector);
	}

}
