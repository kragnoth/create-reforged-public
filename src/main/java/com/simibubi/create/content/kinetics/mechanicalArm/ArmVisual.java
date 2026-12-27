package com.simibubi.create.content.kinetics.mechanicalArm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.foundation.render.AnimatedVisual;
import net.createmod.catnip.api.data.Iterate;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ArmVisual extends KineticBlockEntityVisual<ArmBlockEntity> implements AnimatedVisual {

	private final boolean inverted;
	private final TransformedInstance base, lowerBody, upperBody, claw, upperGrip, lowerGrip;
	private boolean hasItem, blockItem;

	public ArmVisual(VisualizationContext context, ArmBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		spin(AllPartialModels.ARM_COG, Direction.UP, Direction.UP);
		inverted = blockState.getValue(ArmBlock.CEILING);
		base = part(AllPartialModels.ARM_BASE);
		lowerBody = part(AllPartialModels.ARM_LOWER_BODY);
		upperBody = part(AllPartialModels.ARM_UPPER_BODY);
		claw = part(AllPartialModels.ARM_CLAW_BASE);
		upperGrip = part(AllPartialModels.ARM_CLAW_GRIP_UPPER);
		lowerGrip = part(AllPartialModels.ARM_CLAW_GRIP_LOWER);
		readItem();
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		boolean goggles = blockEntity.goggles;
		ArmRenderer.Pose pose = ArmRenderer.Pose.of(blockEntity, partialTick);
		if (!changed(pose.base(), pose.lowerArm(), pose.upperArm(), pose.head(), goggles ? 1 : 0))
			return;
		swap(claw, goggles ? AllPartialModels.ARM_CLAW_BASE_GOGGLES : AllPartialModels.ARM_CLAW_BASE);

		PoseStack ms = new PoseStack();
		ms.translate(visualPos.getX() + .5f, visualPos.getY() + .5f, visualPos.getZ() + .5f);
		if (inverted)
			ms.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180));
		ArmRenderer.transformBase(ms, pose.base());
		base.setTransform(ms)
			.setChanged();
		ArmRenderer.transformLowerArm(ms, pose.lowerArm());
		lowerBody.setTransform(ms)
			.setChanged();
		ArmRenderer.transformUpperArm(ms, pose.upperArm());
		upperBody.setTransform(ms)
			.setChanged();
		ArmRenderer.transformHead(ms, pose.head());
		claw.setTransform(ms)
			.rotateZDegrees(inverted && goggles ? 180 : 0)
			.setChanged();
		for (int flip : Iterate.positiveAndNegative) {
			ms.pushPose();
			ArmRenderer.transformClawHalf(ms, hasItem, blockItem, flip);
			(flip > 0 ? lowerGrip : upperGrip).setTransform(ms)
				.setChanged();
			ms.popPose();
		}
	}

	@Override
	public void update(float partialTick) {
		readItem();
		super.update(partialTick);
	}

	private void readItem() {
		ItemStack held = blockEntity.heldItem;
		hasItem = !held.isEmpty();
		blockItem = false;
		if (hasItem && held.getItem() instanceof BlockItem) {
			ItemStackRenderState item = new ItemStackRenderState();
			Minecraft.getInstance()
				.getItemModelResolver()
				.updateForTopItem(item, held, ItemDisplayContext.FIXED, level, null, 0);
			blockItem = item.usesBlockLight();
		}
	}

	@Override
	protected float reach() {
		return 4;
	}

}
