package com.simibubi.create.content.contraptions.render;

import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.createmod.catnip.api.data.Iterate;
import java.util.Set;
import java.util.EnumSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.apache.commons.lang3.tuple.MutablePair;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.AllMovementRenders;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderBehaviour;
import com.simibubi.create.content.contraptions.render.actor.MovementRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.util.RandomSource;
public class ContraptionEntityRenderer<C extends AbstractContraptionEntity>
	extends EntityRenderer<C, ContraptionEntityRenderer.State> {

	public ContraptionEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	public static class BlockEntry {
		public final BlockPos localPos;
		public final BlockModelRenderState model = new BlockModelRenderState();
		public int light;

		BlockEntry(BlockPos localPos) {
			this.localPos = localPos;
		}
	}

	public static class State extends EntityRenderState {
		public @Nullable List<BlockEntry> blocks;
		public @Nullable List<MovementRenderState> actors;
		public @Nullable List<ContraptionBlockEntityRenders.Draw> blockEntities;
		public final Matrix4f localTransform = new Matrix4f();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public boolean shouldRender(C entity, Frustum frustum, double cameraX, double cameraY, double cameraZ) {
		if (entity.getContraption() == null)
			return false;
		if (!entity.isAliveOrStale())
			return false;
		if (!entity.isReadyForRender())
			return false;
		return super.shouldRender(entity, frustum, cameraX, cameraY, cameraZ);
	}

	@Override
	protected AABB getBoundingBoxForCulling(C entity) {
		return entity.getBoundingBox()
			.inflate(1);
	}

	@Override
	public void extractRenderState(C entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.blocks = null;
		state.actors = null;
		state.blockEntities = null;
		Contraption contraption = entity.getContraption();
		if (contraption == null)
			return;

		ClientContraption client = contraption.getOrCreateClientContraptionLazy();
		boolean visualized = ContraptionVisual.isVisualized(entity);
		List<BlockEntry> blocks = visualized ? List.of() : getOrBuild(client, contraption);
		if (blocks.isEmpty() && !visualized && client.getRenderedBlockEntities().isEmpty())
			return;

		PoseStack local = new PoseStack();
		entity.applyLocalTransforms(local, partialTicks);
		state.localTransform.set(local.last()
			.pose());

		Level level = entity.level();
		BlockPos.MutableBlockPos global = new BlockPos.MutableBlockPos();
		for (BlockEntry entry : blocks) {
			Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(entry.localPos), partialTicks);
			global.set(at.x, at.y, at.z);
			entry.light = level.hasChunkAt(global) ? LevelRenderer.getLightCoords(level, global) : 0;
		}
		state.blocks = blocks;
		state.actors = extractActors(entity, contraption, local.last(), state.localTransform, partialTicks,
			visualized);
		state.blockEntities = ContraptionBlockEntityRenders.extract(entity, client, partialTicks);
	}

	private @Nullable List<MovementRenderState> extractActors(C entity, Contraption contraption,
		PoseStack.Pose transform, Matrix4f worldMatrix, float partialTicks, boolean visualized) {
		List<MovementRenderState> actors = null;
		Level level = entity.level();
		BlockPos.MutableBlockPos global = new BlockPos.MutableBlockPos();
		for (MutablePair<StructureBlockInfo, MovementContext> actor : contraption.getActors()) {
			MovementContext context = actor.getRight();
			if (context == null)
				continue;
			if (context.world == null)
				context.world = level;
			if (visualized && com.simibubi.create.content.contraptions.render.actor.AllActorVisuals.has(context.state))
				continue;
			MovementRenderBehaviour render = AllMovementRenders.get(context.state);
			if (render == null)
				continue;
			Vec3 at = entity.toGlobalVector(Vec3.atCenterOf(context.localPos), partialTicks);
			global.set(at.x, at.y, at.z);
			int light = level.hasChunkAt(global) ? LevelRenderer.getLightCoords(level, global) : 0;
			MovementRenderState renderState = render.getRenderState(context, transform, worldMatrix, light);
			if (renderState == null)
				continue;
			if (actors == null)
				actors = new ArrayList<>();
			actors.add(renderState);
		}
		return actors;
	}

	@SuppressWarnings("unchecked")
	private List<BlockEntry> getOrBuild(ClientContraption client, Contraption contraption) {
		Object cache = client.renderCache;
		if (cache instanceof List<?> list && !client.structureDirty)
			return (List<BlockEntry>) list;

		List<BlockEntry> built = new ArrayList<>();
		var getter = new ContraptionVisual.StructureGetter(contraption.getBlocks(), client);
		for (Map.Entry<BlockPos, StructureBlockInfo> e : contraption.getBlocks()
			.entrySet()) {
			BlockState blockState = e.getValue()
				.state();
			if (blockState.getRenderShape() != RenderShape.MODEL)
				continue;
			BlockEntry entry = new BlockEntry(e.getKey());
			resolveModel(entry.model, getter, entry.localPos, blockState);
			built.add(entry);
		}
		client.renderCache = built;
		client.structureDirty = false;
		return built;
	}

	private static Set<Direction> coveredSides(ContraptionVisual.StructureGetter getter, BlockPos pos) {
		Set<Direction> covered = EnumSet.noneOf(Direction.class);
		for (Direction side : Iterate.directions) {
			BlockState neighbour = getter.getBlockState(pos.relative(side));
			if (neighbour.getRenderShape() == RenderShape.MODEL && neighbour.isSolidRender())
				covered.add(side);
		}
		return covered;
	}

	private record UncoveredPart(BlockStateModelPart delegate, Set<Direction> covered) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return direction != null && covered.contains(direction) ? List.of() : delegate.getQuads(direction);
		}

		@Override
		public boolean useAmbientOcclusion() {
			return delegate.useAmbientOcclusion();
		}

		@Override
		public TriState ambientOcclusion() {
			return delegate.ambientOcclusion();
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

	private static void resolveModel(BlockModelRenderState output, ContraptionVisual.StructureGetter getter,
		BlockPos pos, BlockState state) {
		BlockStateModelSet models = Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet();
		BlockColors colors = Minecraft.getInstance()
			.getBlockColors();
		RandomSource random = output.scratchRandomSource(state.getSeed(pos));
		List<BlockStateModelPart> parts = new ArrayList<>();
		models.get(state)
			.collectParts(getter, pos, state, random, parts);
		Set<Direction> covered = coveredSides(getter, pos);
		if (!covered.isEmpty())
			parts.replaceAll(part -> new UncoveredPart(part, covered));
		boolean translucent = parts.stream()
			.anyMatch(part -> (part.materialFlags() & 1) != 0);
		output.clear();
		output.setupModel(new Matrix4f(), translucent)
			.addAll(parts);
		for (BlockTintSource tint : colors.getTintSources(state))
			output.tintLayers()
				.add(tint.colorInWorld(state, getter, pos));
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		List<BlockEntry> blocks = state.blocks;
		if (blocks == null)
			return;
		poseStack.pushPose();
		poseStack.mulPose(state.localTransform);
		for (BlockEntry entry : blocks) {
			BlockPos pos = entry.localPos;
			poseStack.pushPose();
			poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
			entry.model.submitMultiLayer(poseStack, collector, entry.light, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
		poseStack.popPose();
		if (state.blockEntities != null)
			ContraptionBlockEntityRenders.submit(state.blockEntities, poseStack, state.localTransform, collector, camera);
		if (state.actors != null)
			for (MovementRenderState actor : state.actors)
				actor.submit(poseStack, collector);
		super.submit(state, poseStack, collector, camera);
	}

}
