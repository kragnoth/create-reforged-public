package com.simibubi.create.content.decoration.copycat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

import com.simibubi.create.Create;

public class CopycatModel extends DelegateBlockStateModel {

	private static final AABB CUBE = new AABB(BlockPos.ZERO);
	private static final int UNCULLED = 6;

	private final BlockState ownState;

	public CopycatModel(BlockStateModel delegate, BlockState ownState) {
		super(delegate);
		this.ownState = ownState;
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	static class Events {

		@SubscribeEvent
		static void wrapModels(ModelEvent.ModifyBakingResult event) {
			Map<BlockState, BlockStateModel> models = event.getBakingResult()
				.blockStateModels();
			for (Block block : List.of(AllBlocks.COPYCAT_PANEL.get(), AllBlocks.COPYCAT_STEP.get()))
				for (BlockState state : block.getStateDefinition()
					.getPossibleStates())
					models.computeIfPresent(state, (s, model) -> new CopycatModel(model, s));
		}

		@SubscribeEvent
		static void registerTints(RegisterColorHandlersEvent.BlockTintSources event) {
			List<BlockTintSource> layers = new ArrayList<>();
			for (int i = 0; i < 4; i++) {
				int layer = i;
				layers.add(new BlockTintSource() {
					@Override
					public int color(BlockState state) {
						return -1;
					}

					@Override
					public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
						BlockState material = getMaterial(level, pos);
						BlockTintSource source = Minecraft.getInstance()
							.getBlockColors()
							.getTintSource(material, layer);
						return source == null ? -1 : source.colorInWorld(material, level, pos);
					}
				});
			}
			event.register(layers, AllBlocks.COPYCAT_PANEL.get(), AllBlocks.COPYCAT_STEP.get());
		}
	}

	private static BlockState getMaterial(BlockAndTintGetter level, BlockPos pos) {
		BlockState material = CopycatBlock.getMaterial(level, pos);
		return material.isAir() ? AllBlocks.COPYCAT_BASE.get()
			.defaultBlockState() : material;
	}

	private static BlockStateModel getModelOf(BlockState state) {
		return Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
	}

