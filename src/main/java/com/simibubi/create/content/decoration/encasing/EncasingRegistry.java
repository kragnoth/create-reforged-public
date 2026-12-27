package com.simibubi.create.content.decoration.encasing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.level.block.Block;

public class EncasingRegistry {

	private static final Map<Block, List<Block>> ENCASED_VARIANTS = new HashMap<>();
	private static final Map<Block, Block> BASES = new HashMap<>();
	private static final List<Supplier<? extends Block>[]> PENDING = new ArrayList<>();

	public static <B extends Block & EncasableBlock, E extends Block & EncasedBlock> void addVariant(B encasable,
		E encased) {
		ENCASED_VARIANTS.computeIfAbsent(encasable, b -> new ArrayList<>())
			.add(encased);
		BASES.put(encased, encasable);
	}

	@SuppressWarnings("unchecked")
	public static void addVariant(Supplier<? extends Block> encasable, Supplier<? extends Block> encased) {
		PENDING.add(new Supplier[] { encasable, encased });
	}

	public static List<Block> getVariants(Block block) {
		resolvePending();
		return ENCASED_VARIANTS.getOrDefault(block, Collections.emptyList());
	}

	public static @Nullable Block getBase(Block encased) {
		resolvePending();
		return BASES.get(encased);
	}

	private static void resolvePending() {
		if (PENDING.isEmpty())
			return;
		for (Supplier<? extends Block>[] pair : PENDING) {
			Block base = pair[0].get();
			Block encased = pair[1].get();
			ENCASED_VARIANTS.computeIfAbsent(base, b -> new ArrayList<>())
				.add(encased);
			BASES.put(encased, base);
		}
		PENDING.clear();
	}

}
