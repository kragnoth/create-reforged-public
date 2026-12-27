package com.simibubi.create.content.trains.track;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;

import net.createmod.catnip.api.math.VecHelper;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class TrackModel extends DelegateBlockStateModel {

	public TrackModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		Double angleIn = level.getModelData(pos)
			.get(TrackBlockEntityTilt.ASCENDING_PROPERTY);
		if (angleIn == null || !state.hasProperty(TrackBlock.SHAPE)) {
			delegate.collectParts(level, pos, state, random, parts);
			return;
		}
		List<BlockStateModelPart> inner = new ArrayList<>();
		delegate.collectParts(level, pos, state, random, inner);
		UnaryOperator<Vector3fc> transform = transform(state.getValue(TrackBlock.SHAPE), angleIn);
		for (BlockStateModelPart part : inner)
			parts.add(new TiltedPart(part, transform));
	}

	private static UnaryOperator<Vector3fc> transform(TrackShape shape, double angleIn) {
		double angle = Math.abs(angleIn);
		boolean flip = angleIn < 0;
		double hAngle = switch (shape) {
			case XO -> 0;
			case PD -> 45;
			case ZO -> 90;
			case ND -> 135;
			default -> 0;
		};
		Vec3 verticalOffset = new Vec3(0, -0.25, 0);
		Vec3 diagonalRotationPoint = shape == TrackShape.ND || shape == TrackShape.PD
			? new Vec3((Mth.SQRT_OF_TWO - 1) / 2, 0, 0)
			: Vec3.ZERO;

		return in -> {
			Vec3 v = new Vec3(in.x(), in.y(), in.z()).add(verticalOffset);
			v = VecHelper.rotateCentered(v, hAngle, Axis.Y);
			v = v.add(diagonalRotationPoint);
			v = VecHelper.rotate(v, angle, Axis.Z);
			v = v.subtract(diagonalRotationPoint);
			v = VecHelper.rotateCentered(v, -hAngle + (flip ? 180 : 0), Axis.Y);
			v = v.subtract(verticalOffset);
			return new Vector3f((float) v.x, (float) v.y, (float) v.z);
		};
	}

	private record TiltedPart(BlockStateModelPart delegate, UnaryOperator<Vector3fc> transform)
		implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return delegate.getQuads(direction)
				.stream()
				.map(q -> new BakedQuad(transform.apply(q.position0()), transform.apply(q.position1()),
					transform.apply(q.position2()), transform.apply(q.position3()), q.packedUV0(), q.packedUV1(),
					q.packedUV2(), q.packedUV3(), q.direction(), q.materialInfo(), q.bakedNormals(), q.bakedColors()))
				.toList();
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

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	static class Events {
		@SubscribeEvent
		static void wrapModels(ModelEvent.ModifyBakingResult event) {
			Map<BlockState, BlockStateModel> models = event.getBakingResult()
				.blockStateModels();
			for (BlockState state : AllBlocks.TRACK.get()
				.getStateDefinition()
				.getPossibleStates())
				models.computeIfPresent(state, (s, model) -> new TrackModel(model));
		}
	}

}
