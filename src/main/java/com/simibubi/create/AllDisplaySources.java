package com.simibubi.create;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.redstone.displayLink.source.AccumulatedItemCountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.BoilerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.CurrentFloorDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.DeathCounterDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.EnchantPowerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.EntityNameDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FillLevelDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FluidAmountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.FluidListDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemCountDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemListDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemNameDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ItemThroughputDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.KineticSpeedDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.KineticStressDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.NixieTubeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.PackageAddressDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.RedstonePowerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ScoreboardDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.StopWatchDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.TimeOfDayDisplaySource;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.redstone.displayLink.source.FactoryGaugeDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.StationSummaryDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.TrainStatusDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ObservedTrainNameSource;
public class AllDisplaySources {
	public static final DeferredRegister<DisplaySource> REGISTER =
		DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, Create.ID);

	public static final DeferredHolder<DisplaySource, DeathCounterDisplaySource> DEATH_COUNT =
		REGISTER.register("death_count", DeathCounterDisplaySource::new);
	public static final DeferredHolder<DisplaySource, ScoreboardDisplaySource> SCOREBOARD =
		REGISTER.register("scoreboard", ScoreboardDisplaySource::new);
	public static final DeferredHolder<DisplaySource, EnchantPowerDisplaySource> ENCHANT_POWER =
		REGISTER.register("enchant_power", EnchantPowerDisplaySource::new);
	public static final DeferredHolder<DisplaySource, RedstonePowerDisplaySource> REDSTONE_POWER =
		REGISTER.register("redstone_power", RedstonePowerDisplaySource::new);
	public static final DeferredHolder<DisplaySource, NixieTubeDisplaySource> NIXIE_TUBE =
		REGISTER.register("nixie_tube", NixieTubeDisplaySource::new);
	public static final DeferredHolder<DisplaySource, ItemNameDisplaySource> ITEM_NAMES =
		REGISTER.register("item_names", ItemNameDisplaySource::new);
	public static final DeferredHolder<DisplaySource, BoilerDisplaySource> BOILER =
		REGISTER.register("boiler", BoilerDisplaySource::new);
	public static final DeferredHolder<DisplaySource, StationSummaryDisplaySource> STATION_SUMMARY =
		REGISTER.register("station_summary", StationSummaryDisplaySource::new);
	public static final DeferredHolder<DisplaySource, TrainStatusDisplaySource> TRAIN_STATUS =
		REGISTER.register("train_status", TrainStatusDisplaySource::new);
	public static final DeferredHolder<DisplaySource, CurrentFloorDisplaySource> CURRENT_FLOOR =
		REGISTER.register("current_floor", CurrentFloorDisplaySource::new);
	public static final DeferredHolder<DisplaySource, FactoryGaugeDisplaySource> GAUGE_STATUS =
		REGISTER.register("gauge_status", FactoryGaugeDisplaySource::new);
	public static final DeferredHolder<DisplaySource, FillLevelDisplaySource> FILL_LEVEL =
		REGISTER.register("fill_level", FillLevelDisplaySource::new);
	public static final DeferredHolder<DisplaySource, EntityNameDisplaySource> ENTITY_NAME =
		REGISTER.register("entity_name", EntityNameDisplaySource::new);
	public static final DeferredHolder<DisplaySource, TimeOfDayDisplaySource> TIME_OF_DAY =
		REGISTER.register("time_of_day", TimeOfDayDisplaySource::new);
	public static final DeferredHolder<DisplaySource, StopWatchDisplaySource> STOPWATCH =
		REGISTER.register("stopwatch", StopWatchDisplaySource::new);
	public static final DeferredHolder<DisplaySource, KineticSpeedDisplaySource> KINETIC_SPEED =
		REGISTER.register("kinetic_speed", KineticSpeedDisplaySource::new);
	public static final DeferredHolder<DisplaySource, KineticStressDisplaySource> KINETIC_STRESS =
		REGISTER.register("kinetic_stress", KineticStressDisplaySource::new);
	public static final DeferredHolder<DisplaySource, AccumulatedItemCountDisplaySource> ACCUMULATE_ITEMS =
		REGISTER.register("accumulate_items", AccumulatedItemCountDisplaySource::new);
	public static final DeferredHolder<DisplaySource, ItemThroughputDisplaySource> ITEM_THROUGHPUT =
		REGISTER.register("item_throughput", ItemThroughputDisplaySource::new);
	public static final DeferredHolder<DisplaySource, ItemCountDisplaySource> COUNT_ITEMS =
		REGISTER.register("count_items", ItemCountDisplaySource::new);
	public static final DeferredHolder<DisplaySource, ItemListDisplaySource> LIST_ITEMS =
		REGISTER.register("list_items", ItemListDisplaySource::new);
	public static final DeferredHolder<DisplaySource, FluidAmountDisplaySource> COUNT_FLUIDS =
		REGISTER.register("count_fluids", FluidAmountDisplaySource::new);
	public static final DeferredHolder<DisplaySource, FluidListDisplaySource> LIST_FLUIDS =
		REGISTER.register("list_fluids", FluidListDisplaySource::new);
	public static final DeferredHolder<DisplaySource, PackageAddressDisplaySource> READ_PACKAGE_ADDRESS =
		REGISTER.register("read_package_address", PackageAddressDisplaySource::new);

	public static final DeferredHolder<DisplaySource, ObservedTrainNameSource> OBSERVED_TRAIN_NAME =
		REGISTER.register("observed_train_name", ObservedTrainNameSource::new);
	public static final Map<String, Supplier<? extends DisplaySource>> LEGACY_NAMES = new HashMap<>();

	static {
		LEGACY_NAMES.put("death_count_display_source", DEATH_COUNT);
		LEGACY_NAMES.put("scoreboard_display_source", SCOREBOARD);
		LEGACY_NAMES.put("enchant_power_display_source", ENCHANT_POWER);
		LEGACY_NAMES.put("redstone_power_display_source", REDSTONE_POWER);
		LEGACY_NAMES.put("nixie_tube_source", NIXIE_TUBE);
		LEGACY_NAMES.put("belt_source_combine_item_names", ITEM_NAMES);
		LEGACY_NAMES.put("cuckoo_clock_source_time_of_day", TIME_OF_DAY);
		LEGACY_NAMES.put("cuckoo_clock_source_stop_watch", STOPWATCH);
		LEGACY_NAMES.put("speedometer_source_kinetic_speed", KINETIC_SPEED);
		LEGACY_NAMES.put("stressometer_source_kinetic_stress", KINETIC_STRESS);
		LEGACY_NAMES.put("fluid_tank_source_boiler_status", BOILER);
		LEGACY_NAMES.put("track_station_source_station_summary", STATION_SUMMARY);
		LEGACY_NAMES.put("track_station_source_train_status", TRAIN_STATUS);
		LEGACY_NAMES.put("elevator_contact_source_current_floor", CURRENT_FLOOR);
		LEGACY_NAMES.put("andesite_tunnel_source_accumulate_items", ACCUMULATE_ITEMS);
		LEGACY_NAMES.put("andesite_tunnel_source_item_throughput", ITEM_THROUGHPUT);
		LEGACY_NAMES.put("brass_tunnel_source_accumulate_items", ACCUMULATE_ITEMS);
		LEGACY_NAMES.put("brass_tunnel_source_item_throughput", ITEM_THROUGHPUT);
		LEGACY_NAMES.put("factory_gauge_source_gauge_status", GAUGE_STATUS);
		LEGACY_NAMES.put("content_observer_source_count_items", COUNT_ITEMS);
		LEGACY_NAMES.put("content_observer_source_list_items", LIST_ITEMS);
		LEGACY_NAMES.put("content_observer_source_count_fluids", COUNT_FLUIDS);
		LEGACY_NAMES.put("content_observer_source_list_fluids", LIST_FLUIDS);
		LEGACY_NAMES.put("stockpile_switch_source_fill_level", FILL_LEVEL);
		LEGACY_NAMES.put("depot_source_combine_item_names", ITEM_NAMES);
		LEGACY_NAMES.put("weighted_ejector_source_combine_item_names", ITEM_NAMES);
		for (DyeColor color : DyeColor.values())
			LEGACY_NAMES.put(color.getSerializedName() + "_seat_source_entity_name", ENTITY_NAME);
	}

	public static void registerDefaults() {
		DisplaySource.BY_BLOCK.add(Blocks.RESPAWN_ANCHOR, DEATH_COUNT.get());
		DisplaySource.BY_BLOCK_ENTITY.add(BlockEntityType.COMMAND_BLOCK, SCOREBOARD.get());
		DisplaySource.BY_BLOCK_ENTITY.add(BlockEntityType.ENCHANTING_TABLE, ENCHANT_POWER.get());
		DisplaySource.BY_BLOCK.add(Blocks.TARGET, REDSTONE_POWER.get());
		DisplaySource.BY_BLOCK_ENTITY.add(AllBlockEntityTypes.NIXIE_TUBE.get(), NIXIE_TUBE.get());

		add("belt", ITEM_NAMES);
		add("depot", ITEM_NAMES);
		add("weighted_ejector", ITEM_NAMES);
		add("cuckoo_clock", TIME_OF_DAY, STOPWATCH);
		add("speedometer", KINETIC_SPEED);
		add("stressometer", KINETIC_STRESS);
		add("fluid_tank", BOILER);
		add("track_station", STATION_SUMMARY, TRAIN_STATUS);
		add("elevator_contact", CURRENT_FLOOR);
		add("andesite_tunnel", ACCUMULATE_ITEMS, ITEM_THROUGHPUT);
		add("brass_tunnel", ACCUMULATE_ITEMS, ITEM_THROUGHPUT);
		add("content_observer", COUNT_ITEMS, LIST_ITEMS, COUNT_FLUIDS, LIST_FLUIDS, READ_PACKAGE_ADDRESS);
		add("factory_gauge", GAUGE_STATUS);
		add("stockpile_switch", FILL_LEVEL);
		add("track_observer", OBSERVED_TRAIN_NAME);
		for (DyeColor color : DyeColor.values())
			add(color.getSerializedName() + "_seat", ENTITY_NAME);
	}

	@SafeVarargs
	private static void add(String blockId, Supplier<? extends DisplaySource>... sources) {
		Block block = BuiltInRegistries.BLOCK.getOptional(Create.asResource(blockId))
			.orElse(null);
		if (block == null)
			return;
		for (Supplier<? extends DisplaySource> source : sources)
			DisplaySource.BY_BLOCK.add(block, source.get());
	}

	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
