package com.simibubi.create.content.kinetics.waterwheel;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer.ModelKey;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.BlockModelBuilder;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class WaterWheelVisual<T extends WaterWheelBlockEntity> extends KineticBlockEntityVisual<T> {

	private static final RendererReloadCache<ModelKey, Model> MODEL_CACHE = new RendererReloadCache<>(
		key -> new BlockModelBuilder(new SingleVariant(WaterWheelRenderer.generateModel(key))).build());

	protected final boolean large;
	protected final RotatingInstance rotatingModel;
	protected BlockState lastMaterial;

	public WaterWheelVisual(VisualizationContext context, T blockEntity, boolean large, float partialTick) {
		super(context, blockEntity, partialTick);
		this.large = large;
		lastMaterial = blockEntity.material;
		rotatingModel =
			spin(model(), Direction.UP, Direction.UP, pos, part -> part.setup(blockEntity));
	}

	public static <T extends WaterWheelBlockEntity> WaterWheelVisual<T> standard(VisualizationContext context,
		T blockEntity, float partialTick) {
		return new WaterWheelVisual<>(context, blockEntity, false, partialTick);
	}

	public static <T extends WaterWheelBlockEntity> WaterWheelVisual<T> large(VisualizationContext context,
		T blockEntity, float partialTick) {
		return new WaterWheelVisual<>(context, blockEntity, true, partialTick);
	}

	private Model model() {
		return MODEL_CACHE.get(new ModelKey(large, blockState, lastMaterial));
	}

	@Override
	public void update(float partialTick) {
		if (lastMaterial != blockEntity.material) {
			lastMaterial = blockEntity.material;
			instancerProvider().instancer(AllInstanceTypes.ROTATING, model())
				.stealInstance(rotatingModel);
		}
		super.update(partialTick);
	}

}
