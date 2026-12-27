package com.simibubi.create.content.trains.entity;

import org.apache.commons.lang3.tuple.MutablePair;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import com.simibubi.create.content.trains.bogey.BogeyVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class CarriageContraptionVisual extends ContraptionVisual<CarriageContraptionEntity> {
	public static final int MAX_NUM_BOGEYS = 2;

	private final PoseStack poseStack = new PoseStack();

	private int numBogeys;
	private final CarriageBogey[] bogeys = new CarriageBogey[MAX_NUM_BOGEYS];
	private final BogeyVisual[] visuals = new BogeyVisual[MAX_NUM_BOGEYS];
	private final int[] bogeyPos = new int[MAX_NUM_BOGEYS];

	public CarriageContraptionVisual(VisualizationContext context, CarriageContraptionEntity entity, float partialTick) {
		super(context, entity, partialTick);
		this.lightPaddingBlocks = DEFAULT_LIGHT_PADDING + 1;
		animate(partialTick);
	}

	@Override
	protected void beginFrame(DynamicVisual.Context ctx) {
		super.beginFrame(ctx);
		animate(ctx.partialTick());
	}

	@Override
	protected void setupActor(MutablePair<StructureBlockInfo, MovementContext> actor, VirtualRenderWorld renderLevel) {
		if (entity.getContraption() instanceof CarriageContraption cc && cc.isHiddenInPortal(actor.left.pos()))
			return;
		super.setupActor(actor, renderLevel);
	}

	private boolean checkCarriage(float pt) {
		if (numBogeys > 0)
			return true;

		Carriage carriage = entity.getCarriage();
		if (!entity.validForRender || carriage == null || !(entity.getContraption() instanceof CarriageContraption cc))
			return false;

		for (CarriageBogey bogey : carriage.bogeys) {
			if (bogey == null)
				continue;
			BogeyVisual visual = bogey.getStyle()
				.createVisual(bogey.getSize(), visualizationContext, pt, true);
			if (visual == null)
				continue;
			visuals[numBogeys] = visual;
			bogeys[numBogeys] = bogey;
			bogeyPos[numBogeys] = bogey.isLeading ? 0
				: carriage.bogeySpacing * cc.getAssemblyDirection()
					.getCounterClockWise()
					.getAxisDirection()
					.getStep();
			numBogeys++;
		}
		return numBogeys > 0;
	}

	private void animate(float partialTick) {
		if (!checkCarriage(partialTick))
			return;
		if (!(entity.getContraption() instanceof CarriageContraption contraption))
			return;

		Carriage carriage = entity.getCarriage();
		if (carriage == null)
			return;
		float viewYRot = entity.getViewYRot(partialTick);
		float viewXRot = entity.getViewXRot(partialTick);
		int bogeySpacing = carriage.bogeySpacing;

		poseStack.pushPose();
		Vector3f visualPosition = getVisualPosition(partialTick);
		TransformStack.of(poseStack)
			.translate(visualPosition);

		for (int i = 0; i < numBogeys; i++) {
			if (contraption.isHiddenInPortal(bogeyPos[i])) {
				visuals[i].hide();
				continue;
			}

			poseStack.pushPose();
			CarriageBogey bogey = bogeys[i];
			CarriageContraptionEntityRenderer.translateBogey(poseStack, bogey, bogeySpacing, viewYRot, viewXRot,
				partialTick);
			poseStack.translate(0, -1.5 - 1 / 128f, 0);

			CompoundTag bogeyData = bogey.bogeyData;
			if (bogeyData == null)
				bogeyData = new CompoundTag();
			visuals[i].update(bogeyData, bogey.wheelAngle.getValue(partialTick), poseStack);
			visuals[i].updateLight(
				CarriageContraptionEntityRenderer.getBogeyLightCoords(entity, bogey, partialTick));
			poseStack.popPose();
		}

		poseStack.popPose();
	}

	public static boolean drawsBogey(CarriageBogey bogey) {
		return bogey.getStyle()
			.hasVisual(bogey.getSize());
	}

	@Override
	protected void _delete() {
		super._delete();
		for (BogeyVisual visual : visuals)
			if (visual != null)
				visual.delete();
	}
}
