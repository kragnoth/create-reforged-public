package com.simibubi.create.compat.catnip;

import net.createmod.catnip.impl.command.argument.ConfigIdArgument;
import net.createmod.catnip.impl.command.argument.ConfigPathArgument;
import net.createmod.catnip.impl.command.argument.ModIdArgument;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CatnipArgumentTypes {
	private static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPES =
		DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, "catnip");

	static {
		ARGUMENT_TYPES.register("mod_id", () -> ArgumentTypeInfos.registerByClass(ModIdArgument.class,
			SingletonArgumentInfo.contextFree(ModIdArgument::modId)));
		ARGUMENT_TYPES.register("config_id", () -> ArgumentTypeInfos.registerByClass(ConfigIdArgument.class,
			SingletonArgumentInfo.contextFree(ConfigIdArgument::configId)));
		ARGUMENT_TYPES.register("config_path", () -> ArgumentTypeInfos.registerByClass(ConfigPathArgument.class,
			SingletonArgumentInfo.contextFree(ConfigPathArgument::path)));
	}

	private CatnipArgumentTypes() {
	}

	public static void register(IEventBus modEventBus) {
		ARGUMENT_TYPES.register(modEventBus);
	}
}
