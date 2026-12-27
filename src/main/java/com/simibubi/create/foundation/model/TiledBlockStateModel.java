package com.simibubi.create.foundation.model;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.joml.Vector3fc;

import com.simibubi.create.Create;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class TiledBlockStateModel extends DelegateBlockStateModel {

	public TiledBlockStateModel(BlockStateModel delegate) {
		super(delegate);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		List<BlockStateModelPart> inner = new ArrayList<>();
		delegate.collectParts(level, pos, state, random, inner);
		BlockPos immutable = pos.immutable();
		for (BlockStateModelPart part : inner)
			parts.add(new TiledPart(part, immutable));
	}

	@Override
	@Deprecated
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
		List<BlockStateModelPart> inner = new ArrayList<>();
		delegate.collectParts(random, inner);
		for (BlockStateModelPart part : inner)
			parts.add(new TiledPart(part, BlockPos.ZERO));
	}

	static int tilesOf(TextureAtlasSprite sprite) {
		if (!Create.ID.equals(sprite.contents().name().getNamespace()))
			return 1;
		int w = sprite.contents().width();
		return w > 16 && w == sprite.contents().height() ? w / 16 : 1;
	}

	private static BakedQuad retile(BakedQuad q, BlockPos pos, int tiles) {
		Direction d = q.direction();
		TextureAtlasSprite s = q.materialInfo().sprite();
		float[] us = new float[4];
		float[] vs = new float[4];
		float cu = 0, cv = 0;
		for (int k = 0; k < 4; k++) {
			Vector3fc p = q.position(k);
			float x = pos.getX() + p.x();
			float y = pos.getY() + p.y();
			float z = pos.getZ() + p.z();
			switch (d.getAxis()) {
			case Z -> {
				us[k] = x;
				vs[k] = -y;
			}
			case X -> {
				us[k] = z;
				vs[k] = -y;
			}
			default -> {
				us[k] = x;
				vs[k] = z;
			}
			}
			cu += us[k] / 4;
			cv += vs[k] / 4;
		}
		int bu = Mth.floor(cu);
		int bv = Mth.floor(cv);
		int tu = Math.floorMod(bu, tiles);
		int tv = Math.floorMod(bv, tiles);
		long[] uv = new long[4];
		for (int k = 0; k < 4; k++) {
			float lu = Mth.clamp(us[k] - bu, 0, 1);
			float lv = Mth.clamp(vs[k] - bv, 0, 1);
			uv[k] = UVPair.pack(s.getU((tu + lu) / tiles), s.getV((tv + lv) / tiles));
		}
		return new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(), uv[0], uv[1], uv[2],
			uv[3], d, q.materialInfo());
	}

	private record TiledPart(BlockStateModelPart delegate, BlockPos pos) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			List<BakedQuad> quads = delegate.getQuads(direction);
			List<BakedQuad> out = null;
			for (int i = 0; i < quads.size(); i++) {
				BakedQuad q = quads.get(i);
				int tiles = tilesOf(q.materialInfo()
					.sprite());
				if (tiles > 1) {
					if (out == null) {
						out = new ArrayList<>(quads.size());
						for (int k = 0; k < i; k++)
							out.add(quads.get(k));
					}
					out.add(retile(q, pos, tiles));
				} else if (out != null) {
					out.add(q);
				}
			}
			return out == null ? quads : out;
		}

		@Override
		public boolean useAmbientOcclusion() {
			return delegate.useAmbientOcclusion();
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
