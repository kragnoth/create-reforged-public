package com.simibubi.create.foundation.render;

import com.simibubi.create.AllPartialModels.Partial;

import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.LightShader;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.ModelUtil;
import dev.engine_room.flywheel.lib.model.baked.BlockModelBuilder;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;

public class SpecialModels {
	private static final RendererReloadCache<Key, Model> FLAT = new RendererReloadCache<>(it -> new BlockModelBuilder(
		it.partial.get()).materialFunc((layer, shaded, ao) -> {
			var material = ModelUtil.getMaterial(layer, shaded, ao);
			if (material == null)
				return null;
			return SimpleMaterial.builderOf(material)
				.light(it.light)
				.cardinalLightingMode(shaded ? it.cardinalLightingMode : CardinalLightingMode.OFF)
				.build();
		})
		.build());

	public static Model flatLit(PartialModel partial) {
		return FLAT.get(new Key(partial, LightShaders.FLAT, CardinalLightingMode.ENTITY));
	}

	public static Model smoothLit(PartialModel partial) {
		return FLAT.get(new Key(partial, LightShaders.SMOOTH, CardinalLightingMode.ENTITY));
	}

	public static Model flatChunk(PartialModel partial) {
		return FLAT.get(new Key(partial, LightShaders.FLAT, CardinalLightingMode.CHUNK));
	}

	public static Model chunkDiffuse(PartialModel partial) {
		return FLAT.get(new Key(partial, LightShaders.SMOOTH_WHEN_EMBEDDED, CardinalLightingMode.CHUNK));
	}

	public static Model flatLit(Partial partial) {
		return flatLit(partial.flywheel());
	}

	public static Model smoothLit(Partial partial) {
		return smoothLit(partial.flywheel());
	}

	public static Model flatChunk(Partial partial) {
		return flatChunk(partial.flywheel());
	}

	public static Model chunkDiffuse(Partial partial) {
		return chunkDiffuse(partial.flywheel());
	}

	private record Key(PartialModel partial, LightShader light, CardinalLightingMode cardinalLightingMode) {}
}
