package com.simibubi.create.content.logistics.packagePort.frogport;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class FrogportVisual extends PartsVisual<FrogportBlockEntity> implements AnimatedVisual {
	private final TransformedInstance body;
	private final TransformedInstance head;
	private final TransformedInstance tongue;
	private @Nullable TransformedInstance rig;
	private @Nullable TransformedInstance box;

	private boolean goggles;
	private @Nullable Identifier packageId;

	public FrogportVisual(VisualizationContext context, FrogportBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		body = part(AllPartialModels.FROGPORT_BODY);
		head = part(AllPartialModels.FROGPORT_HEAD);
		tongue = part(AllPartialModels.FROGPORT_TONGUE);
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		if (blockEntity.goggles != goggles) {
			goggles = blockEntity.goggles;
			swap(head, goggles ? AllPartialModels.FROGPORT_HEAD_GOGGLES : AllPartialModels.FROGPORT_HEAD);
			repose();
		}

		FrogportPose pose = FrogportPose.of(blockEntity, partialTick);
		showPackage(pose);

		if (!changed(pose.yaw(), pose.headPitch(), pose.tonguePitch(), pose.tongueLength()))
			return;

		place(body).center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.setChanged();

		place(head).center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.translate(8 / 16f, 10 / 16f, 11 / 16f)
			.rotateXDegrees(pose.headPitch())
			.translateBack(8 / 16f, 10 / 16f, 11 / 16f)
			.setChanged();

		place(tongue).center()
			.rotateYDegrees(pose.yaw())
			.uncenter()
			.translate(8 / 16f, 10 / 16f, 11 / 16f)
			.rotateXDegrees(pose.tonguePitch())
			.scale(1f, 1f, pose.tongueLength() / (7 / 16f))
			.translateBack(8 / 16f, 10 / 16f, 11 / 16f)
			.setChanged();
	}

	private void showPackage(FrogportPose pose) {
		Identifier key = pose.showPackage() && blockEntity.animatedPackage != null
			? BuiltInRegistries.ITEM.getKey(blockEntity.animatedPackage.getItem())
			: null;
		if (key != null && !AllPartialModels.PACKAGES.containsKey(key))
			key = null;

		if (box != null && (key == null || !key.equals(packageId))) {
			remove(box);
			box = null;
		}
		if (rig != null && (key == null || !key.equals(packageId) || !blockEntity.currentlyDepositing)) {
			remove(rig);
			rig = null;
		}
		packageId = key;
		if (key == null)
			return;

		if (box == null) {
			box = part(AllPartialModels.PACKAGES.get(key));
		}
		pose(box, pose);
		if (!blockEntity.currentlyDepositing)
			return;
		if (rig == null) {
			rig = part(AllPartialModels.PACKAGE_RIGGING.get(key));
		}
		pose(rig, pose);
	}

	private void pose(TransformedInstance instance, FrogportPose pose) {
		place(instance).translate(pose.packageOffset())
			.center()
			.scale(pose.packageScale())
			.uncenter()
			.setChanged();
	}

	@Override
	protected float reach() {
		return 8;
	}

}
