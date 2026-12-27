package com.simibubi.create.content.contraptions.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.MutablePair;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.actor.AllActorVisuals;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualEmbedding;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.baked.LevelModelBuilder;
import dev.engine_room.flywheel.lib.model.baked.VirtualBlockGetter;
import dev.engine_room.flywheel.lib.task.ForEachPlan;
import dev.engine_room.flywheel.lib.task.NestedPlan;
import dev.engine_room.flywheel.lib.task.RunnablePlan;
import dev.engine_room.flywheel.lib.visual.AbstractEntityVisual;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class ContraptionVisual<E extends AbstractContraptionEntity> extends AbstractEntityVisual<E>
	implements DynamicVisual, TickableVisual, ShaderLightVisual {
	protected static final int DEFAULT_LIGHT_PADDING = 1;

	protected final VisualEmbedding embedding;
	protected final List<ActorVisual> actors = new ArrayList<>();
	protected final ContraptionChildVisuals children = new ContraptionChildVisuals();

	protected @Nullable TransformedInstance structure;
	protected @Nullable SectionCollector sectionCollector;
	protected long minSection, maxSection;
	protected int lightPaddingBlocks = DEFAULT_LIGHT_PADDING;

	protected int lastStructureVersion = -1;
	protected @Nullable Contraption builtFor;

	private final PoseStack contraptionMatrix = new PoseStack();

	public ContraptionVisual(VisualizationContext ctx, E entity, float partialTick) {
		super(ctx, entity, partialTick);
		embedding = ctx.createEmbedding(Vec3i.ZERO);
		setEmbeddingMatrices(partialTick);
		setupIfReady();
	}

	public static boolean isVisualized(AbstractContraptionEntity entity) {
		return VisualizationManager.supportsVisualization(entity.level()) && VisualizationHelper.canVisualize(entity);
	}

	private void setupIfReady() {
		Contraption contraption = entity.getContraption();
		if (contraption == null || !entity.isReadyForRender())
			return;
		ClientContraption client = contraption.getOrCreateClientContraptionLazy();
		if (contraption != builtFor) {
			builtFor = contraption;
			setupStructure(contraption, client);
			setupActors(contraption);
		} else if (lastStructureVersion != client.structureVersion)
			setupStructure(contraption, client);
	}

	private void setupStructure(Contraption contraption, ClientContraption client) {
		client.getRenderLevel();
		lastStructureVersion = client.structureVersion;
		StructureGetter getter = new StructureGetter(contraption.getBlocks(), client);
		List<BlockPos> positions = new ArrayList<>();
		for (Map.Entry<BlockPos, StructureBlockInfo> e : contraption.getBlocks()
			.entrySet())
			if (e.getValue()
				.state()
				.getRenderShape() == RenderShape.MODEL)
				positions.add(e.getKey());

		var model = new LevelModelBuilder(getter, positions).materialFunc((layer, shaded, ao) -> {
				Material material = ModelUtil.getMaterial(layer, shaded, ao);
				if (material != null && material.cardinalLightingMode() == CardinalLightingMode.ENTITY)
					return SimpleMaterial.builderOf(material)
						.cardinalLightingMode(CardinalLightingMode.CHUNK)
						.build();
				return material;
			})
			.build();

		var instancer = embedding.instancerProvider()
			.instancer(InstanceTypes.TRANSFORMED, model);
		if (structure == null)
			structure = instancer.createInstance();
		else
			instancer.stealInstance(structure);
		structure.setChanged();
	}

	private void setupActors(Contraption contraption) {
		actors.forEach(ActorVisual::delete);
		actors.clear();
		VirtualRenderWorld renderLevel = contraption.getOrCreateClientContraptionLazy()
			.getRenderLevel();
		for (var actor : contraption.getActors())
			setupActor(actor, renderLevel);
	}

	protected void setupActor(MutablePair<StructureBlockInfo, MovementContext> actor, VirtualRenderWorld renderLevel) {
		MovementContext context = actor.getRight();
		if (context == null)
			return;
		if (context.world == null)
			context.world = level;

		StructureBlockInfo blockInfo = actor.getLeft();
		ActorVisual visual = null;
		MovementBehaviour movementBehaviour = MovementBehaviour.REGISTRY.get(blockInfo.state());
		if (movementBehaviour != null)
			visual = movementBehaviour.createVisual(embedding, renderLevel, context);
		if (visual == null)
			visual = AllActorVisuals.create(embedding, renderLevel, context);
		if (visual != null)
			actors.add(visual);
	}

	@Override
	public Plan<TickableVisual.Context> planTick() {
		return NestedPlan.of(ForEachPlan.of(() -> actors, ActorVisual::tick), children.tickPlan());
	}

	@Override
	public Plan<DynamicVisual.Context> planFrame() {
		return RunnablePlan.of(this::beginFrame)
			.then(NestedPlan.of(ForEachPlan.of(() -> actors, ActorVisual::beginFrame), children.framePlan()));
	}

	protected void beginFrame(DynamicVisual.Context context) {
		float partialTick = context.partialTick();
		setEmbeddingMatrices(partialTick);
		checkAndUpdateLightSections();
		setupIfReady();
		Contraption contraption = entity.getContraption();
		if (contraption != null && entity.isReadyForRender())
			children.update(embedding, contraption.getOrCreateClientContraptionLazy(), partialTick);
		for (ActorVisual actor : actors)
			actor.setContraptionNormal(contraptionMatrix.last()
				.normal());
	}

	private void setEmbeddingMatrices(float partialTick) {
		var origin = renderOrigin();
		double x, y, z;
		if (entity.isPrevPosInvalid()) {
			x = entity.getX() - origin.getX();
			y = entity.getY() - origin.getY();
			z = entity.getZ() - origin.getZ();
		} else {
			x = Mth.lerp(partialTick, entity.xo, entity.getX()) - origin.getX();
			y = Mth.lerp(partialTick, entity.yo, entity.getY()) - origin.getY();
			z = Mth.lerp(partialTick, entity.zo, entity.getZ()) - origin.getZ();
		}

		contraptionMatrix.setIdentity();
		contraptionMatrix.translate(x, y, z);
		if (entity.getContraption() != null)
			entity.applyLocalTransforms(contraptionMatrix, partialTick);

		embedding.transforms(contraptionMatrix.last()
			.pose(),
			contraptionMatrix.last()
				.normal());
	}

	@Override
	public void setSectionCollector(SectionCollector collector) {
		this.sectionCollector = collector;
		checkAndUpdateLightSections();
	}

	private void checkAndUpdateLightSections() {
		if (sectionCollector == null)
			return;
		var box = entity.getBoundingBox();

		int minSectionX = SectionPos.blockToSectionCoord(Mth.floor(box.minX) - lightPaddingBlocks);
		int minSectionY = SectionPos.blockToSectionCoord(Mth.floor(box.minY) - lightPaddingBlocks);
		int minSectionZ = SectionPos.blockToSectionCoord(Mth.floor(box.minZ) - lightPaddingBlocks);
		int maxSectionX = SectionPos.blockToSectionCoord(Mth.ceil(box.maxX) + lightPaddingBlocks);
		int maxSectionY = SectionPos.blockToSectionCoord(Mth.ceil(box.maxY) + lightPaddingBlocks);
		int maxSectionZ = SectionPos.blockToSectionCoord(Mth.ceil(box.maxZ) + lightPaddingBlocks);

		long min = SectionPos.asLong(minSectionX, minSectionY, minSectionZ);
		long max = SectionPos.asLong(maxSectionX, maxSectionY, maxSectionZ);
		if (minSection == min && maxSection == max)
			return;
		minSection = min;
		maxSection = max;

		LongSet sections = new LongArraySet();
		for (int x = minSectionX; x <= maxSectionX; x++)
			for (int y = minSectionY; y <= maxSectionY; y++)
				for (int z = minSectionZ; z <= maxSectionZ; z++)
					sections.add(SectionPos.asLong(x, y, z));
		sectionCollector.sections(sections);
	}

	@Override
	protected void _delete() {
		children.delete();
		actors.forEach(ActorVisual::delete);
		if (structure != null)
			structure.delete();
		embedding.delete();
	}

	protected static class StructureGetter extends VirtualBlockGetter {
		private final Map<BlockPos, StructureBlockInfo> blocks;
		private final int minY;
		private final int height;
		private final VirtualRenderWorld renderLevel;

		StructureGetter(Map<BlockPos, StructureBlockInfo> blocks, ClientContraption client) {
			super(p -> 0, p -> 0);
			this.blocks = blocks;
			VirtualRenderWorld renderLevel = client.getRenderLevel();
			this.renderLevel = renderLevel;
			this.minY = renderLevel.getMinY();
			this.height = renderLevel.getHeight();
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			StructureBlockInfo info = blocks.get(pos);
			return info == null ? Blocks.AIR.defaultBlockState() : info.state();
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
			return renderLevel.getBlockEntity(pos);
		}

		@Override
		public int getHeight() {
			return height;
		}

		@Override
		public int getMinY() {
			return minY;
		}
	}
}
