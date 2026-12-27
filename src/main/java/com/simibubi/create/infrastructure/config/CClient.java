package com.simibubi.create.infrastructure.config;

import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen.SearchSyncMode;

import net.neoforged.neoforge.common.ModConfigSpec;

public class CClient {

	public enum PlacementIndicatorSetting {
		TRIANGLE, NONE
	}

	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

	public static final ModConfigSpec.BooleanValue ENABLE_TOOLTIPS = BUILDER
		.comment("Show item descriptions on Shift and controls on Ctrl.")
		.define("enableTooltips", true);
	public static final ModConfigSpec.IntValue MAIN_MENU_CONFIG_BUTTON_ROW = BUILDER
		.comment("Choose the menu row that the Create config button appears on in the main menu",
			"Set to 0 to disable the button altogether")
		.defineInRange("mainMenuConfigButtonRow", 2, 0, 4);
	public static final ModConfigSpec.IntValue MAIN_MENU_CONFIG_BUTTON_OFFSET_X = BUILDER
		.comment("Offset the Create config button in the main menu by this many pixels on the X axis",
			"The sign (-/+) of this value determines what side of the row the button appears on (left/right)")
		.defineInRange("mainMenuConfigButtonOffsetX", -4, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue INGAME_MENU_CONFIG_BUTTON_ROW = BUILDER
		.comment("Choose the menu row that the Create config button appears on in the in-game menu",
			"Set to 0 to disable the button altogether")
		.defineInRange("ingameMenuConfigButtonRow", 3, 0, 5);
	public static final ModConfigSpec.IntValue INGAME_MENU_CONFIG_BUTTON_OFFSET_X = BUILDER
		.comment("Offset the Create config button in the in-game menu by this many pixels on the X axis",
			"The sign (-/+) of this value determines what side of the row the button appears on (left/right)")
		.defineInRange("ingameMenuConfigButtonOffsetX", -4, Integer.MIN_VALUE, Integer.MAX_VALUE);

	static {
		BUILDER.push("goggles");
	}

	public static final ModConfigSpec.IntValue OVERLAY_OFFSET_X = BUILDER
		.comment("Offset the overlay from goggle- and hover- information by this many pixels on the respective axis")
		.defineInRange("overlayOffsetX", 20, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue OVERLAY_OFFSET_Y = BUILDER
		.comment("Offset the overlay from goggle- and hover- information by this many pixels on the respective axis")
		.defineInRange("overlayOffsetY", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue OVERLAY_CUSTOM_COLOR = BUILDER
		.comment("Enable this to use your custom colors for the Goggle- and Hover- Overlay")
		.define("customColorsOverlay", false);
	public static final ModConfigSpec.IntValue OVERLAY_BACKGROUND_COLOR = BUILDER
		.comment("The custom background color to use for the Goggle- and Hover- Overlays, if enabled",
			"[in Hex: #AaRrGgBb]")
		.defineInRange("customBackgroundOverlay", 0xf0_100010, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue OVERLAY_BORDER_COLOR_TOP = BUILDER
		.comment("The custom top color of the border gradient to use for the Goggle- and Hover- Overlays, if enabled",
			"[in Hex: #AaRrGgBb]")
		.defineInRange("customBorderTopOverlay", 0x50_5000ff, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.IntValue OVERLAY_BORDER_COLOR_BOT = BUILDER
		.comment("The custom bot color of the border gradient to use for the Goggle- and Hover- Overlays, if enabled",
			"[in Hex: #AaRrGgBb]")
		.defineInRange("customBorderBotOverlay", 0x50_28007f, Integer.MIN_VALUE, Integer.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue ENABLE_OVERSTRESSED_TOOLTIP = BUILDER
		.comment("Display a tooltip when looking at overstressed components.")
		.define("enableOverstressedTooltip", true);
	public static final ModConfigSpec.BooleanValue ROTATE_WHEN_SEATED = BUILDER
		.comment("Disable to prevent your view from rotating while on a contraption.")
		.define("rotateWhenSeated", true);

	static {
		BUILDER.pop();
		BUILDER.push("placementAssist");
	}

	public static final ModConfigSpec.EnumValue<PlacementIndicatorSetting> PLACEMENT_INDICATOR = BUILDER
		.comment("What indicator should be used when placement assist is available. TRIANGLE: a small arrow by the",
			"crosshair pointing at the preview. NONE: no indicator.")
		.defineEnum("placementIndicator", PlacementIndicatorSetting.TRIANGLE);

	static {
		BUILDER.pop();
		BUILDER.push("logistics");
	}

	public static final ModConfigSpec.DoubleValue FILTER_ITEM_RENDER_DISTANCE = BUILDER
		.comment("The maximum distance in blocks at which the item of a filter slot (the basin's recipe filter, ...) is",
			"still drawn on its block.")
		.defineInRange("filterItemRenderDistance", 10.0, 1.0, 100.0);

	static {
		BUILDER.pop();
	}

	public static final ModConfigSpec.DoubleValue MOUNTED_ZOOM_MULTIPLIER = BUILDER
		.comment("How far away the Camera should zoom when seated on a train")
		.defineInRange("mountedZoomMultiplier", 3d, 0, Double.MAX_VALUE);
	public static final ModConfigSpec.BooleanValue ENABLE_AMBIENT_SOUNDS = BUILDER
		.comment("Make cogs rumble and machines clatter.")
		.define("enableAmbientSounds", true);
	public static final ModConfigSpec.DoubleValue AMBIENT_VOLUME_CAP = BUILDER
		.comment("Maximum volume modifier of Ambient noise")
		.defineInRange("ambientVolumeCap", 0.1, 0.0, 1.0);

	static {
		BUILDER.push("fluidFogSettings");
	}

	public static final ModConfigSpec.DoubleValue HONEY_TRANSPARENCY_MULTIPLIER = BUILDER
		.comment("The vision range through honey will be multiplied by this factor")
		.defineInRange("honey", 1.0, 0.125, 256.0);
	public static final ModConfigSpec.DoubleValue CHOCOLATE_TRANSPARENCY_MULTIPLIER = BUILDER
		.comment("The vision range though chocolate will be multiplied by this factor")
		.defineInRange("chocolate", 1.0, 0.125, 256.0);

	static {
		BUILDER.pop();
		BUILDER.push("trains");
	}

	public static final ModConfigSpec.BooleanValue SHOW_TRACK_GRAPH_ON_F3 = BUILDER
		.comment("Display nodes and edges of a Railway Network while f3 debug mode is active")
		.define("showTrackGraphOnF3", false);
	public static final ModConfigSpec.BooleanValue SHOW_EXTENDED_TRACK_GRAPH_ON_F3 = BUILDER
		.comment("Additionally display materials of a Rail Network while f3 debug mode is active")
		.define("showExtendedTrackGraphOnF3", false);

	static {
		BUILDER.pop();
		BUILDER.push("recipeViewerIntegration");
	}

	public static final ModConfigSpec.EnumValue<SearchSyncMode> SYNC_RECIPE_VIEWER_SEARCH = BUILDER
		.comment("How Recipe Viewer search should interact with Stock Keepers")
		.defineEnum("syncRecipeViewerSearch", SearchSyncMode.SYNC_BOTH);

	static {
		BUILDER.pop();
	}
	public static final ModConfigSpec SPEC = BUILDER.build();

	public static boolean showTrackGraphOnF3() {
		return get(SHOW_TRACK_GRAPH_ON_F3);
	}

	public static boolean showExtendedTrackGraphOnF3() {
		return get(SHOW_EXTENDED_TRACK_GRAPH_ON_F3);
	}
	private static <T> T get(ModConfigSpec.ConfigValue<T> value) {
		return SPEC.isLoaded() ? value.get() : value.getDefault();
	}

	public static int overlayOffsetX() {
		return get(OVERLAY_OFFSET_X);
	}

	public static int overlayOffsetY() {
		return get(OVERLAY_OFFSET_Y);
	}

	public static boolean overlayCustomColor() {
		return get(OVERLAY_CUSTOM_COLOR);
	}

	public static int overlayBackgroundColor() {
		return get(OVERLAY_BACKGROUND_COLOR);
	}

	public static int overlayBorderColorTop() {
		return get(OVERLAY_BORDER_COLOR_TOP);
	}

	public static int overlayBorderColorBot() {
		return get(OVERLAY_BORDER_COLOR_BOT);
	}

	public static boolean enableTooltips() {
		return get(ENABLE_TOOLTIPS);
	}

	public static int mainMenuConfigButtonRow() {
		return get(MAIN_MENU_CONFIG_BUTTON_ROW);
	}

	public static int mainMenuConfigButtonOffsetX() {
		return get(MAIN_MENU_CONFIG_BUTTON_OFFSET_X);
	}

	public static int ingameMenuConfigButtonRow() {
		return get(INGAME_MENU_CONFIG_BUTTON_ROW);
	}

	public static int ingameMenuConfigButtonOffsetX() {
		return get(INGAME_MENU_CONFIG_BUTTON_OFFSET_X);
	}

	public static SearchSyncMode syncRecipeViewerSearch() {
		return get(SYNC_RECIPE_VIEWER_SEARCH);
	}

	public static void setSyncRecipeViewerSearch(SearchSyncMode mode) {
		SYNC_RECIPE_VIEWER_SEARCH.set(mode);
		SPEC.save();
	}

	public static boolean enableOverstressedTooltip() {
		return get(ENABLE_OVERSTRESSED_TOOLTIP);
	}

	public static boolean rotateWhenSeated() {
		return get(ROTATE_WHEN_SEATED);
	}
	public static float filterItemRenderDistance() {
		return get(FILTER_ITEM_RENDER_DISTANCE).floatValue();
	}

	public static float mountedZoomMultiplier() {
		return get(MOUNTED_ZOOM_MULTIPLIER).floatValue();
	}

	public static boolean enableAmbientSounds() {
		return get(ENABLE_AMBIENT_SOUNDS);
	}

	public static float ambientVolumeCap() {
		return get(AMBIENT_VOLUME_CAP).floatValue();
	}

	public static float honeyTransparencyMultiplier() {
		return get(HONEY_TRANSPARENCY_MULTIPLIER).floatValue();
	}

	public static float chocolateTransparencyMultiplier() {
		return get(CHOCOLATE_TRANSPARENCY_MULTIPLIER).floatValue();
	}

	public static PlacementIndicatorSetting placementIndicator() {
		return get(PLACEMENT_INDICATOR);
	}

}
