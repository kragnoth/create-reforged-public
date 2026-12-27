package com.simibubi.create.content.logistics.tableCloth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.model.geom.builders.UVPair;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class TableClothModel extends DelegateBlockStateModel {

	private static final Map<Block, List<List<BakedQuad>>> CORNERS = new ConcurrentHashMap<>();

	public TableClothModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	public static void reload() {
		CORNERS.clear();
	}

	@Override
	public void collectParts(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		List<BlockStateModelPart> original = new ArrayList<>();
		super.collectParts(world, pos, state, random, original);

		boolean[] culled = new boolean[4];
		for (Direction side : Iterate.horizontalDirections)
			culled[side.get2DDataValue()] = !Block.shouldRenderFace(world, pos, state,
				world.getBlockState(pos.relative(side)), side);

		for (BlockStateModelPart part : original) {
			@SuppressWarnings("unchecked")
			List<BakedQuad>[] added = new List[4];
			for (Direction side : Iterate.horizontalDirections) {
				if (culled[side.getClockWise()
					.get2DDataValue()])
					continue;
				added[side.get2DDataValue()] = getCorner(state.getBlock(), side.get2DDataValue());
			}
			parts.add(new Part(part, added));
		}
	}

	private List<BakedQuad> getCorner(Block block, int corner) {
		List<List<BakedQuad>> corners = CORNERS.get(block);
		if (corners == null) {
			TextureAtlasSprite targetSprite = particleMaterial().sprite();
			corners = new ArrayList<>();
			for (AllPartialModels.Partial partial : List.of(AllPartialModels.TABLE_CLOTH_SW,
				AllPartialModels.TABLE_CLOTH_NW, AllPartialModels.TABLE_CLOTH_NE, AllPartialModels.TABLE_CLOTH_SE))
				corners.add(getCornerQuads(targetSprite, partial.get()));
			CORNERS.put(block, corners);
		}
		return corners.get(corner);
	}

	private static List<BakedQuad> getCornerQuads(TextureAtlasSprite target, @Nullable BlockStateModelPart partial) {
		List<BakedQuad> quads = new ArrayList<>();
		if (partial == null)
			return quads;
		for (BakedQuad quad : partial.getQuads(null)) {
			BakedQuad.MaterialInfo info = quad.materialInfo();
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
		return quads;
	}

	private record Part(BlockStateModelPart original, List<BakedQuad>[] added) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction side) {
			List<BakedQuad> quads = original.getQuads(side);
			if (side == null || side.getAxis()
				.isVertical() || added[side.get2DDataValue()] == null)
				return quads;
			List<BakedQuad> copy = new ArrayList<>(quads);
			copy.addAll(added[side.get2DDataValue()]);
			return copy;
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
			return original.particleMaterial();
		}

		@Override
		@BakedQuad.MaterialFlags
		public int materialFlags() {
			return original.materialFlags();
		}
	}

}
