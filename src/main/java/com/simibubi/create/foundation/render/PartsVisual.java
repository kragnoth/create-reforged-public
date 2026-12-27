package com.simibubi.create.foundation.render;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.joml.FrustumIntersection;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.math.AngleHelper;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.ColoredLitOverlayInstance;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class PartsVisual<T extends BlockEntity> extends AbstractBlockEntityVisual<T> {

	private record Part(ColoredLitOverlayInstance instance, @Nullable BlockPos lightPos) {
	}

	private final List<Part> parts = new CopyOnWriteArrayList<>();
	private volatile float @Nullable [] posed;

	protected PartsVisual(VisualizationContext context, T blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
	}

	protected <I extends ColoredLitOverlayInstance> I add(InstanceType<I> type, Model model,
		@Nullable BlockPos lightPos) {
		I instance = instancerProvider().instancer(type, model)
			.createInstance();
		if (lightPos != null)
			instance.light(LevelRenderer.getLightCoords(level, lightPos));
		parts.add(new Part(instance, lightPos));
		return instance;
	}

	protected TransformedInstance part(Partial partial) {
		return add(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()), pos);
	}

	protected TransformedInstance part(PartialModel model) {
		return add(InstanceTypes.TRANSFORMED, Models.partial(model), pos);
	}

	protected void swap(TransformedInstance instance, Partial partial) {
		instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()))
			.stealInstance(instance);
	}

	protected void remove(ColoredLitOverlayInstance instance) {
		parts.removeIf(part -> part.instance == instance);
		instance.delete();
	}

	protected TransformedInstance place(TransformedInstance instance) {
		return instance.setIdentityTransform()
			.translate(getVisualPosition());
	}

	protected static TransformedInstance face(TransformedInstance instance, Direction facing) {
		return instance.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(AngleHelper.verticalAngle(facing))
			.uncenter();
	}

	protected boolean changed(float... values) {
		if (Arrays.equals(values, posed))
			return false;
		posed = values;
		return true;
	}

	protected void repose() {
		posed = null;
	}

	protected float reach() {
		return 1;
	}

	@Override
	public boolean isVisible(FrustumIntersection frustum) {
		return frustum.testSphere(visualPos.getX() + .5f, visualPos.getY() + .5f, visualPos.getZ() + .5f, reach());
	}

	@Override
	public void update(float partialTick) {
		repose();
		if (this instanceof AnimatedVisual animated)
			animated.animate(partialTick);
	}

	@Override
	public void updateLight(float partialTick) {
		for (Part part : parts)
			if (part.lightPos != null)
				relight(part.lightPos, part.instance);
	}

	@Override
	protected void _delete() {
		for (Part part : parts)
			part.instance.delete();
		parts.clear();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		for (Part part : parts)
			consumer.accept(part.instance);
	}

}
