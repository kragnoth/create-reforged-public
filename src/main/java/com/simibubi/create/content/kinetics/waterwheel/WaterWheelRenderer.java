package com.simibubi.create.content.kinetics.waterwheel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;

import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class WaterWheelRenderer<T extends WaterWheelBlockEntity> extends KineticBlockEntityRenderer<T> {

	private static final RendererReloadCache<ModelKey, BlockStateModelPart> MODEL_CACHE =
		new RendererReloadCache<>(WaterWheelRenderer::generateModel);

	private static final Identifier PLANKS_TEMPLATE = Identifier.withDefaultNamespace("block/spruce_planks");
	private static final Identifier LOG_TEMPLATE = Identifier.withDefaultNamespace("block/spruce_log");
	private static final Identifier LOG_TOP_TEMPLATE = Identifier.withDefaultNamespace("block/spruce_log_top");

	private static final String[] LOG_LOCATIONS = { "x_log", "x_stem", "x_block", "wood/log/x" };

	protected final boolean large;

	public WaterWheelRenderer(BlockEntityRendererProvider.Context context, boolean large) {
		super(context);
		this.large = large;
	}

	public static <T extends WaterWheelBlockEntity> WaterWheelRenderer<T> standard(BlockEntityRendererProvider.Context context) {
		return new WaterWheelRenderer<>(context, false);
	}

	public static <T extends WaterWheelBlockEntity> WaterWheelRenderer<T> large(BlockEntityRendererProvider.Context context) {
		return new WaterWheelRenderer<>(context, true);
	}

	@Override
	public AABB getRenderBoundingBox(T blockEntity) {
		return new AABB(blockEntity.getBlockPos()).inflate(blockEntity.getSize());
	}

	@Override
	protected void extractModel(T be, KineticRenderState state) {
		state.renderBlockModel = false;
		state.partial = null;
		state.secondaryPart = null;
		state.orientedPart = MODEL_CACHE.get(new ModelKey(large, be.getBlockState(), be.material));
	}

	public static BlockStateModelPart generateModel(ModelKey key) {
		List<BlockStateModelPart> template = new ArrayList<>();
		if (key.large())
			getModelOf(key.state()).collectParts(RandomSource.create(42L), template);
		else
			template.add(AllPartialModels.WATER_WHEEL.get(key.state()
				.getValue(WaterWheelBlock.FACING)));

		BlockState planks = key.material();
		String wood = plankStateToWoodName(planks);
		if (wood == null) {
			planks = Blocks.OAK_PLANKS.defaultBlockState();
			wood = "oak";
		}
		BlockState log = getLogBlockState(BuiltInRegistries.BLOCK.getKey(planks.getBlock())
			.getNamespace(), wood);

		Map<Identifier, TextureAtlasSprite> sprites = Map.of(PLANKS_TEMPLATE, getSpriteOnSide(planks, Direction.UP),
			LOG_TEMPLATE, getSpriteOnSide(log, Direction.SOUTH), LOG_TOP_TEMPLATE, getSpriteOnSide(log, Direction.UP));

		List<BakedQuad> quads = new ArrayList<>();
		for (BlockStateModelPart part : template) {
			for (Direction side : Direction.values())
				retexture(part.getQuads(side), sprites, quads);
			retexture(part.getQuads(null), sprites, quads);
		}
		int materialFlags = 0;
		for (BakedQuad quad : quads)
			materialFlags |= quad.materialInfo()
				.flags();
		return new Part(List.copyOf(quads), template.getFirst(), getModelOf(planks).particleMaterial(), materialFlags);
	}

	private static void retexture(List<BakedQuad> template, Map<Identifier, TextureAtlasSprite> sprites,
		List<BakedQuad> quads) {
		for (BakedQuad quad : template) {
			BakedQuad.MaterialInfo info = quad.materialInfo();
			TextureAtlasSprite target = sprites.get(info.sprite()
				.contents()
				.name());
			if (target == null || target == info.sprite()) {
				quads.add(quad);
				continue;
			}
			long[] uv = new long[4];
			for (int i = 0; i < 4; i++)
				uv[i] = UVPair.pack(
					target.getU(SpriteShiftEntry.getUnInterpolatedU(info.sprite(), UVPair.unpackU(quad.packedUV(i)))),
					target.getV(SpriteShiftEntry.getUnInterpolatedV(info.sprite(), UVPair.unpackV(quad.packedUV(i)))));
			quads.add(new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), uv[0], uv[1],
				uv[2], uv[3], quad.direction(),
				new BakedQuad.MaterialInfo(target, info.layer(), info.itemRenderType(), info.tintIndex(), info.shade(),
					info.lightEmission(), info.ambientOcclusion()),
				quad.bakedNormals(), quad.bakedColors()));
		}
	}

	private static @Nullable String plankStateToWoodName(BlockState planks) {
		String path = BuiltInRegistries.BLOCK.getKey(planks.getBlock())
			.getPath();
		if (path.endsWith("_planks"))
			return (path.startsWith("archwood") ? "blue_" : "") + path.substring(0, path.length() - 7);
		if (path.contains("wood/planks/"))
			return path.substring(12);
		return null;
	}

	private static BlockState getLogBlockState(String namespace, String wood) {
		for (String location : LOG_LOCATIONS) {
			Optional<BlockState> state = BuiltInRegistries.BLOCK
				.getOptional(Identifier.fromNamespaceAndPath(namespace, location.replace("x", wood)))
				.map(Block::defaultBlockState);
			if (state.isPresent())
				return state.get();
		}
		return Blocks.OAK_LOG.defaultBlockState();
	}

	private static BlockStateModel getModelOf(BlockState state) {
		return Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
	}

	private static TextureAtlasSprite getSpriteOnSide(BlockState state, Direction side) {
		BlockStateModel model = getModelOf(state);
		List<BlockStateModelPart> parts = new ArrayList<>();
		model.collectParts(RandomSource.create(42L), parts);
		for (BlockStateModelPart part : parts)
			for (BakedQuad quad : part.getQuads(side))
				return quad.materialInfo()
					.sprite();
		for (BlockStateModelPart part : parts)
			for (BakedQuad quad : part.getQuads(null))
				if (quad.direction() == side)
					return quad.materialInfo()
						.sprite();
		return model.particleMaterial()
			.sprite();
	}

	public record ModelKey(boolean large, BlockState state, BlockState material) {
	}

	private record Part(List<BakedQuad> quads, BlockStateModelPart template, Material.Baked particleMaterial,
		@BakedQuad.MaterialFlags int materialFlags) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return direction == null ? quads : List.of();
		}

		@Override
		public boolean useAmbientOcclusion() {
			return template.useAmbientOcclusion();
		}

		@Override
		public TriState ambientOcclusion() {
			return template.ambientOcclusion();
		}
	}

}
