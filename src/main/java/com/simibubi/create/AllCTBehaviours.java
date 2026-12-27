package com.simibubi.create;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.chassis.LinearChassisBlock;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.decoration.girder.ConnectedGirderModel;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks.Stone;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.tank.FluidTankModel;
import com.simibubi.create.content.kinetics.crafter.CrafterCTBehaviour;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultCTBehaviour;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.HorizontalCTBehaviour;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import net.createmod.catnip.api.data.Couple;
import com.simibubi.create.foundation.model.CTBlockStateModel;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.decoration.palettes.VanillaPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.CopperPaletteBlocks;
import com.simibubi.create.content.decoration.RoofBlockCTBehaviour;
import com.simibubi.create.foundation.block.CopperBlockSet;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import com.simibubi.create.foundation.block.connected.GlassPaneCTBehaviour;
import com.simibubi.create.content.decoration.palettes.WindowPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.WindowSpriteShifts;
import com.simibubi.create.content.decoration.palettes.WeatheredIronWindowCTBehaviour;
import com.simibubi.create.content.decoration.palettes.WeatheredIronWindowPaneCTBehaviour;
import com.simibubi.create.content.decoration.MetalDecorationBlocks;
import com.simibubi.create.content.decoration.MetalScaffoldingCTBehaviour;
import com.simibubi.create.content.decoration.TrapdoorCTBehaviour;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelCTBehaviour;
public final class AllCTBehaviours {

	private AllCTBehaviours() {}


	private static final List<Consumer<Map<Block, Function<BlockStateModel, BlockStateModel>>>> ADDONS =
		new ArrayList<>();

	public static synchronized void connectedTextures(Supplier<? extends Block> block,
		Supplier<? extends ConnectedTextureBehaviour> behaviour) {
		ADDONS.add(models -> ct(models, block.get(), behaviour.get()));
	}

	public static synchronized void casingConnectivity(Supplier<? extends Block> block,
		BiConsumer<Block, CasingConnectivity> consumer) {
		ADDONS.add(models -> consumer.accept(block.get(), CreateClient.CASING_CONNECTIVITY));
	}

	public static synchronized void blockModel(Supplier<? extends Block> block,
		Function<BlockStateModel, BlockStateModel> wrapper) {
		ADDONS.add(models -> models.put(block.get(), wrapper));
	}

	public static void casing(Supplier<? extends Block> block, Supplier<CTSpriteShiftEntry> shift) {
		synchronized (AllCTBehaviours.class) {
			ADDONS.add(models -> casing(models, CreateClient.CASING_CONNECTIVITY, block.get(), shift.get()));
		}
	}

