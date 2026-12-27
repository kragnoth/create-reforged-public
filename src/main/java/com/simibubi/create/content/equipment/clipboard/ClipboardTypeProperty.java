package com.simibubi.create.content.equipment.clipboard;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public record ClipboardTypeProperty() implements SelectItemModelProperty<ClipboardType> {

	public static final SelectItemModelProperty.Type<ClipboardTypeProperty, ClipboardType> TYPE =
		SelectItemModelProperty.Type.create(MapCodec.unit(new ClipboardTypeProperty()), ClipboardType.CODEC);

	@Override
	public @Nullable ClipboardType get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
		int seed, ItemDisplayContext context) {
		return stack.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT.get(), ClipboardContent.EMPTY)
			.type();
	}

	@Override
	public SelectItemModelProperty.Type<ClipboardTypeProperty, ClipboardType> type() {
		return TYPE;
	}

	@Override
	public Codec<ClipboardType> valueCodec() {
		return ClipboardType.CODEC;
	}

	@SubscribeEvent
	static void register(RegisterSelectItemModelPropertyEvent event) {
		event.register(Create.asResource("clipboard_type"), TYPE);
	}
}
