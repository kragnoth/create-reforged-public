package com.simibubi.create.compat.jade;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum BacktankJadeProvider implements IServerDataProvider<BlockAccessor> {
	INSTANCE;

	private static final Identifier UID = Create.asResource("backtank");

	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) {
		if (accessor.getBlockEntity() instanceof BacktankBlockEntity backtank)
			data.putInt("BacktankAir", backtank.getAirLevel());
	}

	@Override
	public Identifier getUid() {
		return UID;
	}

	public enum Client implements IBlockComponentProvider {
		INSTANCE;

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			CompoundTag data = accessor.getServerData();
			if (data.contains("BacktankAir"))
				tooltip.add(Component.translatable("create.jade.air", data.getIntOr("BacktankAir", 0)));
		}

		@Override
		public Identifier getUid() {
			return UID;
		}
	}
}
