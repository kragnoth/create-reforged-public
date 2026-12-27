package com.simibubi.create.compat.jade;

import com.simibubi.create.Create;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum BlazeBurnerJadeProvider implements IServerDataProvider<BlockAccessor> {
	INSTANCE;

	private static final Identifier UID = Create.asResource("blaze_burner");

	@Override
	public void appendServerData(CompoundTag data, BlockAccessor accessor) {
		if (!(accessor.getBlockEntity() instanceof BlazeBurnerBlockEntity burner))
			return;
		if (burner.isCreative()) {
			data.putBoolean("BurnerCreative", true);
			return;
		}
		if (burner.getActiveFuel() == FuelType.NONE)
			return;
		data.putInt("BurnerTicks", burner.getRemainingBurnTime());
		data.putBoolean("BurnerSpecial", burner.getActiveFuel() == FuelType.SPECIAL);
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
			if (data.getBooleanOr("BurnerCreative", false)) {
				tooltip.add(Component.translatable("create.jade.burning", "\u221e"));
				return;
			}
			int ticks = data.getIntOr("BurnerTicks", 0);
			if (ticks <= 0)
				return;
			String time = StringUtil.formatTickDuration(ticks, accessor.getLevel().tickRateManager().tickrate());
			tooltip.add(Component.translatable("create.jade.burning", Component.literal(time)
				.withStyle(data.getBooleanOr("BurnerSpecial", false) ? ChatFormatting.AQUA : ChatFormatting.GOLD)));
		}

		@Override
		public Identifier getUid() {
			return UID;
		}
	}
}
