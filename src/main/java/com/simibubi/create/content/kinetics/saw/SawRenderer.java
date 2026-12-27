package com.simibubi.create.content.kinetics.saw;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SawRenderer implements BlockEntityRenderer<SawBlockEntity, SawRenderer.State> {

	private final ItemModelResolver itemModelResolver;

	public SawRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	public static class State extends BlockEntityRenderState {
		public int tint = -1;
		public boolean visualized;
		public @Nullable BlockState blockState;
		public float speed;
		public float angle;
		public Direction.Axis axis = Direction.Axis.Y;
		public final List<ItemStackRenderState> items = new ArrayList<>();
		public final List<Integer> itemSlots = new ArrayList<>();
		public final List<Boolean> boxes = new ArrayList<>();
		public int outputs;
		public float offset;
		public boolean alongZ;
		public final FilteringRenderer.Slots filter = new FilteringRenderer.Slots();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public AABB getRenderBoundingBox(SawBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(.125f);
	}

	@Override
	public void extractRenderState(SawBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.visualized = KineticBlockEntityRenderer.hasVisual(be);
		BlockState blockState = be.getBlockState();
		state.blockState = blockState;
		state.speed = be.getSpeed();
		state.tint = be.effects.tint();
		state.axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
		state.angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), state.axis, partialTicks);
		state.filter.extract(be, itemModelResolver, cameraPosition);
		extractItems(be, state, partialTicks);
	}

	private void extractItems(SawBlockEntity be, State state, float partialTicks) {
		state.items.clear();
		state.itemSlots.clear();
		state.boxes.clear();
		state.outputs = 0;
		if (be.getBlockState()
			.getValue(SawBlock.FACING) != Direction.UP)
			return;
		if (be.inventory.isEmpty())
			return;

		boolean alongZ = !be.getBlockState()
			.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);

		float duration = be.inventory.recipeDuration;
		boolean moving = duration != 0;
		float offset = moving ? (float) (be.inventory.remainingTime) / duration : 0;
		float processingSpeed = Mth.clamp(Math.abs(be.getSpeed()) / 32, 1, 128);
		if (moving) {
			offset = Mth.clamp(offset + ((-partialTicks + .5f) * processingSpeed) / duration, 0.125f, 1f);
			if (!be.inventory.appliedRecipe)
				offset += 1;
			offset /= 2;
		}

		if (be.getSpeed() == 0)
			offset = .5f;
		if (be.getSpeed() < 0 ^ alongZ)
			offset = 1 - offset;

		int outputs = 0;
		for (int i = 1; i < be.inventory.size(); i++)
			if (!be.inventory.getStack(i)
				.isEmpty())
				outputs++;

		for (int i = 0; i < be.inventory.size(); i++) {
			ItemStack stack = be.inventory.getStack(i);
			if (stack.isEmpty())
				continue;
			ItemStackRenderState item = new ItemStackRenderState();
			itemModelResolver.updateForTopItem(item, stack, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
			state.items.add(item);
			state.itemSlots.add(i);
			state.boxes.add(PackageItem.isPackage(stack));
		}

		state.outputs = outputs;
		state.offset = offset;
		state.alongZ = alongZ;
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		BlockState blockState = state.blockState;
		if (blockState == null)
			return;
		int light = state.lightCoords;
		if (!state.visualized)
			renderBlade(state, blockState, ms, collector, light);
		renderItems(state, ms, collector, light);
		state.filter.submit(ms, collector, light);
		if (!state.visualized)
			renderShaft(state, blockState, ms, collector, light);
	}

	static Partial bladeModel(BlockState blockState, float speed) {
		if (SawBlock.isHorizontal(blockState))
			return speed > 0 ? AllPartialModels.SAW_BLADE_HORIZONTAL_ACTIVE
				: speed < 0 ? AllPartialModels.SAW_BLADE_HORIZONTAL_REVERSED
					: AllPartialModels.SAW_BLADE_HORIZONTAL_INACTIVE;
		return speed > 0 ? AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE
			: speed < 0 ? AllPartialModels.SAW_BLADE_VERTICAL_REVERSED : AllPartialModels.SAW_BLADE_VERTICAL_INACTIVE;
	}

	protected void renderBlade(State state, BlockState blockState, PoseStack ms, SubmitNodeCollector collector,
		int light) {
		Partial partial = bladeModel(blockState, state.speed);
		boolean rotate =
			!SawBlock.isHorizontal(blockState) && blockState.getValue(SawBlock.AXIS_ALONG_FIRST_COORDINATE);

		SuperByteBuffer superBuffer =
			CachedBuffers.partialFacing(partial, blockState, blockState.getValue(SawBlock.FACING));
		if (rotate) {
			superBuffer.rotateCentered(AngleHelper.rad(90), Direction.UP);
		}
		superBuffer.color(0xFFFFFF)
			.light(light)
			.submit(ms, collector);
	}

	protected void renderShaft(State state, BlockState blockState, PoseStack ms, SubmitNodeCollector collector,
		int light) {
		SuperByteBuffer shaft;
		if (blockState.getValue(SawBlock.FACING)
			.getAxis()
			.isHorizontal())
			shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, blockState,
				blockState.getValue(SawBlock.FACING)
					.getOpposite());
		else
			shaft = CachedBuffers.block(AllBlocks.SHAFT.get()
				.defaultBlockState()
				.setValue(ShaftBlock.AXIS, state.axis));
		shaft.rotateCentered(state.angle, state.axis)
			.light(light)
			.color(state.tint)
			.submit(ms, collector);
	}

	protected void renderItems(State state, PoseStack ms, SubmitNodeCollector collector, int light) {
		if (state.items.isEmpty())
			return;
		int outputs = state.outputs;

		ms.pushPose();
		if (state.alongZ)
			ms.mulPose(Axis.YP.rotationDegrees(90));
		ms.translate(outputs <= 1 ? .5 : .25, 0, state.offset);
		ms.translate(state.alongZ ? -1 : 0, 0, 0);

		int renderedI = 0;
		for (int index = 0; index < state.items.size(); index++) {
			ItemStackRenderState item = state.items.get(index);
			int i = state.itemSlots.get(index);
			boolean blockItem = item.usesBlockLight();

			ms.pushPose();
			ms.translate(0, blockItem ? .925f : 13f / 16f, 0);

			if (i > 0 && outputs > 1) {
				ms.translate((0.5 / (outputs - 1)) * renderedI, 0, 0);
				nudge(ms, i * 133);
			}

			if (state.boxes.get(index)) {
				ms.translate(0, 4 / 16f, 0);
				ms.scale(1.5f, 1.5f, 1.5f);
			} else {
				ms.scale(.5f, .5f, .5f);
				ms.mulPose(Axis.XP.rotationDegrees(90));
			}

			item.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
			renderedI++;

			ms.popPose();
		}

		ms.popPose();
	}

	private static void nudge(PoseStack ms, int id) {
		long randomBits = (long) id * 31L * 493286711L;
		randomBits = randomBits * randomBits * 4392167121L + randomBits * 98761L;
		float xNudge = (((float) (randomBits >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
		float yNudge = (((float) (randomBits >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
		float zNudge = (((float) (randomBits >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
		ms.translate(xNudge, yNudge, zNudge);
	}

}
