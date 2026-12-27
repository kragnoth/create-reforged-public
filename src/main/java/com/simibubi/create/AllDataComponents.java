package com.simibubi.create;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import com.simibubi.create.content.equipment.zapper.terrainzapper.TerrainTools;
import com.simibubi.create.content.equipment.zapper.terrainzapper.PlacementOptions;
import com.simibubi.create.content.equipment.zapper.terrainzapper.TerrainBrushes;
import com.simibubi.create.content.equipment.zapper.PlacementPatterns;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import net.minecraft.core.UUIDUtil;
import java.util.UUID;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItemComponent;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute.ItemAttributeEntry;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe.SequencedAssembly;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity.SchematicannonOptions;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem;
public class AllDataComponents {

	public static final DeferredRegister.DataComponents COMPONENTS =
		DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Create.ID);

	public static final Supplier<DataComponentType<Integer>> BACKTANK_AIR =
		COMPONENTS.registerComponentType("banktank_air", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT)
			.networkSynchronized(ByteBufCodecs.VAR_INT));
	public static final Supplier<DataComponentType<CompoundTag>> MINECRAFT_CONTRAPTION_DATA =
		COMPONENTS.registerComponentType("minecart_contraption_data", builder -> builder.persistent(CompoundTag.CODEC)
			.networkSynchronized(ByteBufCodecs.COMPOUND_TAG));
	public static final Supplier<DataComponentType<SequencedAssembly>> SEQUENCED_ASSEMBLY =
		COMPONENTS.registerComponentType("sequenced_assembly", builder -> builder.persistent(SequencedAssembly.CODEC)
			.networkSynchronized(SequencedAssembly.STREAM_CODEC));

	public static final Supplier<DataComponentType<String>> PACKAGE_ADDRESS =
		COMPONENTS.registerComponentType("package_address", builder -> builder.persistent(Codec.STRING)
			.networkSynchronized(ByteBufCodecs.STRING_UTF8));
	public static final Supplier<DataComponentType<ItemContainerContents>> PACKAGE_CONTENTS =
		COMPONENTS.registerComponentType("package_contents", builder -> builder.persistent(ItemContainerContents.CODEC)
			.networkSynchronized(ItemContainerContents.STREAM_CODEC));
	public static final Supplier<DataComponentType<com.simibubi.create.content.logistics.box.PackageItem.PackageOrderData>> PACKAGE_ORDER_DATA =
		COMPONENTS.registerComponentType("package_order_data", builder -> builder
			.persistent(com.simibubi.create.content.logistics.box.PackageItem.PackageOrderData.CODEC)
			.networkSynchronized(com.simibubi.create.content.logistics.box.PackageItem.PackageOrderData.STREAM_CODEC));
	public static final Supplier<DataComponentType<com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts>> PACKAGE_ORDER_CONTEXT =
		COMPONENTS.registerComponentType("package_order_context", builder -> builder
			.persistent(com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.CODEC)
			.networkSynchronized(com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.STREAM_CODEC));
	public static final Supplier<DataComponentType<BlockPos>> BELT_FIRST_SHAFT =
		COMPONENTS.registerComponentType("belt_first_shaft", builder -> builder.persistent(BlockPos.CODEC)
			.networkSynchronized(BlockPos.STREAM_CODEC));

	public static final Supplier<DataComponentType<Boolean>> SHAPER_SWAP =
		COMPONENTS.registerComponentType("shaper_swap", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<com.simibubi.create.content.trains.track.TrackPlacement.ConnectingFrom>> TRACK_CONNECTING_FROM =
		COMPONENTS.registerComponentType("track_connecting_from", b -> b.persistent(com.simibubi.create.content.trains.track.TrackPlacement.ConnectingFrom.CODEC)
			.networkSynchronized(com.simibubi.create.content.trains.track.TrackPlacement.ConnectingFrom.STREAM_CODEC));
	public static final Supplier<DataComponentType<Boolean>> TRACK_EXTENDED_CURVE =
		COMPONENTS.registerComponentType("track_extend_curve", b -> b.persistent(Codec.BOOL)
			.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<net.minecraft.core.BlockPos>> TRACK_TARGETING_ITEM_SELECTED_POS =
		COMPONENTS.registerComponentType("track_targeting_item_selected_pos", b -> b.persistent(net.minecraft.core.BlockPos.CODEC)
			.networkSynchronized(net.minecraft.core.BlockPos.STREAM_CODEC));
	public static final Supplier<DataComponentType<Boolean>> TRACK_TARGETING_ITEM_SELECTED_DIRECTION =
		COMPONENTS.registerComponentType("track_targeting_item_selected_direction", b -> b.persistent(Codec.BOOL)
			.networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<com.simibubi.create.content.trains.track.BezierTrackPointLocation>> TRACK_TARGETING_ITEM_BEZIER =
		COMPONENTS.registerComponentType("track_targeting_item_bezier", b -> b.persistent(com.simibubi.create.content.trains.track.BezierTrackPointLocation.CODEC)
			.networkSynchronized(com.simibubi.create.content.trains.track.BezierTrackPointLocation.STREAM_CODEC));
	public static final Supplier<DataComponentType<SymmetryMirror>> SYMMETRY_WAND =
		COMPONENTS.registerComponentType("symmetry_wand", builder -> builder.persistent(SymmetryMirror.CODEC)
			.networkSynchronized(SymmetryMirror.STREAM_CODEC));
	public static final Supplier<DataComponentType<Boolean>> SYMMETRY_WAND_ENABLE =
		COMPONENTS.registerComponentType("symmetry_wand_enable", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<Boolean>> SYMMETRY_WAND_SIMULATE =
		COMPONENTS.registerComponentType("symmetry_wand_simulate", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<SandPaperItemComponent>> SAND_PAPER_POLISHING =
		COMPONENTS.registerComponentType("sand_paper_polishing", builder -> builder.persistent(SandPaperItemComponent.CODEC)
			.networkSynchronized(SandPaperItemComponent.STREAM_CODEC));

	public static final Supplier<DataComponentType<ItemContainerContents>> LINKED_CONTROLLER_ITEMS =
		COMPONENTS.registerComponentType("linked_controller_items", builder -> builder.persistent(ItemContainerContents.CODEC)
			.networkSynchronized(ItemContainerContents.STREAM_CODEC));
	public static final Supplier<DataComponentType<ItemContainerContents>> FILTER_ITEMS =
		COMPONENTS.registerComponentType("filter_items", builder -> builder.persistent(ItemContainerContents.CODEC)
			.networkSynchronized(ItemContainerContents.STREAM_CODEC));

	public static final Supplier<DataComponentType<Boolean>> FILTER_ITEMS_RESPECT_NBT =
		COMPONENTS.registerComponentType("filter_items_respect_nbt", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));

	public static final Supplier<DataComponentType<Boolean>> FILTER_ITEMS_BLACKLIST =
		COMPONENTS.registerComponentType("filter_items_blacklist", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));

	public static final Supplier<DataComponentType<AttributeFilterWhitelistMode>> ATTRIBUTE_FILTER_WHITELIST_MODE =
		COMPONENTS.registerComponentType("attribute_filter_whitelist_mode", builder -> builder
			.persistent(AttributeFilterWhitelistMode.CODEC)
			.networkSynchronized(AttributeFilterWhitelistMode.STREAM_CODEC));

	public static final Supplier<DataComponentType<List<ItemAttributeEntry>>> ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES =
		COMPONENTS.registerComponentType("attribute_filter_matched_attributes", builder -> builder
			.persistent(ItemAttributeEntry.CODEC.listOf())
			.networkSynchronized(CatnipStreamCodecBuilders.list(ItemAttributeEntry.STREAM_CODEC)));

	public static final Supplier<DataComponentType<PotionFluid.BottleType>> POTION_FLUID_BOTTLE_TYPE =
		COMPONENTS.registerComponentType("potion_fluid_bottle_type",
			builder -> builder.persistent(PotionFluid.BottleType.CODEC).networkSynchronized(PotionFluid.BottleType.STREAM_CODEC));

	public static final Supplier<DataComponentType<Integer>> CHROMATIC_COMPOUND_COLLECTING_LIGHT =
		COMPONENTS.registerComponentType("chromatic_compound_collecting_light",
			builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));

	public static final Supplier<DataComponentType<PlacementPatterns>> PLACEMENT_PATTERN =
		COMPONENTS.registerComponentType("placement_pattern", builder -> builder.persistent(PlacementPatterns.CODEC)
			.networkSynchronized(PlacementPatterns.STREAM_CODEC));
	public static final Supplier<DataComponentType<TerrainBrushes>> SHAPER_BRUSH =
		COMPONENTS.registerComponentType("shaper_brush", builder -> builder.persistent(TerrainBrushes.CODEC)
			.networkSynchronized(TerrainBrushes.STREAM_CODEC));
	public static final Supplier<DataComponentType<BlockPos>> SHAPER_BRUSH_PARAMS =
		COMPONENTS.registerComponentType("shaper_brush_params", builder -> builder.persistent(BlockPos.CODEC)
			.networkSynchronized(BlockPos.STREAM_CODEC));
	public static final Supplier<DataComponentType<PlacementOptions>> SHAPER_PLACEMENT_OPTIONS =
		COMPONENTS.registerComponentType("shaper_placement_options", builder -> builder.persistent(PlacementOptions.CODEC)
			.networkSynchronized(PlacementOptions.STREAM_CODEC));
	public static final Supplier<DataComponentType<TerrainTools>> SHAPER_TOOL =
		COMPONENTS.registerComponentType("shaper_tool", builder -> builder.persistent(TerrainTools.CODEC)
			.networkSynchronized(TerrainTools.STREAM_CODEC));
	public static final Supplier<DataComponentType<BlockState>> SHAPER_BLOCK_USED =
		COMPONENTS.registerComponentType("shaper_block_used", builder -> builder.persistent(BlockState.CODEC)
			.networkSynchronized(ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY)));
	public static final Supplier<DataComponentType<CompoundTag>> SHAPER_BLOCK_DATA =
		COMPONENTS.registerComponentType("shaper_block_data", builder -> builder.persistent(CompoundTag.CODEC)
			.networkSynchronized(ByteBufCodecs.COMPOUND_TAG));

	public static final Supplier<DataComponentType<Boolean>> INFERRED_FROM_RECIPE =
		COMPONENTS.registerComponentType("inferred_from_recipe", builder -> builder.persistent(Codec.BOOL)
			.networkSynchronized(ByteBufCodecs.BOOL));

	public static final Supplier<DataComponentType<ToolboxInventory>> TOOLBOX_INVENTORY =
		COMPONENTS.registerComponentType("toolbox_inventory", builder -> builder.persistent(ToolboxInventory.CODEC)
			.networkSynchronized(ToolboxInventory.STREAM_CODEC));
	public static final Supplier<DataComponentType<UUID>> TOOLBOX_UUID =
		COMPONENTS.registerComponentType("toolbox_uuid", builder -> builder.persistent(UUIDUtil.CODEC)
			.networkSynchronized(UUIDUtil.STREAM_CODEC));

	public static final Supplier<DataComponentType<ClipboardContent>> CLIPBOARD_CONTENT =
		COMPONENTS.registerComponentType("clipboard_content", builder -> builder.persistent(ClipboardContent.CODEC)
			.networkSynchronized(ClipboardContent.STREAM_CODEC));
	public static final Supplier<DataComponentType<Boolean>> SCHEMATIC_DEPLOYED = COMPONENTS.registerComponentType(
		"schematic_deployed", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
	public static final Supplier<DataComponentType<ShoppingListItem.ShoppingList>> SHOPPING_LIST =
		COMPONENTS.registerComponentType("shopping_list", builder -> builder
			.persistent(ShoppingListItem.ShoppingList.CODEC)
			.networkSynchronized(ShoppingListItem.ShoppingList.STREAM_CODEC));
	public static final Supplier<DataComponentType<String>> SHOPPING_LIST_ADDRESS =
		COMPONENTS.registerComponentType("shopping_list_address",
			builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
	public static final Supplier<DataComponentType<String>> SCHEMATIC_OWNER = COMPONENTS.registerComponentType(
		"schematic_owner", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
	public static final Supplier<DataComponentType<String>> SCHEMATIC_FILE = COMPONENTS.registerComponentType(
		"schematic_file", builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
	public static final Supplier<DataComponentType<BlockPos>> SCHEMATIC_ANCHOR = COMPONENTS.registerComponentType(
		"schematic_anchor", builder -> builder.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
	public static final Supplier<DataComponentType<Rotation>> SCHEMATIC_ROTATION = COMPONENTS.registerComponentType(
		"schematic_rotation", builder -> builder.persistent(Rotation.CODEC).networkSynchronized(CatnipStreamCodecs.ROTATION));
	public static final Supplier<DataComponentType<Mirror>> SCHEMATIC_MIRROR = COMPONENTS.registerComponentType(
		"schematic_mirror", builder -> builder.persistent(Mirror.CODEC).networkSynchronized(CatnipStreamCodecs.MIRROR));
	public static final Supplier<DataComponentType<Vec3i>> SCHEMATIC_BOUNDS = COMPONENTS.registerComponentType(
		"schematic_bounds", builder -> builder.persistent(Vec3i.CODEC).networkSynchronized(CatnipStreamCodecs.VEC3I));
	public static final Supplier<DataComponentType<Integer>> SCHEMATIC_HASH = COMPONENTS.registerComponentType(
		"schematic_hash", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));

	public static final Supplier<DataComponentType<SchematicannonOptions>> SCHEMATICANNON_OPTIONS =
		COMPONENTS.registerComponentType("schematicannon_options", builder -> builder
			.persistent(SchematicannonOptions.CODEC).networkSynchronized(SchematicannonOptions.STREAM_CODEC));
	public static final Supplier<DataComponentType<CompoundTag>> TRAIN_SCHEDULE =
		COMPONENTS.registerComponentType("train_schedule", builder -> builder.persistent(CompoundTag.CODEC)
			.networkSynchronized(ByteBufCodecs.COMPOUND_TAG));
	public static final Supplier<DataComponentType<ClickToLinkBlockItem.ClickToLinkData>> CLICK_TO_LINK_DATA =
		COMPONENTS.registerComponentType("click_to_link_data", builder -> builder
			.persistent(ClickToLinkBlockItem.ClickToLinkData.CODEC)
			.networkSynchronized(ClickToLinkBlockItem.ClickToLinkData.STREAM_CODEC));

	public static final Supplier<DataComponentType<AutoRequestData>> AUTO_REQUEST_DATA =
		COMPONENTS.registerComponentType("auto_request_data", builder -> builder.persistent(AutoRequestData.CODEC)
			.networkSynchronized(AutoRequestData.STREAM_CODEC));
	public static void register(IEventBus modEventBus) {
		COMPONENTS.register(modEventBus);
	}

}
