package com.simibubi.create.content.processing.burner;

import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.PartsVisual;
import com.simibubi.create.foundation.render.ScrollInstance;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class BlazeBurnerVisual extends PartsVisual<BlazeBurnerBlockEntity> implements AnimatedVisual {

	private HeatLevel heat;
	private boolean burning;
	private @Nullable TransformedInstance hat;
	private @Nullable Partial hatModel;
	private @Nullable TransformedInstance head, goggles, smallRods, largeRods;
	private @Nullable ScrollInstance flame;

	public BlazeBurnerVisual(VisualizationContext context, BlazeBurnerBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		heat = blockEntity.getHeatLevelForRender();
		burning = heat.isAtLeast(HeatLevel.FADING);
		if (heat == HeatLevel.NONE)
			return;
		boolean seething = heat == HeatLevel.SEETHING;
		head = glowing(BlazeBurnerRenderer.getBlazeModel(heat, false));
		if (burning) {
			smallRods = glowing(seething ? AllPartialModels.BLAZE_BURNER_SUPER_RODS : AllPartialModels.BLAZE_BURNER_RODS);
			largeRods =
				glowing(seething ? AllPartialModels.BLAZE_BURNER_SUPER_RODS_2 : AllPartialModels.BLAZE_BURNER_RODS_2);
		}
		animate(partialTick);
	}

	@Override
	public void animate(float partialTick) {
		if (head == null)
			return;
refreshHeat();
		float lowered = blockEntity.headAnimation.getValue(partialTick) * .175f;
		boolean blockAbove = lowered > 0.125f;
		float time = AnimationTickHolder.getRenderTime(level) + (blockEntity.hashCode() % 13) * 16f;
		float turn = AngleHelper.rad(blockEntity.headAngle.getValue(partialTick));
		float headY = bob(time, 0) - lowered * .75f;

		Partial model = BlazeBurnerRenderer.getBlazeModel(heat, blockAbove);
		swap(head, model);
		place(head).translate(0, headY, 0)
			.rotateYCentered(turn)
			.setChanged();

		if (blockEntity.goggles && goggles == null)
			goggles = glowing(model == AllPartialModels.BLAZE_INERT ? AllPartialModels.BLAZE_GOGGLES_SMALL
				: AllPartialModels.BLAZE_GOGGLES);
		if (!blockEntity.goggles && goggles != null) {
			remove(goggles);
			goggles = null;
		}
		if (goggles != null)
			place(goggles).translate(0, headY + 8 / 16f, 0)
				.rotateYCentered(turn)
				.setChanged();

hat(model, headY, turn);

		
		if (smallRods != null && largeRods != null) {
			place(smallRods).translate(0, bob(time, Mth.PI) + lowered + .125f, 0)
				.setChanged();
			place(largeRods).translate(0, bob(time, Mth.HALF_PI) + lowered - 3 / 16f, 0)
				.setChanged();
		}
		flame(burning && blockAbove, turn);
	}

	private void refreshHeat() {
		HeatLevel now = blockEntity.getHeatLevelForRender();
		if (now == heat)
			return;
		heat = now;
		burning = heat.isAtLeast(HeatLevel.FADING);
		if (burning && smallRods == null) {
			smallRods = glowing(AllPartialModels.BLAZE_BURNER_RODS);
			largeRods = glowing(AllPartialModels.BLAZE_BURNER_RODS_2);
		} else if (!burning && smallRods != null && largeRods != null) {
			remove(smallRods);
			remove(largeRods);
			smallRods = largeRods = null;
		}
	}

	private void hat(Partial blazeModel, float headY, float turn) {
		Partial wanted = blockEntity.stockKeeper ? AllPartialModels.LOGISTICS_HAT
			: blockEntity.hat ? AllPartialModels.TRAIN_HAT : null;
		if (hat != null && wanted != hatModel) {
			remove(hat);
			hat = null;
		}
		hatModel = wanted;
		if (wanted == null)
			return;
		if (hat == null)
			hat = glowing(wanted);
		place(hat).translate(0, headY, 0);
		if (blazeModel == AllPartialModels.BLAZE_INERT)
			hat.translateY(0.5f)
				.center()
				.scale(0.75f)
				.uncenter();
		else
			hat.translateY(0.75f);
		hat.rotateYCentered(turn + Mth.PI)
			.translate(0.5f, 0, 0.5f)
			.setChanged();
	}

	
	private TransformedInstance glowing(Partial partial) {
		TransformedInstance part = add(InstanceTypes.TRANSFORMED, Models.partial(partial.flywheel()), null);
		part.light(LightCoordsUtil.FULL_BRIGHT);
		return part;
	}

	private float bob(float time, float phase) {
		return Mth.sin((time / 16f + phase) % Mth.TWO_PI) / (burning ? 64 : 16);
	}

	private void flame(boolean shown, float turn) {
		if (!shown) {
			if (flame != null)
				remove(flame);
			flame = null;
			return;
		}
		if (flame == null) {
			float speed = 1 / 32f + 1 / 64f * heat.ordinal();
			flame = add(AllInstanceTypes.SCROLLING, Models.partial(AllPartialModels.BLAZE_BURNER_FLAME.flywheel()), null);
			flame.position(getVisualPosition())
				.setSpriteShift(heat == HeatLevel.SEETHING ? AllSpriteShifts.SUPER_BURNER_FLAME : AllSpriteShifts.BURNER_FLAME)
				.speed(speed / 2, speed)
				.light(LightCoordsUtil.FULL_BRIGHT);
		}
		flame.rotation(new Quaternionf().rotationY(turn))
			.setChanged();
	}

	@Override
	protected float reach() {
		return 1.5f;
	}

}
