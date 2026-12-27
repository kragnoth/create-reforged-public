package com.simibubi.create.foundation.advancement;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class CreateAdvancement {

	private final String id;
	private final @Nullable Supplier<PlayerTrigger> builtinTrigger;

	CreateAdvancement(String id, @Nullable Supplier<PlayerTrigger> builtinTrigger) {
		this.id = id;
		this.builtinTrigger = builtinTrigger;
	}

	public boolean isAlreadyAwardedTo(@Nullable Player player) {
		if (!(player instanceof ServerPlayer sp))
			return true;
		AdvancementHolder advancement = sp.level()
			.getServer()
			.getAdvancements()
			.get(Create.asResource(id));
		if (advancement == null)
			return true;
		return sp.getAdvancements()
			.getOrStartProgress(advancement)
			.isDone();
	}

	public void awardTo(@Nullable Player player) {
		if (!(player instanceof ServerPlayer sp))
			return;
		if (builtinTrigger == null)
			throw new UnsupportedOperationException(
				"Advancement " + id + " uses external Triggers, it cannot be awarded directly");
		builtinTrigger.get()
			.trigger(sp);
	}

}