	private static Map<Block, Function<BlockStateModel, BlockStateModel>> table() {
		Map<Block, Function<BlockStateModel, BlockStateModel>> models = new IdentityHashMap<>();
		CasingConnectivity cc = CreateClient.CASING_CONNECTIVITY;

		casing(models, cc, AllBlocks.ANDESITE_CASING.get(), AllSpriteShifts.ANDESITE_CASING);
		casing(models, cc, AllBlocks.COPPER_CASING.get(), AllSpriteShifts.COPPER_CASING);
		casing(models, cc, AllBlocks.BRASS_CASING.get(), AllSpriteShifts.BRASS_CASING);
		casing(models, cc, AllBlocks.SHADOW_STEEL_CASING.get(), AllSpriteShifts.SHADOW_STEEL_CASING);
		casing(models, cc, AllBlocks.REFINED_RADIANCE_CASING.get(), AllSpriteShifts.REFINED_RADIANCE_CASING);
		ct(models, AllBlocks.RAILWAY_CASING.get(),
			new HorizontalCTBehaviour(AllSpriteShifts.RAILWAY_CASING_SIDE, AllSpriteShifts.RAILWAY_CASING));
		cc.makeCasing(AllBlocks.RAILWAY_CASING.get(), AllSpriteShifts.RAILWAY_CASING_SIDE);

		encasedShaft(models, cc, AllBlocks.ANDESITE_ENCASED_SHAFT.get(), AllSpriteShifts.ANDESITE_CASING);
		encasedShaft(models, cc, AllBlocks.BRASS_ENCASED_SHAFT.get(), AllSpriteShifts.BRASS_CASING);

		ct(models, AllBlocks.GEARBOX.get(), new EncasedCTBehaviour(AllSpriteShifts.ANDESITE_CASING));
		cc.make(AllBlocks.GEARBOX.get(), AllSpriteShifts.ANDESITE_CASING,
			(s, f) -> f.getAxis() == s.getValue(GearboxBlock.AXIS));

		ct(models, AllBlocks.MECHANICAL_CRAFTER.get(), new CrafterCTBehaviour());

		ct(models, AllBlocks.ENCASED_FLUID_PIPE.get(), new EncasedCTBehaviour(AllSpriteShifts.COPPER_CASING));
		cc.make(AllBlocks.ENCASED_FLUID_PIPE.get(), AllSpriteShifts.COPPER_CASING,
			(s, f) -> !s.getValue(EncasedPipeBlock.FACING_TO_PROPERTY_MAP.get(f)));

		encasedCog(models, cc, AllBlocks.ANDESITE_ENCASED_COGWHEEL.get(), AllSpriteShifts.ANDESITE_CASING,
			Couple.create(AllSpriteShifts.ANDESITE_ENCASED_COGWHEEL_SIDE,
				AllSpriteShifts.ANDESITE_ENCASED_COGWHEEL_OTHERSIDE));
		encasedCog(models, cc, AllBlocks.BRASS_ENCASED_COGWHEEL.get(), AllSpriteShifts.BRASS_CASING,
			Couple.create(AllSpriteShifts.BRASS_ENCASED_COGWHEEL_SIDE,
				AllSpriteShifts.BRASS_ENCASED_COGWHEEL_OTHERSIDE));
		encasedCog(models, cc, AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL.get(), AllSpriteShifts.ANDESITE_CASING,
			null);
		encasedCog(models, cc, AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL.get(), AllSpriteShifts.BRASS_CASING, null);

		for (Stone stone : Stone.values()) {
			String v = stone.name()
				.toLowerCase(Locale.ROOT);
			ct(models, AllPaletteBlocks.get("layered_" + v)
				.get(), new HorizontalCTBehaviour(palette(v, Palette.LAYERED), palette(v, Palette.CAP)));
			ct(models, AllPaletteBlocks.get(v + "_pillar")
				.get(), new RotatedPillarCTBehaviour(palette(v, Palette.PILLAR), palette(v, Palette.CAP)));
		}

		for (VanillaPaletteBlocks.Stone stone : VanillaPaletteBlocks.Stone.values()) {
			String v = stone.id;
			ct(models, VanillaPaletteBlocks.get("layered_" + v)
				.get(), new HorizontalCTBehaviour(palette(v, Palette.LAYERED), palette(v, Palette.CAP)));
			ct(models, VanillaPaletteBlocks.get(v + "_pillar")
				.get(), new RotatedPillarCTBehaviour(palette(v, Palette.PILLAR), palette(v, Palette.CAP)));
		}
		for (boolean waxed : new boolean[] {false, true})
			for (WeatherState state : WeatherState.values())
				for (CopperBlockSet.Variant v : CopperBlockSet.DEFAULT_VARIANTS) {
					ct(models, CopperPaletteBlocks.COPPER_SHINGLES.get(v, state, waxed)
						.get(), new RoofBlockCTBehaviour(AllSpriteShifts.COPPER_SHINGLES.get(state)));
					ct(models, CopperPaletteBlocks.COPPER_TILES.get(v, state, waxed)
						.get(), new RoofBlockCTBehaviour(AllSpriteShifts.COPPER_TILES.get(state)));
				}
		ct(models, MetalDecorationBlocks.ANDESITE_SCAFFOLD.get(),
			MetalScaffoldingCTBehaviour.of("andesite", AllSpriteShifts.ANDESITE_CASING));
		ct(models, MetalDecorationBlocks.BRASS_SCAFFOLD.get(),
			MetalScaffoldingCTBehaviour.of("brass", AllSpriteShifts.BRASS_CASING));
		ct(models, MetalDecorationBlocks.COPPER_SCAFFOLD.get(),
			MetalScaffoldingCTBehaviour.of("copper", AllSpriteShifts.COPPER_CASING));
		ct(models, WindowPaletteBlocks.get("framed_glass").get(), new SimpleCTBehaviour(WindowSpriteShifts.FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("horizontal_framed_glass").get(), new HorizontalCTBehaviour(WindowSpriteShifts.HORIZONTAL_FRAMED_GLASS, WindowSpriteShifts.FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("vertical_framed_glass").get(), new HorizontalCTBehaviour(WindowSpriteShifts.VERTICAL_FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("framed_glass_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("horizontal_framed_glass_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.HORIZONTAL_FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("vertical_framed_glass_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.VERTICAL_FRAMED_GLASS));
		ct(models, WindowPaletteBlocks.get("oak_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("oak")));
		ct(models, WindowPaletteBlocks.get("oak_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("oak")));
		ct(models, WindowPaletteBlocks.get("spruce_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("spruce")));
		ct(models, WindowPaletteBlocks.get("spruce_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("spruce")));
		ct(models, WindowPaletteBlocks.get("birch_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("birch")));
		ct(models, WindowPaletteBlocks.get("birch_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("birch")));
		ct(models, WindowPaletteBlocks.get("jungle_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("jungle")));
		ct(models, WindowPaletteBlocks.get("jungle_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("jungle")));
		ct(models, WindowPaletteBlocks.get("acacia_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("acacia")));
		ct(models, WindowPaletteBlocks.get("acacia_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("acacia")));
		ct(models, WindowPaletteBlocks.get("dark_oak_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("dark_oak")));
		ct(models, WindowPaletteBlocks.get("dark_oak_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("dark_oak")));
		ct(models, WindowPaletteBlocks.get("mangrove_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("mangrove")));
		ct(models, WindowPaletteBlocks.get("mangrove_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("mangrove")));
		ct(models, WindowPaletteBlocks.get("crimson_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("crimson")));
		ct(models, WindowPaletteBlocks.get("crimson_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("crimson")));
		ct(models, WindowPaletteBlocks.get("warped_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("warped")));
		ct(models, WindowPaletteBlocks.get("warped_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("warped")));
		ct(models, WindowPaletteBlocks.get("cherry_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("cherry")));
		ct(models, WindowPaletteBlocks.get("cherry_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("cherry")));
		ct(models, WindowPaletteBlocks.get("bamboo_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.getWoodenWindow("bamboo")));
		ct(models, WindowPaletteBlocks.get("bamboo_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.getWoodenWindow("bamboo")));
		ct(models, WindowPaletteBlocks.get("ornate_iron_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.ORNATE_IRON_WINDOW));
		ct(models, WindowPaletteBlocks.get("ornate_iron_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.ORNATE_IRON_WINDOW));
		ct(models, WindowPaletteBlocks.get("industrial_iron_window").get(), new HorizontalCTBehaviour(WindowSpriteShifts.INDUSTRIAL_IRON_WINDOW));
		ct(models, WindowPaletteBlocks.get("industrial_iron_window_pane").get(), new GlassPaneCTBehaviour(WindowSpriteShifts.INDUSTRIAL_IRON_WINDOW));
		ct(models, WindowPaletteBlocks.get("weathered_iron_window").get(), new WeatheredIronWindowCTBehaviour());
		ct(models, WindowPaletteBlocks.get("weathered_iron_window_pane").get(), new WeatheredIronWindowPaneCTBehaviour());
		ct(models, SlidingDoorBlocks.FRAMED_GLASS_TRAPDOOR.get(), new TrapdoorCTBehaviour());
		ct(models, AllBlocks.LINEAR_CHASSIS.get(), new LinearChassisBlock.ChassisCTBehaviour());
		ct(models, AllBlocks.SECONDARY_LINEAR_CHASSIS.get(), new LinearChassisBlock.ChassisCTBehaviour());

		ct(models, AllBlocks.ITEM_VAULT.get(), new ItemVaultCTBehaviour());

		ct(models, AllBlocks.BRASS_TUNNEL.get(), new BrassTunnelCTBehaviour());

		models.put(AllBlocks.METAL_GIRDER.get(), ConnectedGirderModel::new);
		models.put(AllBlocks.METAL_GIRDER_ENCASED_SHAFT.get(), ConnectedGirderModel::new);

		models.put(AllBlocks.FLUID_TANK.get(), FluidTankModel::standard);
		models.put(AllBlocks.CREATIVE_FLUID_TANK.get(), FluidTankModel::creative);

		synchronized (AllCTBehaviours.class) {
			for (Consumer<Map<Block, Function<BlockStateModel, BlockStateModel>>> addon : ADDONS)
				addon.accept(models);
		}
		return models;
	}

	public static void wrapModels(Map<BlockState, BlockStateModel> blockStateModels) {
		Map<Block, Function<BlockStateModel, BlockStateModel>> table = table();
		for (BlockState state : new ArrayList<>(blockStateModels.keySet())) {
			Function<BlockStateModel, BlockStateModel> wrapper = table.get(state.getBlock());
			BlockStateModel model = blockStateModels.get(state);
			if (wrapper != null && !(model instanceof CTBlockStateModel))
				blockStateModels.put(state, wrapper.apply(model));
		}
	}

	private static void ct(Map<Block, Function<BlockStateModel, BlockStateModel>> models, Block block,
		ConnectedTextureBehaviour behaviour) {
		models.put(block, m -> new CTBlockStateModel(m, behaviour));
	}

	private static void casing(Map<Block, Function<BlockStateModel, BlockStateModel>> models, CasingConnectivity cc,
		Block block, CTSpriteShiftEntry shift) {
		ct(models, block, new EncasedCTBehaviour(shift));
		cc.makeCasing(block, shift);
	}

	private static void encasedShaft(Map<Block, Function<BlockStateModel, BlockStateModel>> models,
		CasingConnectivity cc, Block block, CTSpriteShiftEntry casing) {
		ct(models, block, new EncasedCTBehaviour(casing));
		cc.make(block, casing, (s, f) -> f.getAxis() != s.getValue(EncasedShaftBlock.AXIS));
	}

	private static void encasedCog(Map<Block, Function<BlockStateModel, BlockStateModel>> models,
		CasingConnectivity cc, Block block, CTSpriteShiftEntry casing,
		@Nullable Couple<CTSpriteShiftEntry> sideShifts) {
		ct(models, block,
			sideShifts == null ? new EncasedCogCTBehaviour(casing) : new EncasedCogCTBehaviour(casing, sideShifts));
		cc.make(block, casing, (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS)
			&& !s.getValue(f.getAxisDirection() == AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT
				: EncasedCogwheelBlock.BOTTOM_SHAFT));
	}

	private enum Palette {
		PILLAR(AllCTTypes.RECTANGLE, "pillar"),
		CAP(AllCTTypes.OMNIDIRECTIONAL, "cap"),
		LAYERED(AllCTTypes.HORIZONTAL_KRYPPERS, "layered");

		final CTType type;
		final String kind;

		Palette(CTType type, String kind) {
			this.type = type;
			this.kind = kind;
		}
	}

	private static CTSpriteShiftEntry palette(String variant, Palette texture) {
		String path = "block/palettes/stone_types/" + texture.kind + "/" + variant + "_cut_" + texture.kind;
		return CTSpriteShifter.getCT(texture.type, Create.asResource(path), Create.asResource(path + "_connected"));
	}
}
