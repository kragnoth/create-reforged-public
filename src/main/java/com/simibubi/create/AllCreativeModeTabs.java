package com.simibubi.create;

import java.util.function.Supplier;

import com.simibubi.create.content.decoration.MetalDecorationBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.CopperPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.VanillaPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.WindowPaletteBlocks;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
public class AllCreativeModeTabs {

	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Create.ID);

	public static final Supplier<CreativeModeTab> BASE = TABS.register("base", () -> CreativeModeTab.builder()
		.title(Component.translatable("itemGroup.create.base"))
		.withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
		.icon(() -> AllItems.COGWHEEL.get()
			.getDefaultInstance())
		.displayItems((parameters, output) -> {
			output.accept(AllItems.ANDESITE_ALLOY.get());
			output.accept(AllItems.WRENCH.get());
			output.accept(AllItems.GOGGLES.get());
			output.accept(AllItems.COPPER_DIVING_HELMET.get());
			output.accept(AllItems.COPPER_BACKTANK.get());
			output.accept(AllItems.COPPER_DIVING_BOOTS.get());
			output.accept(AllItems.NETHERITE_DIVING_HELMET.get());
			output.accept(AllItems.NETHERITE_BACKTANK.get());
			output.accept(AllItems.NETHERITE_DIVING_BOOTS.get());
			output.accept(AllItems.FILTER.get());
			output.accept(AllItems.ATTRIBUTE_FILTER.get());
			output.accept(AllItems.POTATO_CANNON.get());
			output.accept(AllItems.EXTENDO_GRIP.get());
			output.accept(AllItems.WAND_OF_SYMMETRY.get());
			output.accept(AllItems.SAND_PAPER.get());
			output.accept(AllItems.RED_SAND_PAPER.get());
			output.accept(AllItems.SHAFT.get());
			output.accept(AllItems.COGWHEEL.get());
			output.accept(AllItems.LARGE_COGWHEEL.get());
			output.accept(AllItems.GEARBOX.get());
			output.accept(AllItems.VERTICAL_GEARBOX.get());
			output.accept(AllItems.GEARSHIFT.get());
			output.accept(AllItems.CLUTCH.get());
			output.accept(AllItems.ENCASED_CHAIN_DRIVE.get());
			output.accept(AllItems.CHAIN_CONVEYOR.get());
			output.accept(AllItems.ADJUSTABLE_CHAIN_GEARSHIFT.get());
			output.accept(AllItems.SEQUENCED_GEARSHIFT.get());
			output.accept(AllItems.ROTATION_SPEED_CONTROLLER.get());
			output.accept(AllItems.WATER_WHEEL.get());
			output.accept(AllItems.LARGE_WATER_WHEEL.get());
			output.accept(AllItems.CREATIVE_MOTOR.get());
			output.accept(AllItems.HAND_CRANK.get());
			output.accept(AllItems.COPPER_VALVE_HANDLE.get());
			AllItems.DYED_VALVE_HANDLES.values()
				.forEach(i -> output.accept(i.get(), CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY));
			output.accept(AllItems.PACKAGE_FROGPORT.get());
			AllItems.PACKAGE_POSTBOXES.values().forEach(i -> output.accept(i.get()));
			AllItems.TOOLBOXES.forEach((colour, item) -> output.accept(item.get(),
				colour == net.minecraft.world.item.DyeColor.BROWN ? CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
					: CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY));
			AllItems.SEATS.values()
				.forEach(i -> output.accept(i.get()));
			output.accept(AllItems.ANDESITE_CASING.get());
			output.accept(AllItems.COPPER_CASING.get());
			output.accept(AllItems.BRASS_CASING.get());
			output.accept(AllItems.BELT_CONNECTOR.get());
			output.accept(AllItems.DEPOT.get());
			output.accept(AllItems.WEIGHTED_EJECTOR.get());
			output.accept(AllItems.BASIN.get());
			output.accept(AllItems.MECHANICAL_PRESS.get());
			output.accept(AllItems.DEPLOYER.get());
			output.accept(AllItems.MECHANICAL_SAW.get());
			output.accept(AllItems.MECHANICAL_MIXER.get());
			output.accept(AllItems.SPOUT.get());
			output.accept(AllItems.ITEM_DRAIN.get());
			output.accept(AllItems.FLUID_PIPE.get());
			output.accept(AllItems.MECHANICAL_PUMP.get());
			output.accept(AllItems.HOSE_PULLEY.get());
			output.accept(AllItems.SMART_FLUID_PIPE.get());
			output.accept(AllItems.FLUID_VALVE.get());
			output.accept(AllItems.FLUID_TANK.get());
			output.accept(AllItems.STEAM_ENGINE.get());
			output.accept(AllItems.ITEM_VAULT.get());
			output.accept(AllItems.MECHANICAL_ARM.get());
			output.accept(AllItems.ANDESITE_FUNNEL.get());
			output.accept(AllItems.BRASS_FUNNEL.get());
			output.accept(AllItems.ANDESITE_TUNNEL.get());
			output.accept(AllItems.BRASS_TUNNEL.get());
			output.accept(AllItems.CHUTE.get());
			output.accept(AllItems.REDSTONE_LINK.get());
			output.accept(AllItems.TRACK_SIGNAL.get());
			output.accept(AllItems.TRACK_OBSERVER.get());
			output.accept(AllItems.SMART_OBSERVER.get());
			output.accept(AllItems.THRESHOLD_SWITCH.get());
			output.accept(AllItems.ANALOG_LEVER.get());
			output.accept(AllItems.PULSE_REPEATER.get());
			output.accept(AllItems.PULSE_EXTENDER.get());
			output.accept(AllItems.PULSE_TIMER.get());
			output.accept(AllItems.POWERED_LATCH.get());
			output.accept(AllItems.POWERED_TOGGLE_LATCH.get());
			output.accept(AllItems.LINKED_CONTROLLER.get());
			output.accept(AllItems.MILLSTONE.get());
			output.accept(AllItems.CRUSHING_WHEEL.get());
			output.accept(AllItems.ENCASED_FAN.get());
			output.accept(AllItems.NOZZLE.get());
			output.accept(AllItems.PROPELLER.get());
			output.accept(AllItems.SPEEDOMETER.get());
			output.accept(AllItems.STRESSOMETER.get());
			output.accept(AllItems.WHEAT_FLOUR.get());
			output.accept(AllItems.ROSE_QUARTZ.get());
			output.accept(AllItems.POLISHED_ROSE_QUARTZ.get());
			output.accept(AllItems.ELECTRON_TUBE.get());
			output.accept(AllItems.TRANSMITTER.get());
			output.accept(AllItems.ROSE_QUARTZ_BLOCK.get());
			output.accept(AllItems.ROSE_QUARTZ_TILES.get());
			output.accept(AllItems.SMALL_ROSE_QUARTZ_TILES.get());
			output.accept(AllItems.COPPER_SHEET.get());
			output.accept(AllItems.BRASS_SHEET.get());
			output.accept(AllItems.IRON_SHEET.get());
			output.accept(AllItems.WHISK.get());
			output.accept(AllItems.BRASS_HAND.get());
			output.accept(AllItems.GOLDEN_SHEET.get());
			output.accept(AllItems.PRECISION_MECHANISM.get());
			output.accept(AllItems.INDUSTRIAL_IRON_BLOCK.get());
			for (DeferredItem<? extends BlockItem> item : MetalDecorationBlocks.ITEMS) {
				output.accept(item.get());
			}
			output.accept(AllItems.ZINC_ORE.get());
			output.accept(AllItems.DEEPSLATE_ZINC_ORE.get());
			output.accept(AllItems.RAW_ZINC_BLOCK.get());
			output.accept(AllItems.ZINC_BLOCK.get());
			output.accept(AllItems.RAW_ZINC.get());
			output.accept(AllItems.ZINC_INGOT.get());
			output.accept(AllItems.ZINC_NUGGET.get());
			output.accept(AllItems.BRASS_BLOCK.get());
			output.accept(AllItems.BRASS_INGOT.get());
			output.accept(AllItems.BRASS_NUGGET.get());
			output.accept(AllItems.CRUSHED_ZINC.get());
			output.accept(AllItems.CRUSHED_IRON.get());
			output.accept(AllItems.CRUSHED_COPPER.get());
			output.accept(AllItems.CRUSHED_GOLD.get());
			output.accept(AllItems.EXP_NUGGET.get());
			output.accept(AllItems.CINDER_FLOUR.get());
			output.accept(AllItems.POWDERED_OBSIDIAN.get());
			output.accept(AllItems.STURDY_SHEET.get());
			output.accept(AllItems.ANDESITE_ALLOY_BLOCK.get());
			output.accept(AllItems.UNPROCESSED_OBSIDIAN_SHEET.get());
			output.accept(AllItems.PULP.get());
			output.accept(AllItems.DOUGH.get());
			output.accept(AllItems.CARDBOARD.get());
			output.accept(AllItems.BAR_OF_CHOCOLATE.get());
			output.accept(AllItems.SWEET_ROLL.get());
			output.accept(AllItems.CHOCOLATE_BERRIES.get());
			output.accept(AllItems.HONEYED_APPLE.get());
			output.accept(AllItems.WORLDSHAPER.get());
			output.accept(AllItems.CRAFTING_BLUEPRINT.get());
			output.accept(AllItems.BUILDERS_TEA.get());
			output.accept(AllItems.TREE_FERTILIZER.get());
			output.accept(AllItems.CHROMATIC_COMPOUND.get());
			output.accept(AllItems.SHADOW_STEEL.get());
			output.accept(AllItems.REFINED_RADIANCE.get());
			output.accept(AllItems.EMPTY_BLAZE_BURNER.get());
			output.accept(AllItems.BLAZE_BURNER.get());
			output.accept(AllItems.BLAZE_CAKE_BASE.get());
			output.accept(AllItems.BLAZE_CAKE.get());
			output.accept(AllItems.CREATIVE_BLAZE_CAKE.get());
			output.accept(AllItems.METAL_GIRDER.get());
			output.accept(AllFluids.HONEY.bucket.get());
			output.accept(AllFluids.CHOCOLATE.bucket.get());
			output.accept(AllItems.MECHANICAL_DRILL.get());
			output.accept(AllItems.WINDMILL_BEARING.get());
			output.accept(AllItems.MECHANICAL_BEARING.get());
			output.accept(AllItems.CLOCKWORK_BEARING.get());
			output.accept(AllItems.MECHANICAL_PISTON.get());
			output.accept(AllItems.STICKY_MECHANICAL_PISTON.get());
			output.accept(AllItems.PISTON_EXTENSION_POLE.get());
			output.accept(AllItems.ROPE_PULLEY.get());
			output.accept(AllItems.ELEVATOR_PULLEY.get());
			output.accept(AllItems.STICKER.get());
			output.accept(AllItems.CONTRAPTION_CONTROLS.get());
			output.accept(AllItems.TRAIN_CONTROLS.get());
			output.accept(AllItems.GANTRY_SHAFT.get());
			output.accept(AllItems.GANTRY_CARRIAGE.get());
			output.accept(AllItems.MECHANICAL_ROLLER.get());
			output.accept(AllItems.PORTABLE_STORAGE_INTERFACE.get());
			output.accept(AllItems.PORTABLE_FLUID_INTERFACE.get());
			output.accept(AllItems.REDSTONE_CONTACT.get());
			output.accept(AllItems.MECHANICAL_HARVESTER.get());
			output.accept(AllItems.MECHANICAL_PLOUGH.get());
			output.accept(AllItems.CART_ASSEMBLER.get());
			output.accept(AllItems.MINECART_COUPLING.get());
			output.accept(AllItems.CONTROLLER_RAIL.get());
			output.accept(AllItems.LINEAR_CHASSIS.get());
			output.accept(AllItems.SECONDARY_LINEAR_CHASSIS.get());
			output.accept(AllItems.RADIAL_CHASSIS.get());
			output.accept(AllItems.SUPER_GLUE.get());
			AllItems.TABLE_CLOTHS.forEach((name, item) -> output.accept(item.get(),
				name.matches("(red|andesite|brass|copper)_table_cloth") ? CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
					: CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY));
			output.accept(AllItems.SHOPPING_LIST.get());
			output.accept(AllItems.SAIL_FRAME.get());
			output.accept(AllItems.SAIL.get());
			output.accept(AllItems.BOUND_CARDBOARD_BLOCK.get());
			output.accept(AllItems.CARDBOARD_BLOCK.get());
			output.accept(AllItems.CARDBOARD_HELMET.get());
			output.accept(AllItems.CARDBOARD_CHESTPLATE.get());
			output.accept(AllItems.CARDBOARD_LEGGINGS.get());
			output.accept(AllItems.CARDBOARD_BOOTS.get());
			output.accept(AllItems.CARDBOARD_SWORD.get());
			output.accept(AllItems.PACKAGER.get());
			output.accept(AllItems.REPACKAGER.get());
			output.accept(AllItems.PACKAGE_FILTER.get());
			com.simibubi.create.content.logistics.box.PackageStyles.STANDARD_BOXES.forEach(output::accept);
			output.accept(AllItems.EXPERIENCE_BLOCK.get());
			output.accept(AllItems.PLACARD.get());
			output.accept(AllItems.RAILWAY_CASING.get());
			output.accept(AllItems.REFINED_RADIANCE_CASING.get());
			output.accept(AllItems.ROSE_QUARTZ_LAMP.get());
			output.accept(AllItems.SHADOW_STEEL_CASING.get());
			output.accept(AllItems.CLIPBOARD.get());
			output.accept(AllItems.COPYCAT_PANEL.get());
			output.accept(AllItems.COPYCAT_STEP.get());
			output.accept(AllItems.SCHEMATIC_TABLE.get());
			output.accept(AllItems.EMPTY_SCHEMATIC.get());
			output.accept(AllItems.SCHEMATIC_AND_QUILL.get());
			output.accept(AllItems.SCHEMATICANNON.get());
			output.accept(AllItems.DESK_BELL.get());
			output.accept(AllItems.HAUNTED_BELL.get());
			output.accept(AllItems.PECULIAR_BELL.get());
			output.accept(AllItems.MECHANICAL_CRAFTER.get());
			output.accept(AllItems.CRAFTER_SLOT_COVER.get());
			output.accept(AllItems.CUCKOO_CLOCK.get());
			output.accept(AllItems.FLYWHEEL.get());
			output.accept(AllItems.MYSTERIOUS_CUCKOO_CLOCK.get());
			output.accept(AllItems.TURNTABLE.get());
			output.accept(AllItems.STEAM_WHISTLE.get());
			output.accept(AllItems.CREATIVE_FLUID_TANK.get());
			output.accept(AllItems.SCHEDULE.get());
			output.accept(AllItems.TRACK_STATION.get());
			output.accept(AllItems.DISPLAY_BOARD.get());
			output.accept(AllItems.TRACK.get());
			output.accept(AllItems.REDSTONE_REQUESTER.get());
			output.accept(AllItems.FACTORY_GAUGE.get());
			output.accept(AllItems.DISPLAY_LINK.get());
			output.accept(AllItems.ORANGE_NIXIE_TUBE.get());
			output.accept(AllItems.CREATIVE_CRATE.get());
			output.accept(AllItems.ITEM_HATCH.get());
			output.accept(AllItems.SMART_CHUTE.get());
			output.accept(AllItems.STOCK_LINK.get());
			output.accept(AllItems.STOCK_TICKER.get());
			for (DeferredItem<BlockItem> item : WindowPaletteBlocks.ITEMS) {
				output.accept(item.get());
			}

			for (DeferredItem<BlockItem> item : VanillaPaletteBlocks.ITEMS) {
				output.accept(item.get());
			}
			for (DeferredItem<BlockItem> item : CopperPaletteBlocks.ITEMS) {
				output.accept(item.get());
			}
			for (DeferredItem<BlockItem> item : SlidingDoorBlocks.ITEMS) {
				output.accept(item.get());
			}
			for (DeferredItem<BlockItem> item : AllPaletteBlocks.ITEMS) {
				output.accept(item.get());
}
		})
		.build());

	public static void register(IEventBus modEventBus) {
		TABS.register(modEventBus);
	}

}
