package com.simibubi.create.compat.jade;

import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.placard.PlacardBlockEntity;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum PlacardJadeProvider implements IBlockComponentProvider {
	INSTANCE;

	private static final Identifier UID = Create.asResource("placard");

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		if (!(accessor.getBlockEntity() instanceof PlacardBlockEntity placard))
			return;
		ItemStack held = placard.getHeldItem();
		if (!held.isEmpty())
			tooltip.add(held.getHoverName());
	}

	@Override
	public Identifier getUid() {
		return UID;
	}
}