	@Override
	@Deprecated
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
		BlockState material = AllBlocks.COPYCAT_BASE.get()
			.defaultBlockState();
		List<BlockStateModelPart> template = new ArrayList<>();
		getModelOf(material).collectParts(random, template);
		for (BlockStateModelPart part : template)
			parts.add(crop(part, material, random, new boolean[6], false));
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		if (!(state.getBlock() instanceof CopycatBlock copycat)) {
			super.collectParts(level, pos, state, random, parts);
			return;
		}
		BlockState material = getMaterial(level, pos);
		boolean[] occluded = getOcclusion(level, pos, state, material, copycat);
		boolean emissive = material.emissiveRendering(level, pos);
		List<BlockStateModelPart> template = new ArrayList<>();
		getModelOf(material).collectParts(
			new FilteredBlockAndTintGetter(level,
				target -> copycat.canConnectTexturesToward(level, pos, target, state)),
			pos, material, random, template);
		for (BlockStateModelPart part : template)
			parts.add(crop(part, material, random, occluded, emissive));
	}

	private static boolean[] getOcclusion(BlockAndTintGetter level, BlockPos pos, BlockState state,
		BlockState material, CopycatBlock copycat) {
		boolean[] occluded = new boolean[6];
		BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
		for (Direction face : Iterate.directions) {
			BlockState neighbour = level.getBlockState(neighbourPos.setWithOffset(pos, face));
			occluded[face.get3DDataValue()] = state.supportsExternalFaceHiding()
				&& neighbour.hidesNeighborFace(level, neighbourPos, state, face.getOpposite())
				|| copycat.canFaceBeOccluded(state, face)
					&& !Block.shouldRenderFace(level, pos, material, neighbour, face);
		}
		return occluded;
	}

	private BlockStateModelPart crop(BlockStateModelPart template, BlockState material, RandomSource random,
		boolean[] occluded, boolean emissive) {
		List<List<BakedQuad>> sides = new ArrayList<>(7);
		for (int i = 0; i < 7; i++)
			sides.add(new ArrayList<>());

		boolean panel = ownState.getBlock() instanceof CopycatPanelBlock;
		BlockStateModelPart bars = null;
		if (panel && CopycatSpecialCases.isBarsMaterial(material)) {
			List<BlockStateModelPart> barParts = new ArrayList<>();
			getModelOf(AllBlocks.COPYCAT_BARS.get()
				.defaultBlockState()
				.setValue(CopycatPanelBlock.FACING, ownState.getValue(CopycatPanelBlock.FACING))).collectParts(random,
					barParts);
			if (!barParts.isEmpty())
				bars = barParts.getFirst();
		}

		for (int i = 0; i < 7; i++) {
			Direction side = i == UNCULLED ? null : Direction.from3DDataValue(i);
			if (side != null && occluded[i])
				continue;
			boolean always = side != null && ((CopycatBlock) ownState.getBlock()).shouldFaceAlwaysRender(ownState, side);
			List<BakedQuad> out = sides.get(always ? UNCULLED : i);
			if (bars != null)
				bars(bars.getQuads(side), side, template, out);
			else if (panel && CopycatSpecialCases.isTrapdoorMaterial(material))
				out.addAll(template.getQuads(side));
			else if (panel)
				panel(template.getQuads(side), ownState.getValue(CopycatPanelBlock.FACING), out);
			else
				step(template.getQuads(side), ownState.getValue(CopycatStepBlock.FACING),
					ownState.getValue(CopycatStepBlock.HALF) == Half.TOP, out);
		}

		if (emissive)
			for (List<BakedQuad> quads : sides)
				quads.replaceAll(CopycatModel::emissive);
		return new Part(sides, template, bars == null);
	}

	private static void panel(List<BakedQuad> template, Direction facing, List<BakedQuad> out) {
		Vec3 normal = Vec3.atLowerCornerOf(facing.getUnitVec3i());
		Vec3 normalScaled14 = normal.scale(14 / 16f);

		for (boolean front : Iterate.trueAndFalse) {
			Vec3 offset = normal.scale(front ? 0 : -13 / 16f);
			float contract = 16 - (front ? 1 : 2);
			AABB bb = CUBE.contract(normal.x * contract / 16, normal.y * contract / 16, normal.z * contract / 16);
			if (!front)
				bb = bb.move(normalScaled14);
			for (BakedQuad quad : template)
				if (quad.direction() != (front ? facing : facing.getOpposite()))
					out.add(cropAndMove(quad, bb, offset));
		}
	}

	private static void step(List<BakedQuad> template, Direction facing, boolean upperHalf, List<BakedQuad> out) {
		Vec3 normal = Vec3.atLowerCornerOf(facing.getUnitVec3i());
		AABB bb = CUBE.contract(-normal.x * .75, .75, -normal.z * .75);

		for (boolean top : Iterate.trueAndFalse) {
			for (boolean front : Iterate.trueAndFalse) {
				AABB piece = bb;
				if (front)
					piece = piece.move(normal.scale(-.75));
				if (top)
					piece = piece.move(0, .75, 0);

				Vec3 offset = Vec3.ZERO;
				if (front)
					offset = offset.add(normal.scale(.5));
				if (top != upperHalf)
					offset = offset.add(0, upperHalf ? .5 : -.5, 0);

				for (BakedQuad quad : template) {
					Direction direction = quad.direction();
					if (direction == (front ? facing : facing.getOpposite()))
						continue;
					if (direction == (top ? Direction.DOWN : Direction.UP))
						continue;
					out.add(cropAndMove(quad, piece, offset));
				}
			}
		}
	}

	private void bars(List<BakedQuad> quads, @Nullable Direction side, BlockStateModelPart template,
		List<BakedQuad> out) {
		TextureAtlasSprite target = template.particleMaterial()
			.sprite();
		boolean vertical = ownState.getValue(CopycatPanelBlock.FACING)
			.getAxis() == Axis.Y;
		if (side != null && (vertical || side.getAxis() == Axis.Y))
			for (BakedQuad quad : template.getQuads(null))
				if (quad.direction() == Direction.UP) {
					target = quad.materialInfo()
						.sprite();
					break;
				}
		for (BakedQuad quad : quads) {
			BakedQuad.MaterialInfo info = quad.materialInfo();
			long[] uv = new long[4];
			for (int i = 0; i < 4; i++) {
				long packed = quad.packedUV(i);
				uv[i] = UVPair.pack(
					target.getU(SpriteShiftEntry.getUnInterpolatedU(info.sprite(), UVPair.unpackU(packed))),
					target.getV(SpriteShiftEntry.getUnInterpolatedV(info.sprite(), UVPair.unpackV(packed))));
			}
			out.add(new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), uv[0], uv[1],
				uv[2], uv[3], quad.direction(),
				new BakedQuad.MaterialInfo(target, info.layer(), info.itemRenderType(), info.tintIndex(), info.shade(),
					info.lightEmission(), info.ambientOcclusion()),
				quad.bakedNormals(), quad.bakedColors()));
		}
	}

	private static BakedQuad emissive(BakedQuad quad) {
		BakedQuad.MaterialInfo info = quad.materialInfo();
		return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(),
			quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), quad.direction(),
			new BakedQuad.MaterialInfo(info.sprite(), info.layer(), info.itemRenderType(), info.tintIndex(),
				info.shade(), 15, info.ambientOcclusion()),
			quad.bakedNormals(), quad.bakedColors());
	}

	public static BakedQuad cropAndMove(BakedQuad quad, AABB crop, Vec3 move) {
		TextureAtlasSprite sprite = quad.materialInfo()
			.sprite();
		Vec3[] xyz = new Vec3[4];
		float[] u = new float[4], v = new float[4];
		for (int i = 0; i < 4; i++) {
			xyz[i] = new Vec3(quad.position(i));
			u[i] = SpriteShiftEntry.getUnInterpolatedU(sprite, UVPair.unpackU(quad.packedUV(i)));
			v[i] = SpriteShiftEntry.getUnInterpolatedV(sprite, UVPair.unpackV(quad.packedUV(i)));
		}

		Vec3 a = xyz[3].subtract(xyz[0]), b = xyz[1].subtract(xyz[0]);
		double aa = Math.max(a.lengthSqr(), 1e-8), bb = Math.max(b.lengthSqr(), 1e-8);

		Vec3[] cropped = new Vec3[4];
		long[] uv = new long[4];
		for (int i = 0; i < 4; i++) {
			cropped[i] = new Vec3(Math.clamp(xyz[i].x, crop.minX, crop.maxX), Math.clamp(xyz[i].y, crop.minY, crop.maxY),
				Math.clamp(xyz[i].z, crop.minZ, crop.maxZ));
			Vec3 diff = cropped[i].subtract(xyz[i]);
			if (diff.lengthSqr() == 0) {
				uv[i] = quad.packedUV(i);
				continue;
			}
			float alongA = (float) (diff.dot(a) / aa), alongB = (float) (diff.dot(b) / bb);
			uv[i] = UVPair.pack(sprite.getU(u[i] + alongA * (u[3] - u[0]) + alongB * (u[1] - u[0])),
				sprite.getV(v[i] + alongA * (v[3] - v[0]) + alongB * (v[1] - v[0])));
		}

		return new BakedQuad(cropped[0].add(move)
			.toVector3f(),
			cropped[1].add(move)
				.toVector3f(),
			cropped[2].add(move)
				.toVector3f(),
			cropped[3].add(move)
				.toVector3f(),
			uv[0], uv[1], uv[2], uv[3], quad.direction(), quad.materialInfo(), quad.bakedNormals(), quad.bakedColors());
	}

	@Override
	public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState material = getMaterial(level, pos);
		return getModelOf(material).particleMaterial(level, pos, material);
	}

	@Override
	@Deprecated
	public Material.Baked particleMaterial() {
		return getModelOf(AllBlocks.COPYCAT_BASE.get()
			.defaultBlockState()).particleMaterial();
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		BlockState material = getMaterial(level, pos);
		return getModelOf(material).materialFlags(level, pos, material);
	}

	private record Part(List<List<BakedQuad>> sides, BlockStateModelPart template, boolean occlusion)
		implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return Collections.unmodifiableList(sides.get(direction == null ? UNCULLED : direction.get3DDataValue()));
		}

		@Override
		public boolean useAmbientOcclusion() {
			return occlusion && template.useAmbientOcclusion();
		}

		@Override
		public TriState ambientOcclusion() {
			return occlusion ? template.ambientOcclusion() : TriState.FALSE;
		}

		@Override
		public Material.Baked particleMaterial() {
			return template.particleMaterial();
		}

		@Override
		@BakedQuad.MaterialFlags
		public int materialFlags() {
			return template.materialFlags();
		}
	}

}
