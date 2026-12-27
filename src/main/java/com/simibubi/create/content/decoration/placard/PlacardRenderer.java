package com.simibubi.create.content.decoration.placard;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.api.math.AngleHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class PlacardRenderer implements BlockEntityRenderer<PlacardBlockEntity, PlacardRenderer.State> {
	private final ItemModelResolver itemModelResolver;

	public static class State extends BlockEntityRenderState {
		public @Nullable PlacardBlockEntity be;
		public float partialTicks;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PlacardBlockEntity be, State renderState, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		State state = renderState;
		state.be = be;
		state.partialTicks = partialTicks;
	}

	public PlacardRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector buffer, CameraRenderState camera) {
		PlacardBlockEntity be = state.be;
		if (be == null)
			return;
		float partialTicks = state.partialTicks;
		int light = state.lightCoords;
		int overlay = OverlayTexture.NO_OVERLAY;

		ItemStack heldItem = be.getHeldItem();
		if (heldItem.isEmpty())
			return;

		BlockState blockState = be.getBlockState();
		Direction facing = blockState.getValue(PlacardBlock.FACING);
		AttachFace face = blockState.getValue(PlacardBlock.FACE);

		ItemStackRenderState bakedModel = resolveItem(heldItem, ItemDisplayContext.FIXED, null);
		boolean blockItem = bakedModel.usesBlockLight();

		ms.pushPose();
		TransformStack.of(ms)
			.center()
			.rotate((face == AttachFace.CEILING ? Mth.PI : 0) + AngleHelper.rad(180 + AngleHelper.horizontalAngle(facing)),
				Direction.UP)
			.rotate(face == AttachFace.CEILING ? -Mth.PI / 2 : face == AttachFace.FLOOR ? Mth.PI / 2 : 0,
				Direction.EAST)
			.translate(0, 0, 4.5 / 16f)
			.scale(blockItem ? .5f : .375f);

		bakedModel.submit(ms, buffer, light, overlay, 0);
		ms.popPose();
	}

	private ItemStackRenderState resolveItem(ItemStack stack, ItemDisplayContext context, @Nullable Level level) {
		ItemStackRenderState item = new ItemStackRenderState();
		itemModelResolver.updateForTopItem(item, stack, context, level, null, 0);
		return item;
	}

	private void submitItem(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack ms,
		SubmitNodeCollector collector, @Nullable Level level, int seed) {
		ItemStackRenderState item = new ItemStackRenderState();
		itemModelResolver.updateForTopItem(item, stack, context, level, null, seed);
		item.submit(ms, collector, light, overlay, 0);
	}

}
