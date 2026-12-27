package com.simibubi.create.infrastructure.command;

import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.debugInfo.ServerDebugInfoPacket;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public class DebugInfoCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return literal("debuginfo").executes(ctx -> {
			CommandSourceStack source = ctx.getSource();
			ServerPlayer player = source.getPlayerOrException();

			CreateLang.translate("command.debuginfo.sending")
				.sendChat(player);
			PacketDistributor.sendToPlayer(player, new ServerDebugInfoPacket(player));
			return Command.SINGLE_SUCCESS;
		});
	}
}
