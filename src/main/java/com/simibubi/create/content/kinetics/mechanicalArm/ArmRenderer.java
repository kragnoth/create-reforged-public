package com.simibubi.create.content.kinetics.mechanicalArm;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity.Phase;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

public class ArmRenderer extends KineticBlockEntityRenderer<ArmBlockEntity> {

	private final ItemModelResolver itemModelResolver;

	public ArmRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.itemModelResolver();
	}

	public static class ArmRenderState extends KineticRenderState {
		public float baseAngle, lowerArmAngle, upperArmAngle, headAngle;
		public boolean inverted;
		public boolean goggles;

		public @Nullable BlockStateModelPart base, lowerBody, upperBody, claw, upperClawGrip, lowerClawGrip;

		public final ItemStackRenderState item = new ItemStackRenderState();
		public boolean hasItem;
		public boolean isBlockItem;
	}

	record Pose(float base, float lowerArm, float upperArm, float head) {
		static Pose of(ArmBlockEntity be, float pt) {
			if (be.phase != Phase.DANCING || be.getSpeed() == 0)
				return new Pose(be.baseAngle.getValue(pt), be.lowerArmAngle.getValue(pt) - 135,
					be.upperArmAngle.getValue(pt) - 90, be.headAngle.getValue(pt));
			float renderTick = getRenderTime(be.getLevel(), pt) + (be.hashCode() % 64);
			float lowerArm = Mth.lerp((Mth.sin(renderTick / 4) + 1) / 2, -45, 15);
			return new Pose((renderTick * 10) % 360, lowerArm, Mth.lerp((Mth.sin(renderTick / 8) + 1) / 4, -45, 95),
				-lowerArm);
		}
	}

	@Override
	public KineticRenderState createRenderState() {
		return new ArmRenderState();
	}

	@Override
	public AABB getRenderBoundingBox(ArmBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(3);
	}

	@Override
	protected void extractModel(ArmBlockEntity be, KineticRenderState kineticState) {
		super.extractModel(be, kineticState);
		ArmRenderState state = (ArmRenderState) kineticState;
		state.renderBlockModel = false;
		state.orientedPart = AllPartialModels.ARM_COG.get();

		float pt = state.partialTicks;
		state.inverted = be.getBlockState()
			.getValue(ArmBlock.CEILING);
		state.goggles = be.goggles;

		Pose pose = Pose.of(be, pt);
		state.baseAngle = pose.base;
		state.lowerArmAngle = pose.lowerArm;
		state.upperArmAngle = pose.upperArm;
		state.headAngle = pose.head;

		state.base = AllPartialModels.ARM_BASE.get();
		state.lowerBody = AllPartialModels.ARM_LOWER_BODY.get();
		state.upperBody = AllPartialModels.ARM_UPPER_BODY.get();
		state.claw = (state.goggles ? AllPartialModels.ARM_CLAW_BASE_GOGGLES : AllPartialModels.ARM_CLAW_BASE).get();
		state.upperClawGrip = AllPartialModels.ARM_CLAW_GRIP_UPPER.get();
		state.lowerClawGrip = AllPartialModels.ARM_CLAW_GRIP_LOWER.get();

		if (state.visualized)
			state.base = state.lowerBody = state.upperBody = state.claw = state.upperClawGrip = state.lowerClawGrip = null;

		state.hasItem = !be.heldItem.isEmpty();
		if (state.hasItem) {
			itemModelResolver.updateForTopItem(state.item, be.heldItem, ItemDisplayContext.FIXED, be.getLevel(), null,
				0);
			state.isBlockItem = be.heldItem.getItem() instanceof BlockItem && state.item.usesBlockLight();
		} else {
			state.item.clear();
			state.isBlockItem = false;
		}
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, ms, collector, camera);
		ArmRenderState state = (ArmRenderState) kineticState;
		int light = state.lightCoords;
		boolean invertedClaw = state.inverted && state.goggles;

		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		if (state.inverted)
			ms.mulPose(Axis.XP.rotationDegrees(180));

		transformBase(ms, state.baseAngle);
		submitIfPresent(ms, collector, state.base, light);

		transformLowerArm(ms, state.lowerArmAngle);
		submitIfPresent(ms, collector, state.lowerBody, light);

		transformUpperArm(ms, state.upperArmAngle);
		submitIfPresent(ms, collector, state.upperBody, light);

		transformHead(ms, state.headAngle);

		if (invertedClaw)
			ms.mulPose(Axis.ZP.rotationDegrees(180));
		submitIfPresent(ms, collector, state.claw, light);
		if (invertedClaw)
			ms.mulPose(Axis.ZP.rotationDegrees(180));

		for (int flip : Iterate.positiveAndNegative) {
			ms.pushPose();
			transformClawHalf(ms, state.hasItem, state.isBlockItem, flip);
			submitIfPresent(ms, collector, flip > 0 ? state.lowerClawGrip : state.upperClawGrip, light);
			ms.popPose();
		}

		if (state.hasItem) {
			ms.pushPose();
			float itemScale = state.isBlockItem ? .5f : .625f;
			ms.mulPose(Axis.XP.rotationDegrees(90));
			ms.translate(0, state.isBlockItem ? -9 / 16f : -10 / 16f, 0);
			ms.scale(itemScale, itemScale, itemScale);
			state.item.submit(ms, collector, light, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();
		}

		ms.popPose();
	}

	private static void submitIfPresent(PoseStack ms, SubmitNodeCollector collector, @Nullable BlockStateModelPart part,
		int light) {
		if (part != null)
			submitPart(ms, collector, part, light);
	}

	public static void transformClawHalf(PoseStack ms, boolean hasItem, boolean isBlockItem, int flip) {
		ms.translate(0, -flip * (hasItem ? isBlockItem ? 3 / 16f : 5 / 64f : 1 / 16f), -6 / 16d);
	}

	public static void transformHead(PoseStack ms, float headAngle) {
		ms.translate(0, 0, -15 / 16d);
		ms.mulPose(Axis.XP.rotationDegrees(headAngle - 45f));
	}

	public static void transformUpperArm(PoseStack ms, float upperArmAngle) {
		ms.translate(0, 0, -14 / 16d);
		ms.mulPose(Axis.XP.rotationDegrees(upperArmAngle - 90));
	}

	public static void transformLowerArm(PoseStack ms, float lowerArmAngle) {
		ms.translate(0, 2 / 16d, 0);
		ms.mulPose(Axis.XP.rotationDegrees(lowerArmAngle + 135));
	}

	public static void transformBase(PoseStack ms, float baseAngle) {
		ms.translate(0, 4 / 16d, 0);
		ms.mulPose(Axis.YP.rotationDegrees(baseAngle));
	}

}
