package com.simibubi.create.content.logistics.packager;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PackagerRenderer implements BlockEntityRenderer<PackagerBlockEntity, PackagerRenderer.PackagerRenderState> {

	public static class PackagerRenderState extends BlockEntityRenderState {
		@Nullable BlockState blockState;
		Direction facing = Direction.NORTH;
		boolean hatchOpen;
		boolean visualized;
		float trayOffset;
		boolean hasItem;
		final ItemStackRenderState item = new ItemStackRenderState();
	}

	protected final ItemModelResolver itemModelResolver;

	public PackagerRenderer(BlockEntityRendererProvider.Context context) {
		itemModelResolver = context.itemModelResolver();
	}

	@Override
	public PackagerRenderState createRenderState() {
		return new PackagerRenderState();
	}

	@Override
	public void extractRenderState(PackagerBlockEntity be, PackagerRenderState state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = be.getBlockState();
		state.blockState = blockState;
		state.facing = blockState.getValue(PackagerBlock.FACING)
			.getOpposite();
		state.hatchOpen = isHatchOpen(be);
		state.trayOffset = be.getTrayOffset(partialTicks);
		state.visualized = com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer.hasVisual(be);
		ItemStack renderedBox = be.getRenderedBox();
		state.hasItem = !renderedBox.isEmpty();
		if (state.hasItem)
			itemModelResolver.updateForTopItem(state.item, renderedBox, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
	}

	@Override
	public void submit(PackagerRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		BlockState blockState = state.blockState;
		if (blockState == null)
			return;
		Direction facing = state.facing;
		int light = state.lightCoords;

		if (!state.visualized) {
		CachedBuffers.partial(state.hatchOpen ? AllPartialModels.PACKAGER_HATCH_OPEN : AllPartialModels.PACKAGER_HATCH_CLOSED,
				blockState)
			.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(.49999f))
			.rotateYCenteredDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXCenteredDegrees(AngleHelper.verticalAngle(facing))
			.light(light)
			.submit(ms, collector);

		CachedBuffers.partial(getTrayModel(blockState), blockState)
			.translate(Vec3.atLowerCornerOf(facing.getUnitVec3i())
				.scale(state.trayOffset))
			.rotateYCenteredDegrees(facing.toYRot())
			.light(light)
			.submit(ms, collector);

		}
		if (!state.hasItem)
			return;
		ms.pushPose();
		Vec3 offset = Vec3.atLowerCornerOf(facing.getUnitVec3i())
			.scale(state.trayOffset);
		ms.translate(offset.x, offset.y, offset.z);
		ms.translate(.5f, .5f, .5f);
		ms.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
		ms.translate(0, 2 / 16f, 0);
		ms.scale(1.49f, 1.49f, 1.49f);
		state.item.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
		ms.popPose();
	}

	public static Partial getTrayModel(BlockState blockState) {
		return blockState.is(AllBlocks.PACKAGER.get()) ? AllPartialModels.PACKAGER_TRAY_REGULAR
			: AllPartialModels.PACKAGER_TRAY_DEFRAG;
	}

	public static Partial getHatchModel(PackagerBlockEntity be) {
		return isHatchOpen(be) ? AllPartialModels.PACKAGER_HATCH_OPEN : AllPartialModels.PACKAGER_HATCH_CLOSED;
	}

	public static boolean isHatchOpen(PackagerBlockEntity be) {
		return be.animationTicks > (be.animationInward ? 1 : 5)
			&& be.animationTicks < PackagerBlockEntity.CYCLE - (be.animationInward ? 5 : 1);
	}

}
