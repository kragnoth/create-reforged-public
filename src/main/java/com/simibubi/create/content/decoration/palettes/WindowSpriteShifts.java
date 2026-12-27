package com.simibubi.create.content.decoration.palettes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;

public final class WindowSpriteShifts {

	public static final CTSpriteShiftEntry FRAMED_GLASS =
		getCT(AllCTTypes.OMNIDIRECTIONAL, "palettes/framed_glass", "palettes/framed_glass");
	public static final CTSpriteShiftEntry HORIZONTAL_FRAMED_GLASS =
		getCT(AllCTTypes.HORIZONTAL_KRYPPERS, "palettes/framed_glass", "palettes/horizontal_framed_glass");
	public static final CTSpriteShiftEntry VERTICAL_FRAMED_GLASS =
		getCT(AllCTTypes.VERTICAL, "palettes/framed_glass", "palettes/vertical_framed_glass");
	public static final CTSpriteShiftEntry ORNATE_IRON_WINDOW =
		getCT(AllCTTypes.VERTICAL, "palettes/ornate_iron_window", "palettes/ornate_iron_window");
	public static final CTSpriteShiftEntry INDUSTRIAL_IRON_WINDOW =
		getCT(AllCTTypes.RECTANGLE, "palettes/industrial_iron_window", "palettes/industrial_iron_window");

	public static final List<CTSpriteShiftEntry> OLD_FACTORY_WINDOWS = List.of(
		getCT(AllCTTypes.RECTANGLE, "palettes/weathered_iron_window", "palettes/weathered_iron_window_1"),
		getCT(AllCTTypes.RECTANGLE, "palettes/weathered_iron_window", "palettes/weathered_iron_window_2"),
		getCT(AllCTTypes.RECTANGLE, "palettes/weathered_iron_window", "palettes/weathered_iron_window_3"),
		getCT(AllCTTypes.RECTANGLE, "palettes/weathered_iron_window", "palettes/weathered_iron_window_4"));

	private static final Map<String, CTSpriteShiftEntry> WOODEN_WINDOWS = new LinkedHashMap<>();

	static {
		for (String wood : new String[] { "oak", "spruce", "birch", "acacia", "jungle", "dark_oak", "mangrove",
			"crimson", "warped", "cherry", "bamboo" })
			WOODEN_WINDOWS.put(wood,
				getCT(AllCTTypes.VERTICAL, "palettes/" + wood + "_window", "palettes/" + wood + "_window"));
	}

	public static CTSpriteShiftEntry getWoodenWindow(String wood) {
		return WOODEN_WINDOWS.get(wood);
	}

	private static CTSpriteShiftEntry getCT(CTType type, String blockTextureName, String connectedTextureName) {
		return CTSpriteShifter.getCT(type, Create.asResource("block/" + blockTextureName),
			Create.asResource("block/" + connectedTextureName + "_connected"));
	}

	private WindowSpriteShifts() {}

}
