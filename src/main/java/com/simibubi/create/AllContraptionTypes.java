package com.simibubi.create;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.contraptions.piston.PistonContraption;
import com.simibubi.create.content.contraptions.pulley.PulleyContraption;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.contraptions.bearing.ClockworkContraption;
import com.simibubi.create.content.contraptions.bearing.StabilizedContraption;
import com.simibubi.create.content.contraptions.gantry.GantryContraption;
import com.simibubi.create.content.contraptions.elevator.ElevatorContraption;
public class AllContraptionTypes {
	public static final Map<String, Supplier<ContraptionType>> BY_LEGACY_NAME = new HashMap<>();

	public static final DeferredRegister<ContraptionType> REGISTER =
		DeferredRegister.create(CreateRegistries.CONTRAPTION_TYPE, Create.ID);

	public static final DeferredHolder<ContraptionType, ContraptionType> BEARING =
		register("bearing", BearingContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> PISTON =
		register("piston", PistonContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> PULLEY =
		register("pulley", PulleyContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> CLOCKWORK =
		register("clockwork", ClockworkContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> STABILIZED =
		register("stabilized", StabilizedContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> MOUNTED =
		register("mounted", MountedContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> ELEVATOR =
		register("elevator", ElevatorContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> GANTRY =
		register("gantry", GantryContraption::new);
	public static final DeferredHolder<ContraptionType, ContraptionType> CARRIAGE =
		register("carriage", com.simibubi.create.content.trains.entity.CarriageContraption::new);

	private static DeferredHolder<ContraptionType, ContraptionType> register(String name,
		Supplier<? extends Contraption> factory) {
		DeferredHolder<ContraptionType, ContraptionType> holder =
			REGISTER.register(name, () -> new ContraptionType(factory));
		BY_LEGACY_NAME.put(name, holder);
		return holder;
	}

	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
