package com.simibubi.create.content.kinetics.mechanicalArm;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ArmInteractionPointType {
	private static final Map<Identifier, ArmInteractionPointType> REGISTRY = new LinkedHashMap<>();
	private static final Map<ArmInteractionPointType, Identifier> IDS = new IdentityHashMap<>();
	private static final List<ArmInteractionPointType> SORTED_TYPES = new ArrayList<>();
	public static final List<ArmInteractionPointType> SORTED_TYPES_VIEW = Collections.unmodifiableList(SORTED_TYPES);

	public static void register(Identifier id, ArmInteractionPointType type) {
		REGISTRY.put(id, type);
		IDS.put(type, id);
	}

	public static @Nullable ArmInteractionPointType get(Identifier id) {
		return REGISTRY.get(id);
	}

	public static @Nullable Identifier getId(ArmInteractionPointType type) {
		return IDS.get(type);
	}

	public static void init() {
		SORTED_TYPES.clear();
		SORTED_TYPES.addAll(REGISTRY.values());
		SORTED_TYPES.sort((t1, t2) -> t2.getPriority() - t1.getPriority());
	}

	@Nullable
	public static ArmInteractionPointType getPrimaryType(Level level, BlockPos pos, BlockState state) {
		for (ArmInteractionPointType type : SORTED_TYPES_VIEW)
			if (type.canCreatePoint(level, pos, state))
				return type;
		return null;
	}

	public abstract boolean canCreatePoint(Level level, BlockPos pos, BlockState state);

	@Nullable
	public abstract ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state);

	public int getPriority() {
		return 0;
	}
}
