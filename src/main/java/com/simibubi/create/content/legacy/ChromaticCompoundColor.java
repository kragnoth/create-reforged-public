package com.simibubi.create.content.legacy;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;

import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public record ChromaticCompoundColor(int layer) implements ItemTintSource {

	public static final MapCodec<ChromaticCompoundColor> CODEC = Codec.INT.fieldOf("layer")
		.xmap(ChromaticCompoundColor::new, ChromaticCompoundColor::layer);

	@SubscribeEvent
	public static void register(RegisterColorHandlersEvent.ItemTintSources event) {
		event.register(Create.asResource("chromatic_compound"), CODEC);
	}

	@Override
	public MapCodec<? extends ItemTintSource> type() {
		return CODEC;
	}

	@Override
	public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return -1;
		float pt = AnimationTickHolder.getPartialTicks();
		float progress = (float) ((mc.player.getViewYRot(pt)) / 180 * Math.PI) + (AnimationTickHolder.getRenderTime() / 10f);
		if (layer == 0)
			return Color.mixColors(
				ARGB.color(110, 87, 115),
				ARGB.color(107, 48, 116),
				(Mth.sin(progress) + 1) / 2
			);
		if (layer == 1)
			return Color.mixColors(
				ARGB.color(212, 93, 121),
				ARGB.color(110, 87, 115),
				(Mth.sin((float) (progress + Math.PI)) + 1) / 2
			);
		if (layer == 2)
			return Color.mixColors(
				ARGB.color(234, 144, 133),
				ARGB.color(212, 93, 121),
				(Mth.sin((float) (progress * 1.5f + Math.PI)) + 1) / 2
			);
		return -1;
	}
}
