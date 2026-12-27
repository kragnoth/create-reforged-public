package com.simibubi.create.compat.jade;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum FilterJadeProvider implements IBlockComponentProvider {
	INSTANCE;

	private static final Identifier UID = Create.asResource("filter");

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		FilteringBehaviour filtering = BlockEntityBehaviour.get(accessor.getBlockEntity(), FilteringBehaviour.TYPE);
		if (filtering == null || !filtering.isActive())
			return;
		ItemStack filter = filtering.getFilter(accessor.getSide());
		if (!filter.isEmpty())
			tooltip.add(Component.translatable("create.jade.filter", filter.getHoverName()));
	}

	@Override
	public Identifier getUid() {
		return UID;
	}
}
