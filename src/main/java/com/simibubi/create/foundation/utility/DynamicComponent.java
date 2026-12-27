package com.simibubi.create.foundation.utility;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.simibubi.create.Create;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class DynamicComponent {

	private Component rawCustomText;
	private Component parsedCustomText;

	public void displayCustomText(Level level, BlockPos pos, Component text) {
		if (text == null)
			return;
		rawCustomText = text;
		parsedCustomText = parseCustomText(level, pos, text);
	}

	public boolean sameAs(Component text) {
		return isValid() && rawCustomText.equals(text);
	}

	public boolean isValid() {
		return parsedCustomText != null && rawCustomText != null;
	}

	public String resolve() {
		return parsedCustomText.getString();
	}

	public MutableComponent get() {
		return parsedCustomText == null ? Component.empty() : parsedCustomText.copy();
	}

	public void read(ValueInput nbt) {
		rawCustomText = nbt.read("RawCustomText", ComponentSerialization.CODEC)
			.orElse(null);
		parsedCustomText = nbt.read("CustomText", ComponentSerialization.CODEC)
			.orElse(null);
	}

	public void write(ValueOutput nbt) {
		if (!isValid())
			return;
		nbt.store("RawCustomText", ComponentSerialization.CODEC, rawCustomText);
		nbt.store("CustomText", ComponentSerialization.CODEC, parsedCustomText);
	}

	public static Component parseCustomText(Level level, BlockPos pos, Component customText) {
		if (!(level instanceof ServerLevel serverLevel))
			return null;
		try {
			return ComponentUtils.resolve(ResolutionContext.create(getCommandSource(serverLevel, pos)), customText);
		} catch (CommandSyntaxException e) {
			return null;
		}
	}

	public static CommandSourceStack getCommandSource(ServerLevel level, BlockPos pos) {
		return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(pos), Vec2.ZERO, level,
			LevelBasedPermissionSet.GAMEMASTER, Create.ID, Component.literal(Create.ID), level.getServer(), null);
	}

}
