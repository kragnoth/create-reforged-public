package com.simibubi.create.foundation.lib.render;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels.DirectionalPartial;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.math.AngleHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class CachedBuffers {

	private static final SuperByteBuffer EMPTY = new SuperByteBuffer(List.of(), null);
	private static final Map<Object, SuperByteBuffer> CACHE = new IdentityHashMap<>();
	private static final Map<BlockStateModelPart, Map<Direction, SuperByteBuffer>> FACING = new IdentityHashMap<>();

	public static SuperByteBuffer block(BlockState state) {
		BlockStateModel model = Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
		return CACHE.computeIfAbsent(model, m -> {
			List<BlockStateModelPart> parts = new ArrayList<>();
			model.collectParts(RandomSource.create(42L), parts);
			return new SuperByteBuffer(quadsOf(parts), null);
		});
	}

	public static SuperByteBuffer partial(Partial partial, BlockState referenceState) {
		return part(partial.get());
	}

	public static SuperByteBuffer partial(DirectionalPartial partial, Direction facing) {
		return part(partial.get(facing));
	}

	public static SuperByteBuffer partialFacing(Partial partial, BlockState referenceState, Direction facing) {
		BlockStateModelPart part = partial.get();
		if (part == null)
			return EMPTY;
		return FACING.computeIfAbsent(part, p -> new EnumMap<>(Direction.class))
			.computeIfAbsent(facing, f -> new SuperByteBuffer(quadsOf(List.of(part)), rotateToFace(f)));
	}

	public static PoseStack.Pose rotateToFace(Direction facing) {
		PoseStack poseStack = new PoseStack();
		poseStack.translate(.5f, .5f, .5f);
		poseStack.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
		poseStack.mulPose(Axis.XP.rotationDegrees(AngleHelper.verticalAngle(facing)));
		poseStack.translate(-.5f, -.5f, -.5f);
		return poseStack.last();
	}

	public static void invalidate() {
		CACHE.clear();
		FACING.clear();
	}

	public static SuperByteBuffer part(@Nullable BlockStateModelPart part) {
		if (part == null)
			return EMPTY;
		return CACHE.computeIfAbsent(part, p -> new SuperByteBuffer(quadsOf(List.of(part)), null));
	}

	private static List<BakedQuad> quadsOf(List<BlockStateModelPart> parts) {
		List<BakedQuad> quads = new ArrayList<>();
		for (BlockStateModelPart part : parts) {
			for (Direction direction : Direction.values())
				quads.addAll(part.getQuads(direction));
			quads.addAll(part.getQuads(null));
		}
		return quads;
	}

}
