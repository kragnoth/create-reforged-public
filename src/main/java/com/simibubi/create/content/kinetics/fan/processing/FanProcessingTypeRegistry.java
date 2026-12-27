package com.simibubi.create.content.kinetics.fan.processing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;

public class FanProcessingTypeRegistry {
	private static List<FanProcessingType> sortedTypes;

	public static List<FanProcessingType> getSortedTypes() {
		if (sortedTypes == null)
			init();
		return sortedTypes;
	}

	public static void init() {
		List<FanProcessingType> types = new ArrayList<>();
		CreateBuiltInRegistries.FAN_PROCESSING_TYPE.forEach(types::add);
		types.sort((t1, t2) -> t2.getPriority() - t1.getPriority());
		sortedTypes = Collections.unmodifiableList(types);
	}
}
