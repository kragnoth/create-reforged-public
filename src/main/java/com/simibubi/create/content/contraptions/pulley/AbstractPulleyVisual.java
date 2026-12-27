package com.simibubi.create.content.contraptions.pulley;

import dev.engine_room.flywheel.api.visual.SectionTrackedVisual.SectionCollector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.joml.FrustumIntersection;
import org.joml.Quaternionf;

import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.contraptions.pulley.AbstractPulleyRenderer.Part;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.AnimatedVisual;
import com.simibubi.create.foundation.render.ScrollInstance;
import com.simibubi.create.infrastructure.config.AllConfigs;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;

public abstract class AbstractPulleyVisual<T extends KineticBlockEntity> extends KineticBlockEntityVisual<T>
	implements AnimatedVisual {

	private final ScrollInstance coil;
	private final Map<Part, List<ScrollInstance>> hanging = new EnumMap<>(Part.class);

	protected AbstractPulleyVisual(VisualizationContext context, T blockEntity, float partialTick, Partial coilModel,
		Direction coilFacing) {
		super(context, blockEntity, partialTick);
		shaft();
		coil = add(AllInstanceTypes.SCROLLING, Models.partial(coilModel.flywheel()), pos);
		coil.position(getVisualPosition())
			.rotation(new Quaternionf().rotationY(AngleHelper.rad(AngleHelper.horizontalAngle(coilFacing)))
				.rotateX(AngleHelper.rad(AngleHelper.verticalAngle(coilFacing))));
	}

	protected abstract float getOffset(float partialTick);

	protected abstract boolean isRunning();

	protected abstract SpriteShiftEntry getCoilShift();

	protected float coilSpeed() {
		return .5f;
	}

	protected abstract Model model(Part part);

	protected void hangAll(float offset, boolean running) {
		AbstractPulleyRenderer.forEachSegment(offset, running, (part, y) -> hang(part, y));
	}

	protected void dress(ScrollInstance part, Part kind, float offset) {}

	protected final void hang(Part part, float y) {
		List<ScrollInstance> pool = hanging.computeIfAbsent(part, p -> new ArrayList<>());
		int index = used[part.ordinal()]++;
		if (index == pool.size())
			pool.add(add(AllInstanceTypes.SCROLLING, model(part), null));
		ScrollInstance instance = pool.get(index);
		instance.position(getVisualPosition())
			.shift(0, -y, 0);
		dress(instance, part, offset);
		instance.light(LevelRenderer.getLightCoords(level, pos.below((int) y)));
		instance.setChanged();
	}

	private final int[] used = new int[Part.values().length];
	private float offset;

	@Override
	public void animate(float partialTick) {
		offset = getOffset(partialTick);
		boolean running = isRunning();
		if (!changed(offset, running ? 1 : 0))
			return;
		if (offset == 0)
			coil.originalSprite();
		else
			coil.setSpriteShift(getCoilShift())
				.offset(0, -(offset * coilSpeed() + 3 / 16f) * 2);
		coil.setChanged();

		Arrays.fill(used, 0);
		hangAll(offset, running);
		hanging.forEach((part, pool) -> {
			while (pool.size() > used[part.ordinal()])
				remove(pool.removeLast());
		});
	}

	@Override
	public boolean isVisible(FrustumIntersection frustum) {
		return true;
	}

	@Override
	public void setSectionCollector(SectionCollector sectionCollector) {
		lightSections = sectionCollector;
		LongSet sections = new LongOpenHashSet();
		for (int y = 0; y <= AllConfigs.maxRopeLength() + 16; y += 16)
			sections.add(SectionPos.asLong(pos.below(y)));
		sectionCollector.sections(sections);
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		repose();
	}

}
