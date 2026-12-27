package com.simibubi.create.content.trains.entity;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import dev.engine_room.flywheel.lib.transform.TransformStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public class CarriageContraptionEntityRenderer extends ContraptionEntityRenderer<CarriageContraptionEntity> {

	public CarriageContraptionEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public boolean shouldRender(CarriageContraptionEntity entity, Frustum clippingHelper, double cameraX,
		double cameraY, double cameraZ) {
		Carriage carriage = entity.getCarriage();
		if (carriage != null)
			for (CarriageBogey bogey : carriage.bogeys)
				if (bogey != null)
					bogey.couplingAnchors.replace(v -> null);
		return super.shouldRender(entity, clippingHelper, cameraX, cameraY, cameraZ);
	}

	public record BogeyDraw(CarriageBogey bogey, BogeyStyle style, BogeySizes.BogeySize size,
		@Nullable CompoundTag data, float wheelAngle, int light, Matrix4f pose) {}

	public static class CarriageState extends ContraptionEntityRenderer.State {
		public final List<BogeyDraw> bogeys = new ArrayList<>();
		public boolean skip;
	}

	@Override
	public State createRenderState() {
		return new CarriageState();
	}

	@Override
	public void extractRenderState(CarriageContraptionEntity entity, State state, float partialTicks) {
		CarriageState cs = (CarriageState) state;
		cs.bogeys.clear();
		cs.entityType = entity.getType();
		cs.skip = !entity.validForRender || entity.firstPositionUpdate;
		if (cs.skip)
			return;

		super.extractRenderState(entity, state, partialTicks);

		Carriage carriage = entity.getCarriage();
		if (carriage == null)
			return;

		Vec3 position = entity.getPosition(partialTicks);

		float viewYRot = entity.getViewYRot(partialTicks);
		float viewXRot = entity.getViewXRot(partialTicks);
		int bogeySpacing = carriage.bogeySpacing;

		carriage.bogeys.forEach(bogey -> {
			if (bogey == null)
				return;

			BlockPos bogeyPos = bogey.isLeading ? BlockPos.ZERO
				: BlockPos.ZERO.relative(entity.getInitialOrientation()
					.getCounterClockWise(), bogeySpacing);

			boolean drawnByVisual = com.simibubi.create.content.contraptions.render.ContraptionVisual.isVisualized(entity)
				&& CarriageContraptionVisual.drawsBogey(bogey);
			if (!entity.getContraption()
				.isHiddenInPortal(bogeyPos) && !drawnByVisual) {
				PoseStack ms = new PoseStack();
				translateBogey(ms, bogey, bogeySpacing, viewYRot, viewXRot, partialTicks);
				int light = getBogeyLightCoords(entity, bogey, partialTicks);
				cs.bogeys.add(new BogeyDraw(bogey, bogey.getStyle(), bogey.getSize(), bogey.bogeyData,
					bogey.wheelAngle.getValue(partialTicks), light, new Matrix4f(ms.last()
						.pose())));
			}

			bogey.updateCouplingAnchor(position, viewXRot, viewYRot, bogeySpacing, partialTicks, bogey.isLeading);
			if (!carriage.isOnTwoBogeys())
				bogey.updateCouplingAnchor(position, viewXRot, viewYRot, bogeySpacing, partialTicks, !bogey.isLeading);
		});
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		CarriageState cs = (CarriageState) state;
		if (cs.skip)
			return;
		super.submit(state, ms, collector, camera);
		for (BogeyDraw draw : cs.bogeys) {
			ms.pushPose();
			ms.mulPose(draw.pose());
			draw.style()
				.render(draw.size(), state.partialTick, ms, collector, draw.light(), OverlayTexture.NO_OVERLAY,
					draw.wheelAngle(), draw.data(), true);
			ms.popPose();
		}
	}

	public static void translateBogey(PoseStack ms, CarriageBogey bogey, int bogeySpacing, float viewYRot,
		float viewXRot, float partialTicks) {
		boolean selfUpsideDown = bogey.isUpsideDown();
		boolean leadingUpsideDown = bogey.carriage.leadingBogey().isUpsideDown();
		TransformStack.of(ms)
			.rotateYDegrees(viewYRot + 90)
			.rotateXDegrees(-viewXRot)
			.rotateYDegrees(180)
			.translate(0, 0, bogey.isLeading ? 0 : -bogeySpacing)
			.rotateYDegrees(-180)
			.rotateXDegrees(viewXRot)
			.rotateYDegrees(-viewYRot - 90)
			.rotateYDegrees(bogey.yaw.getValue(partialTicks))
			.rotateXDegrees(bogey.pitch.getValue(partialTicks))
			.translate(0, .5f, 0)
			.rotateZDegrees(selfUpsideDown ? 180 : 0)
			.translateY(selfUpsideDown != leadingUpsideDown ? 2 : 0);
	}

	public static int getBogeyLightCoords(CarriageContraptionEntity entity, CarriageBogey bogey, float partialTicks) {
		var anchorPosition = bogey.getAnchorPosition();

		var lightPos = BlockPos.containing(anchorPosition == null ? entity.getLightProbePosition(partialTicks) : anchorPosition);

		return LevelRenderer.getLightCoords(entity.level(), lightPos);
	}

}
