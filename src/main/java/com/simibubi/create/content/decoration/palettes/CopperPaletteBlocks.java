package com.simibubi.create.content.decoration.palettes;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.foundation.block.CopperBlockSet;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;

public final class CopperPaletteBlocks {

	public static final CopperBlockSet COPPER_SHINGLES =
		new CopperBlockSet("copper_shingles", "copper_roof_top", CopperBlockSet.DEFAULT_VARIANTS);
	public static final CopperBlockSet COPPER_TILES =
		new CopperBlockSet("copper_tiles", "copper_roof_top", CopperBlockSet.DEFAULT_VARIANTS);

	public static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

	static {
		ITEMS.addAll(COPPER_SHINGLES.getItems());
		ITEMS.addAll(COPPER_TILES.getItems());
	}

	public static void init() {}

	private CopperPaletteBlocks() {}
}
