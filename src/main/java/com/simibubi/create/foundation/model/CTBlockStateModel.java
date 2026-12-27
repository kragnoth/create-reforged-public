package com.simibubi.create.foundation.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour.CTContext;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class CTBlockStateModel extends DelegateBlockStateModel {

	protected final ConnectedTextureBehaviour behaviour;

	public CTBlockStateModel(BlockStateModel delegate, ConnectedTextureBehaviour behaviour) {
		super(delegate);
		this.behaviour = behaviour;
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		List<BlockStateModelPart> inner = new ArrayList<>();
		delegate.collectParts(level, pos, state, random, inner);
		int[] indices = createCTData(level, pos, state);
		boolean any = false;
		for (int index : indices)
			any |= index != -1;
		for (BlockStateModelPart part : inner)
			parts.add(wrapPart(any ? new CTPart(part, behaviour, state, random, indices) : part, level, pos, state));
	}

	protected BlockStateModelPart wrapPart(BlockStateModelPart part, BlockAndTintGetter level, BlockPos pos,
		BlockState state) {
		return part;
	}

	protected int[] createCTData(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		int[] indices = new int[6];
		Arrays.fill(indices, -1);
		BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
		for (Direction face : Direction.values()) {
			if (!behaviour.buildContextForOccludedDirections() && !Block.shouldRenderFace(level, pos, state,
				level.getBlockState(mutablePos.setWithOffset(pos, face)), face))
				continue;
			CTType dataType = behaviour.getDataType(level, pos, state, face);
			if (dataType == null)
				continue;
			CTContext context = behaviour.buildContext(level, pos, state, face, dataType.getContextRequirement());
			indices[face.get3DDataValue()] = dataType.getTextureIndex(context);
		}
		return indices;
	}

	static BakedQuad shift(BakedQuad q, CTSpriteShiftEntry shift, int index) {
		long[] uv = new long[4];
		for (int k = 0; k < 4; k++) {
			long packed = q.packedUV(k);
			uv[k] = UVPair.pack(shift.getTargetU(UVPair.unpackU(packed), index),
				shift.getTargetV(UVPair.unpackV(packed), index));
		}
		return new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(), uv[0], uv[1], uv[2], uv[3],
			q.direction(), q.materialInfo(), q.bakedNormals(), q.bakedColors());
	}

	private record CTPart(BlockStateModelPart delegate, ConnectedTextureBehaviour behaviour, BlockState state,
		RandomSource random, int[] indices) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			List<BakedQuad> quads = delegate.getQuads(direction);
			List<BakedQuad> out = null;
			for (int i = 0; i < quads.size(); i++) {
				BakedQuad q = quads.get(i);
				BakedQuad shifted = shifted(q);
				if (shifted != q && out == null) {
					out = new ArrayList<>(quads.size());
					for (int k = 0; k < i; k++)
						out.add(quads.get(k));
				}
				if (out != null)
					out.add(shifted);
			}
			return out == null ? quads : out;
		}

		private BakedQuad shifted(BakedQuad q) {
			int index = indices[q.direction()
				.get3DDataValue()];
			if (index == -1)
				return q;
			var sprite = q.materialInfo()
				.sprite();
			CTSpriteShiftEntry shift = behaviour.getShift(state, random, q.direction(), sprite);
			if (shift == null || sprite != shift.getOriginal())
				return q;
			return shift(q, shift, index);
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
}
