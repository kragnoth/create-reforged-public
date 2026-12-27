package com.simibubi.create.content.kinetics.gauge;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.createmod.catnip.api.theme.Color;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class GaugeBlockEntity extends KineticBlockEntity {

	public float dialTarget;
	public float dialState;
	public float prevDialState;
	public int color;

	public GaugeBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
	}

	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		compound.putFloat("Value", dialTarget);
		compound.putInt("Color", color);
		super.write(compound, clientPacket);
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		dialTarget = compound.getFloatOr("Value", 0);
		color = compound.getIntOr("Color", 0);
		super.read(compound, clientPacket);
	}

	@Override
	public void tick() {
		super.tick();
		tickDial();
	}

	public void tickDial() {
		if (level == null)
			return;
		prevDialState = dialState;
		dialState += (dialTarget - dialState) * .125f;
		if (dialState > 1 && level.getRandom()
			.nextFloat() < 1 / 2f)
			dialState -= (dialState - 1) * level.getRandom()
				.nextFloat();
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		CreateLang.translate("gui.gauge.info_header")
			.forGoggles(tooltip);
		return true;
	}

	public static int mixColors(int color1, int color2, float w) {
		return Color.mixColors(color1, color2, Math.max(0, Math.min(1, w)));
	}

	static String fmt(float value) {
		return value == (long) value ? String.valueOf((long) value)
			: String.format(java.util.Locale.ROOT, "%.1f", value);
	}

}
