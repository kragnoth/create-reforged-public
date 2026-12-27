package com.simibubi.create.content.kinetics.base;

import com.simibubi.create.foundation.lib.render.CachedBuffers;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class KineticBlockEntityRenderer<T extends KineticBlockEntity> implements BlockEntityRenderer<T, KineticRenderState> {

	public static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

	protected final BlockModelResolver blockModelResolver;

	public KineticBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public AABB getRenderBoundingBox(T blockEntity) {
		return new AABB(blockEntity.getBlockPos()).inflate(1);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new KineticRenderState();
	}

	@Override
	public void extractRenderState(T be, KineticRenderState state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.partialTicks = partialTicks;
		state.visualized = hasVisual(be);
		state.tint = be.effects.tint();
		state.axis = getRotationAxisOf(be);
		state.angle = getAngleForBe(be, be.getBlockPos(), state.axis, partialTicks);
		extractModel(be, state);
	}

	protected void extractModel(T be, KineticRenderState state) {
		state.partial = null;
		state.orientedPart = null;
		state.secondaryPart = null;
		state.staticPart = null;
		state.renderBlockModel = true;
		state.modelState = getRenderedBlockState(be);
		if (!state.visualized)
			blockModelResolver.update(state.model, state.modelState, DISPLAY_CONTEXT);
	}

	protected BlockState getRenderedBlockState(T be) {
		return be.getBlockState();
	}

	@Override
	public void submit(KineticRenderState state, PoseStack poseStack, SubmitNodeCollector collector,
		CameraRenderState camera) {
		if (state.visualized)
			return;
		poseStack.pushPose();
		rotateCentered(poseStack, state.axis, state.angle);
		if (state.renderBlockModel) {
			if (state.tint == -1 || state.modelState == null)
				state.model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			else
				CachedBuffers.block(state.modelState)
					.light(state.lightCoords)
					.color(state.tint)
					.submit(poseStack, collector);
		}
		if (state.partial != null)
			submitPartial(poseStack, collector, state.partial, state.partialFacing, state.lightCoords, state.tint);
		if (state.orientedPart != null)
			submitPart(poseStack, collector, state.orientedPart, state.lightCoords, state.tint);
		poseStack.popPose();

		if (state.secondaryPart != null) {
			poseStack.pushPose();
			rotateCentered(poseStack, state.axis, state.secondaryAngle);
			submitPart(poseStack, collector, state.secondaryPart, state.lightCoords, state.tint);
			poseStack.popPose();
		}

		if (state.staticPart != null) {
			poseStack.pushPose();
			poseStack.translate(0, -state.staticPartDrop, 0);
			submitPart(poseStack, collector, state.staticPart, state.lightCoords);
			poseStack.popPose();
		}
	}


	public static void rotateCentered(PoseStack poseStack, Direction.Axis axis, float angle) {
		poseStack.translate(.5f, .5f, .5f);
		poseStack.mulPose(switch (axis) {
			case X -> Axis.XP.rotation(angle);
			case Y -> Axis.YP.rotation(angle);
			case Z -> Axis.ZP.rotation(angle);
		});
		poseStack.translate(-.5f, -.5f, -.5f);
	}

	public static void submitPart(PoseStack poseStack, SubmitNodeCollector collector, BlockStateModelPart part,
		int light) {
		collector.submitBlockModel(poseStack, Sheets.cutoutBlockSheet(), List.of(part), BlockModelRenderState.EMPTY_TINTS,
			light, OverlayTexture.NO_OVERLAY, 0);
	}

	public static void submitPart(PoseStack poseStack, SubmitNodeCollector collector, BlockStateModelPart part,
		int light, int tint) {
		if (tint == -1)
			submitPart(poseStack, collector, part, light);
		else
			CachedBuffers.part(part)
				.light(light)
				.color(tint)
				.submit(poseStack, collector);
	}

	public static void submitPartial(PoseStack poseStack, SubmitNodeCollector collector, BlockStateModelPart part,
		Direction facing, int light) {
		submitPartial(poseStack, collector, part, facing, light, -1);
	}

	public static void submitPartial(PoseStack poseStack, SubmitNodeCollector collector, BlockStateModelPart part,
		Direction facing, int light, int tint) {
		poseStack.pushPose();
		poseStack.translate(.5f, .5f, .5f);
		switch (facing) {
			case SOUTH -> {}
			case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
			case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
			case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90));
			case UP -> poseStack.mulPose(Axis.XP.rotationDegrees(-90));
			case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(90));
		}
		poseStack.translate(-.5f, -.5f, -.5f);
		submitPart(poseStack, collector, part, light, tint);
		poseStack.popPose();
	}

	public static float getRenderTime(Level level, float partialTicks) {
		Minecraft mc = Minecraft.getInstance();
		long ticks = level == mc.level ? mc.levelRenderer.getTicks() : level.getGameTime();
		return (ticks % 24000L) + partialTicks;
	}

	public static boolean hasVisual(BlockEntity be) {
		return VisualizationManager.supportsVisualization(be.getLevel()) && VisualizationHelper.canVisualize(be);
	}

	public static float getAngleForBe(KineticBlockEntity be, final BlockPos pos, Direction.Axis axis,
		float partialTicks) {
		float time = getRenderTime(be.getLevel(), partialTicks);
		float offset = getRotationOffsetForPosition(be, pos, axis);
		return ((time * be.getSpeed() * 3f / 10 + offset) % 360) / 180 * (float) Math.PI;
	}

	public static float getRotationOffsetForPosition(KineticBlockEntity be, final BlockPos pos,
		final Direction.Axis axis) {
		return rotationOffset(be.getBlockState(), axis, pos) + be.getRotationAngleOffset(axis);
	}

	public static float rotationOffset(BlockState state, Direction.Axis axis, Vec3i pos) {
		if (shouldOffset(axis, pos)) {
			return 22.5f;
		} else {
			return ICogWheel.isLargeCog(state) ? 11.25f : 0;
		}
	}

	public static boolean shouldOffset(Direction.Axis axis, Vec3i pos) {
		int x = (axis == Direction.Axis.X) ? 0 : pos.getX();
		int y = (axis == Direction.Axis.Y) ? 0 : pos.getY();
		int z = (axis == Direction.Axis.Z) ? 0 : pos.getZ();
		return ((x + y + z) % 2) == 0;
	}

	public static Direction.Axis getRotationAxisOf(KineticBlockEntity be) {
		BlockState state = be.getBlockState();
		return state.getBlock() instanceof IRotate rotate ? rotate.getRotationAxis(state) : Direction.Axis.Y;
	}



	public static BlockState shaft(Direction.Axis axis) {
		return AllBlocks.SHAFT.get()
			.defaultBlockState()
			.setValue(BlockStateProperties.AXIS, axis);
	}

	public static SuperByteBuffer kineticRotationTransform(SuperByteBuffer buffer, KineticBlockEntity be,
		Direction.Axis axis, float angle, int light) {
		return buffer.light(light)
			.color(be.effects.tint())
			.rotateCentered(angle, Direction.get(Direction.AxisDirection.POSITIVE, axis));
	}

	public static SuperByteBuffer standardKineticRotationTransform(SuperByteBuffer buffer, KineticBlockEntity be,
		int light, float partialTicks) {
		Direction.Axis axis = getRotationAxisOf(be);
		return kineticRotationTransform(buffer, be, axis, getAngleForBe(be, be.getBlockPos(), axis, partialTicks),
			light);
	}

	public static void renderRotatingBuffer(KineticBlockEntity be, SuperByteBuffer buffer, PoseStack poseStack,
		SubmitNodeCollector collector, int light, float partialTicks) {
		standardKineticRotationTransform(buffer, be, light, partialTicks).submit(poseStack, collector);
	}

}
