package com.simibubi.create.content.logistics.tableCloth;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TableClothRenderer extends SmartBlockEntityRenderer<TableClothBlockEntity> {

	public static class State extends SmartBlockEntityRenderer.State {
		final List<Entry> items = new ArrayList<>();
		AllPartialModels.@Nullable Partial priceTag;
		BlockState blockState;
		float rotation;
		float cameraYRot;
	}

	private record Entry(ItemStackRenderState item, int count) {
	}

	public TableClothRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public AABB getRenderBoundingBox(TableClothBlockEntity be) {
		BlockPos pos = be.getBlockPos();
		return new AABB(pos).inflate(1);
	}

	@Override
	public void extractRenderState(TableClothBlockEntity be, SmartBlockEntityRenderer.State smartState,
		float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, smartState, partialTicks, cameraPosition, breakProgress);
		State state = (State) smartState;
		state.blockState = be.getBlockState();
		state.rotation = Mth.DEG_TO_RAD * (180 - be.facing.toYRot());
		state.priceTag = !be.isShop() ? null
			: be.sideOccluded ? AllPartialModels.TABLE_CLOTH_PRICE_TOP : AllPartialModels.TABLE_CLOTH_PRICE_SIDE;

		Vec3 diff = Vec3.atCenterOf(be.getBlockPos())
			.subtract(cameraPosition);
		state.cameraYRot = (float) (Mth.atan2(diff.x, diff.z) + Math.PI);

		state.items.clear();
		for (ItemStack stack : be.getItemsForRender()) {
			ItemStackRenderState item = new ItemStackRenderState();
			itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
			state.items.add(new Entry(item, stack.getCount()));
		}
	}

	@Override
	public void submit(SmartBlockEntityRenderer.State smartState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(smartState, ms, collector, camera);
		State state = (State) smartState;

		if (state.priceTag != null)
			CachedBuffers.partial(state.priceTag, state.blockState)
				.rotateCentered(state.rotation, Direction.UP)
				.light(state.lightCoords)
				.submit(ms, collector);

		ms.pushPose();
		ms.rotateAround(Axis.YP.rotation(state.rotation), .5f, .5f, .5f);
		int size = state.items.size();
		for (int i = 0; i < size; i++) {
			Entry entry = state.items.get(i);
			ms.pushPose();
			ms.translate(0.5f, 3 / 16f, 0.5f);

			if (size > 1) {
				ms.mulPose(Axis.YP.rotationDegrees(i * (360f / size) + 45f));
				ms.translate(0, i % 2 == 0 ? -0.005 : 0, 5 / 16f);
				ms.mulPose(Axis.YP.rotationDegrees(-i * (360f / size) - 45f));
			}

			boolean blockItem = entry.item()
				.usesBlockLight();
			if (!blockItem)
				ms.mulPose(Axis.YP.rotation(-state.rotation + Mth.PI));

			renderItem(ms, collector, state.lightCoords, entry, blockItem, state.cameraYRot);
			ms.popPose();
		}
		ms.popPose();
	}

	private static void renderItem(PoseStack ms, SubmitNodeCollector collector, int light, Entry entry,
		boolean blockItem, float cameraYRot) {
		int count = Mth.log2(Math.max(entry.count(), 1)) / 2;
		boolean renderUpright = !blockItem;

		ms.pushPose();
		if (renderUpright) {
			ms.mulPose(Axis.YP.rotation(cameraYRot));
			ms.translate(0, 3 / 32d, -1 / 16f);
		}

		for (int i = 0; i <= count; i++) {
			ms.pushPose();
			if (blockItem) {
				ms.translate(0, 1 / 16f, 0);
				ms.scale(.755f, .755f, .755f);
			} else
				ms.scale(.5f, .5f, .5f);
			entry.item()
				.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();

			if (!renderUpright)
				ms.translate(0, 1 / 64d, 0);
			else
				ms.translate(0, 0, -1 / 16f);
		}
		ms.popPose();
	}

}
