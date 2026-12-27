package com.simibubi.create.infrastructure.ponder;

import net.createmod.ponder.api.client.registration.TagBuilder;
import net.neoforged.neoforge.registries.DeferredHolder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;

import net.createmod.catnip.api.registry.RegisteredObjectsHelper;
import net.createmod.ponder.api.client.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class AllCreatePonderTags {

	public static final Identifier

	KINETIC_RELAYS = loc("kinetic_relays"),
	KINETIC_SOURCES = loc("kinetic_sources"),
	KINETIC_APPLIANCES = loc("kinetic_appliances"),
	FLUIDS = loc("fluids"),
	LOGISTICS = loc("logistics"),
	HIGH_LOGISTICS = loc("high_logistics"),
	REDSTONE = loc("redstone"),
	DECORATION = loc("decoration"),
	CREATIVE = loc("creative"),
	MOVEMENT_ANCHOR = loc("movement_anchor"),
	CONTRAPTION_ACTOR = loc("contraption_actor"),
	CONTRAPTION_ASSEMBLY = loc("contraption_assembly"),
	SAILS = loc("windmill_sails"),
	ARM_TARGETS = loc("arm_targets"),
	TRAIN_RELATED = loc("train_related"),
	DISPLAY_SOURCES = loc("display_sources"),
	DISPLAY_TARGETS = loc("display_targets"),
	THRESHOLD_SWITCH_TARGETS = loc("threshold_switch_targets");

	private static Identifier loc(String id) {
		return Create.asResource(id);
	}

	private static TagBuilder icon(TagBuilder builder, ItemLike item, boolean asIcon, boolean asMainItem) {
		return item.asItem()
			.builtInRegistryHolder()
			.areComponentsBound() ? builder.item(item, asIcon, asMainItem) : builder;
	}

	private static TagBuilder icon(TagBuilder builder, ItemLike item) {
		return icon(builder, item, true, true);
	}

	public static void register(PonderTagRegistrationHelper<Identifier> helper) {

		PonderTagRegistrationHelper<DeferredHolder<?, ?>> HELPER = helper.withKeyFunction(DeferredHolder::getId);

		PonderTagRegistrationHelper<ItemLike> itemHelper = helper.withKeyFunction(
				RegisteredObjectsHelper::getKeyOrThrow);

		icon(helper.registerTag(KINETIC_RELAYS)
				.addToIndex(), AllBlocks.COGWHEEL.get(), true, false)
				.title("Kinetic Blocks")
				.description("Components which help relaying Rotational Force elsewhere")
				.register();

		icon(helper.registerTag(KINETIC_SOURCES)
				.addToIndex(), AllBlocks.WATER_WHEEL.get(), true, false)
				.title("Kinetic Sources")
				.description("Components which generate Rotational Force")
				.register();

		icon(helper.registerTag(KINETIC_APPLIANCES)
				.addToIndex(), AllBlocks.MECHANICAL_PRESS.get(), true, false)
				.title("Kinetic Appliances")
				.description("Components which make use of Rotational Force")
				.register();

		icon(helper.registerTag(FLUIDS)
				.addToIndex(), AllBlocks.FLUID_PIPE.get(), true, false)
				.title("Fluid Manipulators")
				.description("Components which help relaying and making use of Fluids")
				.register();

		icon(helper.registerTag(LOGISTICS)
				.addToIndex(), Blocks.CHEST, true, false)
				.title("Item Transportation")
				.description("Components which help moving items around")
				.register();

		icon(helper.registerTag(HIGH_LOGISTICS)
				.addToIndex(), AllBlocks.STOCK_TICKER.get(), true, false)
				.title("High Logistics")
				.description("Components which help manage distributed item storage and automated requests around your factory")
				.register();

		icon(helper.registerTag(REDSTONE)
				.addToIndex(), Items.REDSTONE, true, false)
				.title("Logic Components")
				.description("Components which help with redstone engineering")
				.register();

		icon(helper.registerTag(DECORATION)
				.addToIndex(), Items.ROSE_BUSH, true, false)
				.title("Aesthetics")
				.description("Components used mostly for decorative purposes")
				.register();

		icon(helper.registerTag(CREATIVE)
				.addToIndex(), AllBlocks.CREATIVE_CRATE.get(), true, false)
				.title("Creative Mode")
				.description("Components not usually available for Survival Mode")
				.register();

		icon(helper.registerTag(MOVEMENT_ANCHOR)
				.addToIndex(), AllBlocks.MECHANICAL_PISTON.get(), true, false)
				.title("Movement Anchors")
				.description("Components which allow the creation of moving contraptions, animating an attached structure in a variety of ways")
				.register();

		icon(helper.registerTag(CONTRAPTION_ACTOR)
				.addToIndex(), AllBlocks.MECHANICAL_HARVESTER.get(), true, false)
				.title("Contraption Actors")
				.description("Components which expose special behaviour when attached to a moving contraption")
				.register();

		icon(helper.registerTag(CONTRAPTION_ASSEMBLY)
				.addToIndex(), AllItems.SUPER_GLUE.get(), true, false)
				.title("Block Attachment Utility")
				.description("Tools and Components used to assemble structures moved as an animated Contraption")
				.register();

		icon(helper.registerTag(SAILS), AllBlocks.WINDMILL_BEARING.get())
				.title("Sails for Windmill Bearings")
				.description("Blocks that count towards the strength of a Windmill Contraption when assembled. Each of these have equal efficiency in doing so.")
				.register();

		icon(helper.registerTag(ARM_TARGETS), AllBlocks.MECHANICAL_ARM.get())
				.title("Targets for Mechanical Arms")
				.description("Components which can be selected as inputs or outputs to the Mechanical Arm")
				.register();

		icon(helper.registerTag(TRAIN_RELATED)
				.addToIndex(), AllBlocks.TRACK.get(), true, false)
				.title("Railway Equipment")
				.description("Components used in the construction or management of Train Contraptions")
				.register();


		icon(helper.registerTag(DISPLAY_SOURCES), AllBlocks.DISPLAY_LINK.get())
				.title("Sources for Display Links")
				.description("Components or Blocks which offer some data that can be read with a Display Link")
				.register();

		icon(helper.registerTag(DISPLAY_TARGETS), AllBlocks.DISPLAY_LINK.get())
				.title("Targets for Display Links")
				.description("Components or Blocks which can process and display the data received from a Display Link")
				.register();

		icon(helper.registerTag(THRESHOLD_SWITCH_TARGETS), AllBlocks.THRESHOLD_SWITCH.get())
			.title("Targets for Threshold Switches")
			.description("Threshold Switches can read from these blocks, as well as most item and fluid containers.")
			.register();


		HELPER.addToTag(KINETIC_RELAYS)
				.add(AllBlocks.SHAFT)
				.add(AllBlocks.COGWHEEL)
				.add(AllBlocks.LARGE_COGWHEEL)
				.add(AllItems.BELT_CONNECTOR)
				.add(AllBlocks.GEARBOX)
				.add(AllItems.VERTICAL_GEARBOX)
				.add(AllBlocks.CLUTCH)
				.add(AllBlocks.GEARSHIFT)
				.add(AllBlocks.ENCASED_CHAIN_DRIVE)
				.add(AllBlocks.ADJUSTABLE_CHAIN_GEARSHIFT)
				.add(AllBlocks.CHAIN_CONVEYOR)
				.add(AllBlocks.SEQUENCED_GEARSHIFT)
				.add(AllBlocks.ROTATION_SPEED_CONTROLLER);

		HELPER.addToTag(KINETIC_SOURCES)
				.add(AllBlocks.HAND_CRANK)
				.add(AllBlocks.COPPER_VALVE_HANDLE)
				.add(AllBlocks.WATER_WHEEL)
				.add(AllBlocks.LARGE_WATER_WHEEL)
				.add(AllBlocks.WINDMILL_BEARING)
				.add(AllBlocks.STEAM_ENGINE)
				.add(AllBlocks.CREATIVE_MOTOR);

		HELPER.addToTag(TRAIN_RELATED)
				.add(AllBlocks.TRACK)
				.add(AllBlocks.TRACK_STATION)
				.add(AllBlocks.TRACK_SIGNAL)
				.add(AllBlocks.TRACK_OBSERVER)
				.add(AllBlocks.TRAIN_CONTROLS)
				.add(AllItems.SCHEDULE)
				.add(AllBlocks.RAILWAY_CASING);

		HELPER.addToTag(KINETIC_APPLIANCES)
				.add(AllBlocks.MILLSTONE)
				.add(AllBlocks.TURNTABLE)
				.add(AllBlocks.ENCASED_FAN)
				.add(AllBlocks.CUCKOO_CLOCK)
				.add(AllBlocks.MECHANICAL_PRESS)
				.add(AllBlocks.MECHANICAL_MIXER)
				.add(AllBlocks.MECHANICAL_CRAFTER)
				.add(AllBlocks.MECHANICAL_DRILL)
				.add(AllBlocks.MECHANICAL_SAW)
				.add(AllBlocks.DEPLOYER)
				.add(AllBlocks.MECHANICAL_PUMP)
				.add(AllBlocks.MECHANICAL_ARM)
				.add(AllBlocks.MECHANICAL_PISTON)
				.add(AllBlocks.ROPE_PULLEY)
				.add(AllBlocks.ELEVATOR_PULLEY)
				.add(AllBlocks.MECHANICAL_BEARING)
				.add(AllBlocks.GANTRY_SHAFT)
				.add(AllBlocks.GANTRY_CARRIAGE)
				.add(AllBlocks.CLOCKWORK_BEARING)
				.add(AllBlocks.DISPLAY_BOARD)
				.add(AllBlocks.CRUSHING_WHEEL);

		HELPER.addToTag(FLUIDS)
				.add(AllBlocks.FLUID_PIPE)
				.add(AllBlocks.MECHANICAL_PUMP)
				.add(AllBlocks.FLUID_VALVE)
				.add(AllBlocks.SMART_FLUID_PIPE)
				.add(AllBlocks.HOSE_PULLEY)
				.add(AllBlocks.ITEM_DRAIN)
				.add(AllBlocks.SPOUT)
				.add(AllBlocks.PORTABLE_FLUID_INTERFACE)
				.add(AllBlocks.FLUID_TANK)
				.add(AllBlocks.CREATIVE_FLUID_TANK);

		HELPER.addToTag(ARM_TARGETS)
				.add(AllBlocks.TRACK_STATION)
				.add(AllBlocks.MECHANICAL_ARM)
				.add(AllItems.BELT_CONNECTOR)
				.add(AllBlocks.CHUTE)
				.add(AllBlocks.DEPOT)
				.add(AllBlocks.WEIGHTED_EJECTOR)
				.add(AllBlocks.BASIN)
				.add(AllBlocks.ANDESITE_FUNNEL)
				.add(AllBlocks.BRASS_FUNNEL)
				.add(AllBlocks.MECHANICAL_CRAFTER)
				.add(AllBlocks.MILLSTONE)
				.add(AllBlocks.DEPLOYER)
				.add(AllBlocks.MECHANICAL_SAW)
				.add(AllBlocks.BLAZE_BURNER)
				.add(AllBlocks.CRUSHING_WHEEL);

		itemHelper.addToTag(ARM_TARGETS)
				.add(Blocks.COMPOSTER)
				.add(Blocks.JUKEBOX)
				.add(Blocks.CAMPFIRE)
				.add(Blocks.SOUL_CAMPFIRE)
				.add(Blocks.RESPAWN_ANCHOR);

		HELPER.addToTag(LOGISTICS)
				.add(AllItems.BELT_CONNECTOR)
				.add(AllItems.FILTER)
				.add(AllItems.ATTRIBUTE_FILTER)
				.add(AllBlocks.CHUTE)
				.add(AllBlocks.SMART_CHUTE)
				.add(AllBlocks.ITEM_VAULT)
				.add(AllBlocks.DEPOT)
				.add(AllBlocks.WEIGHTED_EJECTOR)
				.add(AllBlocks.MECHANICAL_ARM)
				.add(AllBlocks.ANDESITE_FUNNEL)
				.add(AllBlocks.BRASS_FUNNEL)
				.add(AllBlocks.ANDESITE_TUNNEL)
				.add(AllBlocks.BRASS_TUNNEL)
				.add(AllBlocks.SMART_OBSERVER)
				.add(AllBlocks.THRESHOLD_SWITCH)
				.add(AllBlocks.CREATIVE_CRATE)
				.add(AllBlocks.PORTABLE_STORAGE_INTERFACE);

		HELPER.addToTag(DECORATION)
				.add(AllBlocks.ORANGE_NIXIE_TUBE)
				.add(AllBlocks.DISPLAY_BOARD)
				.add(AllBlocks.CUCKOO_CLOCK)
				.add(AllBlocks.METAL_GIRDER)
				.add(AllBlocks.ANDESITE_CASING)
				.add(AllBlocks.BRASS_CASING)
				.add(AllBlocks.COPPER_CASING)
				.add(AllBlocks.RAILWAY_CASING);

		HELPER.addToTag(CREATIVE)
				.add(AllBlocks.CREATIVE_CRATE)
				.add(AllBlocks.CREATIVE_FLUID_TANK)
				.add(AllBlocks.CREATIVE_MOTOR);

		HELPER.addToTag(SAILS)
				.add(AllBlocks.SAIL)
				.add(AllBlocks.SAIL_FRAME);

		itemHelper.addToTag(SAILS)
				.add(Blocks.WHITE_WOOL);

		HELPER.addToTag(REDSTONE)
				.add(AllBlocks.SMART_OBSERVER)
				.add(AllBlocks.THRESHOLD_SWITCH)
				.add(AllBlocks.ORANGE_NIXIE_TUBE)
				.add(AllBlocks.REDSTONE_CONTACT)
				.add(AllBlocks.ANALOG_LEVER)
				.add(AllBlocks.REDSTONE_LINK)
				.add(AllBlocks.PULSE_EXTENDER)
				.add(AllBlocks.PULSE_REPEATER)
				.add(AllBlocks.PULSE_TIMER)
				.add(AllBlocks.POWERED_LATCH)
				.add(AllBlocks.POWERED_TOGGLE_LATCH)
				.add(AllBlocks.ROSE_QUARTZ_LAMP);

		HELPER.addToTag(MOVEMENT_ANCHOR)
				.add(AllBlocks.TRACK_STATION)
				.add(AllBlocks.MECHANICAL_PISTON)
				.add(AllBlocks.WINDMILL_BEARING)
				.add(AllBlocks.MECHANICAL_BEARING)
				.add(AllBlocks.CLOCKWORK_BEARING)
				.add(AllBlocks.ROPE_PULLEY)
				.add(AllBlocks.ELEVATOR_PULLEY)
				.add(AllBlocks.GANTRY_CARRIAGE)
				.add(AllBlocks.CART_ASSEMBLER);

		HELPER.addToTag(CONTRAPTION_ASSEMBLY)
				.add(AllBlocks.LINEAR_CHASSIS)
				.add(AllBlocks.SECONDARY_LINEAR_CHASSIS)
				.add(AllBlocks.RADIAL_CHASSIS)
				.add(AllItems.SUPER_GLUE)
				.add(AllBlocks.STICKER);

		itemHelper.addToTag(CONTRAPTION_ASSEMBLY)
				.add(Blocks.SLIME_BLOCK)
				.add(Blocks.HONEY_BLOCK);

		HELPER.addToTag(HIGH_LOGISTICS)
				.add(AllBlocks.PACKAGER)
				.add(AllBlocks.STOCK_LINK)
				.add(AllBlocks.STOCK_TICKER)
				.add(AllBlocks.PACKAGE_FROGPORT)
				.add(AllBlocks.PACKAGE_POSTBOXES.get(DyeColor.WHITE))
				.add(AllBlocks.REDSTONE_REQUESTER)
				.add(AllBlocks.TABLE_CLOTHS.get(DyeColor.RED))
				.add(AllBlocks.FACTORY_GAUGE)
				.add(AllBlocks.REPACKAGER)
				.add(AllItems.PACKAGE_FILTER);

		HELPER.addToTag(CONTRAPTION_ACTOR)
				.add(AllBlocks.TRAIN_CONTROLS)
				.add(AllBlocks.MECHANICAL_HARVESTER)
				.add(AllBlocks.MECHANICAL_PLOUGH)
				.add(AllBlocks.MECHANICAL_DRILL)
				.add(AllBlocks.MECHANICAL_SAW)
				.add(AllBlocks.DEPLOYER)
				.add(AllBlocks.PORTABLE_STORAGE_INTERFACE)
				.add(AllBlocks.PORTABLE_FLUID_INTERFACE)
				.add(AllBlocks.MECHANICAL_BEARING)
				.add(AllBlocks.ANDESITE_FUNNEL)
				.add(AllBlocks.BRASS_FUNNEL)
				.add(AllBlocks.SEATS.get(DyeColor.WHITE))
				.add(AllBlocks.CONTRAPTION_CONTROLS)
				.add(AllBlocks.REDSTONE_CONTACT);

		itemHelper.addToTag(CONTRAPTION_ACTOR)
				.add(Blocks.BELL)
				.add(Blocks.DISPENSER)
				.add(Blocks.DROPPER);

		HELPER.addToTag(DISPLAY_SOURCES)
				.add(AllBlocks.TRACK_OBSERVER)
				.add(AllBlocks.TRACK_STATION)
				.add(AllBlocks.FACTORY_GAUGE)
				.add(AllBlocks.SEATS.get(DyeColor.WHITE))
				.add(AllBlocks.DEPOT)
				.add(AllBlocks.ORANGE_NIXIE_TUBE)
				.add(AllBlocks.THRESHOLD_SWITCH)
				.add(AllBlocks.SMART_OBSERVER)
				.add(AllBlocks.ANDESITE_TUNNEL)
				.add(AllBlocks.DISPLAY_LINK)
				.add(AllBlocks.BRASS_TUNNEL)
				.add(AllBlocks.CUCKOO_CLOCK)
				.add(AllBlocks.STRESSOMETER)
				.add(AllBlocks.SPEEDOMETER)
				.add(AllBlocks.FLUID_TANK)
				.add(AllItems.BELT_CONNECTOR);

		itemHelper.addToTag(DISPLAY_SOURCES)
				.add(Blocks.ENCHANTING_TABLE)
				.add(Blocks.RESPAWN_ANCHOR)
				.add(Blocks.COMMAND_BLOCK)
				.add(Blocks.TARGET);

		HELPER.addToTag(THRESHOLD_SWITCH_TARGETS)
			.add(AllBlocks.ROPE_PULLEY)
			.add(AllBlocks.ITEM_VAULT)
			.add(AllBlocks.FLUID_TANK);

		itemHelper.addToTag(THRESHOLD_SWITCH_TARGETS)
			.add(Blocks.CHEST)
			.add(Blocks.BARREL);

		HELPER.addToTag(DISPLAY_TARGETS)
				.add(AllBlocks.ORANGE_NIXIE_TUBE)
				.add(AllBlocks.DISPLAY_BOARD)
				.add(AllBlocks.DISPLAY_LINK);

		itemHelper.addToTag(DISPLAY_TARGETS)
				.add(Blocks.OAK_SIGN)
				.add(Blocks.LECTERN);
	}

}
