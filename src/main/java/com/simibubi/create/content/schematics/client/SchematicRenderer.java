package com.simibubi.create.content.schematics.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

public class SchematicRenderer {

	private SchematicMesh solid = new SchematicMesh();
	private SchematicMesh translucent = new SchematicMesh();
	private boolean changed = true;
	protected final SchematicRenderLevel schematic;
	private final BlockPos anchor;
	private final List<BlockEntity> renderedBlockEntities = new ArrayList<>();

	public SchematicRenderer(SchematicRenderLevel world) {
		anchor = world.anchor;
		schematic = world;
		world.getRenderedBlockEntities()
			.forEach(renderedBlockEntities::add);
	}

	public void update() {
		changed = true;
	}

	public void submit(PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera, Vec3 localCamera) {
		if (changed)
			redraw();
		changed = false;

		submitMesh(solid, Sheets.cutoutBlockSheet(), ms, collector);
		submitBlockEntities(ms, collector, camera, localCamera);
		submitMesh(translucent, Sheets.translucentBlockSheet(), ms, collector);
	}

	private static void submitMesh(SchematicMesh mesh, net.minecraft.client.renderer.rendertype.RenderType type,
		PoseStack ms, SubmitNodeCollector collector) {
		if (!mesh.isEmpty())
			collector.submitCustomGeometry(ms, type, mesh::render);
	}

	private void submitBlockEntities(PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera,
		Vec3 localCamera) {
		for (Iterator<BlockEntity> it = renderedBlockEntities.iterator(); it.hasNext();) {
			BlockEntity be = it.next();
			try {
				submitBlockEntity(be, ms, collector, camera, localCamera);
			} catch (Exception e) {
				it.remove();
				Create.LOGGER.error("Schematic hologram: skipping block entity {}", be.getType(), e);
			}
		}
	}

	private static <E extends BlockEntity, S extends BlockEntityRenderState> void submitBlockEntity(E be, PoseStack ms,
		SubmitNodeCollector collector, CameraRenderState camera, Vec3 localCamera) {
		BlockEntityRenderer<E, S> renderer = Minecraft.getInstance()
			.getBlockEntityRenderDispatcher()
			.getRenderer(be);
		if (renderer == null || !renderer.shouldRender(be, localCamera))
			return;
		S state = renderer.createRenderState();
		renderer.extractRenderState(be, state, AnimationTickHolder.getPartialTicks(), localCamera, null);
		BlockPos pos = be.getBlockPos();
		ms.pushPose();
		ms.translate(pos.getX(), pos.getY(), pos.getZ());
		renderer.submit(state, ms, collector, camera);
		ms.popPose();
	}

	protected void redraw() {
		solid = new SchematicMesh();
		translucent = new SchematicMesh();
		Minecraft mc = Minecraft.getInstance();
		BlockStateModelSet models = mc.getModelManager()
			.getBlockStateModelSet();
		ModelBlockRenderer renderer = new ModelBlockRenderer(mc.options.ambientOcclusion()
			.get(), true, mc.getBlockColors());
		BoundingBox bounds = schematic.getBounds();

		schematic.renderMode = true;
		for (BlockPos localPos : BlockPos.betweenClosed(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(),
			bounds.maxY(), bounds.maxZ())) {
			BlockPos pos = localPos.offset(anchor);
			BlockState state = schematic.getBlockState(pos);
			if (state.getRenderShape() != RenderShape.MODEL)
				continue;
			renderer.tesselateBlock((x, y, z, quad, instance) -> (quad.materialInfo()
				.layer()
				.translucent() ? translucent : solid).put(x, y, z, quad, instance), pos.getX(), pos.getY(), pos.getZ(),
				schematic, pos, state, models.get(state), state.getSeed(pos));
		}
		schematic.renderMode = false;
	}
}
