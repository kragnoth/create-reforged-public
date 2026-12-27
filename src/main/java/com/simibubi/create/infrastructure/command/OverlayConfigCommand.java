package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.equipment.goggles.GoggleConfigScreen;
import com.simibubi.create.infrastructure.config.CClient;

import net.createmod.catnip.api.client.gui.ScreenOpener;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class OverlayConfigCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("overlay")
			.then(Commands.literal("reset")
				.executes(ctx -> {
					CClient.OVERLAY_OFFSET_X.set(0);
					CClient.OVERLAY_OFFSET_Y.set(0);
					CClient.SPEC.save();

					ctx.getSource().sendSuccess(() -> Component.literal("Create Goggle Overlay has been reset to default position"), true);
					return Command.SINGLE_SUCCESS;
				})
			)
			.executes(ctx -> {
				ScreenOpener.open(new GoggleConfigScreen());
				return Command.SINGLE_SUCCESS;
			});

	}
}
