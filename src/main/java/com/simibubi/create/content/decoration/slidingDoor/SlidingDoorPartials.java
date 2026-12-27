package com.simibubi.create.content.decoration.slidingDoor;

import java.util.HashMap;
import java.util.Map;

import com.simibubi.create.Create;
import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.data.Couple;

import net.minecraft.resources.Identifier;

public final class SlidingDoorPartials {

	public static final Map<Identifier, Couple<Partial>> FOLDING_DOORS = new HashMap<>();

	static {
		putFoldingDoor("andesite_door");
		putFoldingDoor("copper_door");
	}

	private static void putFoldingDoor(String path) {
		FOLDING_DOORS.put(Create.asResource(path), Couple.create(
			Partial.of(Create.asResource("block/" + path + "/fold_left")),
			Partial.of(Create.asResource("block/" + path + "/fold_right"))));
	}

	public static void init() {}

	private SlidingDoorPartials() {}
}
