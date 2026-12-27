package com.simibubi.create.content.logistics.depot;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.lib.data.IntAttached;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EjectorRenderer extends KineticBlockEntityRenderer<EjectorBlockEntity> {

	static final Vec3 pivot = VecHelper.voxelSpace(0, 11.25, 0.75);

	private final ItemModelResolver itemModelResolver;
	private final DepotRenderer<EjectorBlockEntity> depotRenderer;

	public static class Flying {
		final ItemStackRenderState item = new ItemStackRenderState();
		Vec3 offset = Vec3.ZERO;
		float time;
		boolean box;
	}

	public static class State extends KineticRenderState {
		final DepotRenderer.State depot = new DepotRenderer.State();
		final List<Flying> flying = new ArrayList<>();
		boolean hasDepotItems;
		float lidAngle;
		Direction facing = Direction.NORTH;
		BlockState ejectorState = Blocks.AIR.defaultBlockState();
	}

	public EjectorRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
		itemModelResolver = context.itemModelResolver();
		depotRenderer = new DepotRenderer<>(context);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	public AABB getRenderBoundingBox(EjectorBlockEntity be) {
		return be.launchedItems.isEmpty() ? new AABB(be.getBlockPos()).inflate(1) : AABB.INFINITE;
	}

	@Override
	protected BlockState getRenderedBlockState(EjectorBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

	@Override
	public void extractRenderState(EjectorBlockEntity be, KineticRenderState kineticState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, kineticState, partialTicks, cameraPosition, breakProgress);
		State state = (State) kineticState;
		state.ejectorState = be.getBlockState();
		state.facing = be.getFacing();
		state.lidAngle = be.getLidProgress(partialTicks) * 70;

		state.flying.clear();
		float maxTime = (float) (be.earlyTarget != null ? be.earlyTargetTime : be.launcher.getTotalFlyingTicks());
		int seed = 0;
		for (IntAttached<ItemStack> intAttached : be.launchedItems) {
			float time = intAttached.getFirst() + partialTicks;
			if (time > maxTime)
				continue;
			Flying f = new Flying();
			f.time = time;
			f.box = PackageItem.isPackage(intAttached.getValue());
			f.offset = be.getLaunchedItemLocation(time)
				.subtract(Vec3.atLowerCornerOf(be.getBlockPos()));
			itemModelResolver.updateForTopItem(f.item, intAttached.getValue(), ItemDisplayContext.FIXED, be.getLevel(),
				null, seed++);
			state.flying.add(f);
		}

		DepotBehaviour behaviour = be.getBehaviour(DepotBehaviour.TYPE);
		state.hasDepotItems = behaviour != null && !behaviour.isEmpty();
		if (state.hasDepotItems) {
			depotRenderer.extractRenderState(be, state.depot, partialTicks, cameraPosition, breakProgress);
		}
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, ms, collector, camera);
		State state = (State) kineticState;

		if (!state.visualized) {
			ms.pushPose();
			applyLidAngle(state.ejectorState, state.lidAngle, TransformStack.of(ms));
			CachedBuffers.partial(AllPartialModels.EJECTOR_TOP, state.ejectorState)
				.light(state.lightCoords)
				.submit(ms, collector);
			ms.popPose();
		}

		PoseTransformStack msr = TransformStack.of(ms);
		Vec3 itemRotOffset = VecHelper.voxelSpace(0, 2, -1);
		for (Flying f : state.flying) {
			ms.pushPose();
			msr.translate(f.offset);
			msr.translate(itemRotOffset);
			if (f.box) {
				ms.translate(0, 4 / 16f, 0);
				ms.scale(1.5f, 1.5f, 1.5f);
				msr.rotateYDegrees(f.time * 20);
			} else {
				ms.scale(.5f, .5f, .5f);
				msr.rotateYDegrees(AngleHelper.horizontalAngle(state.facing));
				msr.rotateXDegrees(f.time * 40);
			}
			msr.translateBack(itemRotOffset);
			f.item.submit(ms, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();
		}

		if (!state.hasDepotItems)
			return;
		ms.pushPose();
		applyLidAngle(state.ejectorState, state.lidAngle, msr);
		msr.center()
			.rotateYDegrees(-180 - AngleHelper.horizontalAngle(state.ejectorState.getValue(EjectorBlock.HORIZONTAL_FACING)))
			.uncenter();
		state.depot.lightCoords = state.lightCoords;
		depotRenderer.submit(state.depot, ms, collector, camera);
		ms.popPose();
	}

	static void applyLidAngle(BlockState ejectorState, float angle, PoseTransformStack tr) {
		tr.center()
			.rotateYDegrees(180 + AngleHelper.horizontalAngle(ejectorState.getValue(EjectorBlock.HORIZONTAL_FACING)))
			.uncenter()
			.translate(pivot)
			.rotateXDegrees(-angle)
			.translateBack(pivot);
	}
}
