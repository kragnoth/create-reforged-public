package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.simibubi.create.Create;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Create.ID)
public class AllCommands {

	@SubscribeEvent
	static void registerCommands(RegisterCommandsEvent event) {
		register(event.getDispatcher());
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralCommandNode<CommandSourceStack> util = Commands.literal("util")
			.then(ReplaceInCommandBlocksCommand.register())
			.build();

		LiteralCommandNode<CommandSourceStack> createRoot = dispatcher.register(Commands.literal("create")
			.then(DumpRailwaysCommand.register())
			.then(DebugInfoCommand.register())
			.then(HighlightCommand.register())
			.then(PassengerCommand.register())
			.then(CouplingCommand.register())
			.then(CloneCommand.register())
			.then(TrainCommand.register())
			.then(GlueCommand.register())
			.then(util));
		createRoot.addChild(Commands.literal("u")
			.redirect(util)
			.build());

		if (dispatcher.getRoot()
			.getChild("c") instanceof LiteralCommandNode<CommandSourceStack> shortcut)
			createRoot.getChildren()
				.forEach(shortcut::addChild);
		else {
			var builder = Commands.literal("c");
			createRoot.getChildren()
				.forEach(builder::then);
			dispatcher.register(builder);
		}
	}

}
