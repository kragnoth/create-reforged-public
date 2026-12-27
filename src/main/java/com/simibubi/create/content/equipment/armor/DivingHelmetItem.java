package com.simibubi.create.content.equipment.armor;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

@EventBusSubscriber(modid = Create.ID)
public class DivingHelmetItem extends Item {
	public static final EquipmentSlot SLOT = EquipmentSlot.HEAD;

	public static final AttributeModifier SPEED_MODIFIER = new AttributeModifier(
		Create.asResource("diving_helmet_mining_speed"), 4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

	public DivingHelmetItem(Properties properties) {
		super(properties);
	}

	public static ItemAttributeModifiers createAttributeModifiers(ArmorMaterial material) {
		return new ItemAttributeModifiers(ImmutableList.<ItemAttributeModifiers.Entry>builder()
			.addAll(material.createAttributes(ArmorType.HELMET)
				.modifiers())
			.add(new ItemAttributeModifiers.Entry(Attributes.SUBMERGED_MINING_SPEED, SPEED_MODIFIER,
				EquipmentSlotGroup.HEAD))
			.build());
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		if (enchantment.is(Enchantments.AQUA_AFFINITY))
			return false;
		return super.supportsEnchantment(stack, enchantment);
	}

	public static boolean isWornBy(Entity entity) {
		return !getWornItem(entity).isEmpty();
	}

	public static ItemStack getWornItem(Entity entity) {
		if (!(entity instanceof LivingEntity livingEntity))
			return ItemStack.EMPTY;
		ItemStack stack = livingEntity.getItemBySlot(SLOT);
		if (!(stack.getItem() instanceof DivingHelmetItem))
			return ItemStack.EMPTY;
		return stack;
	}

	static boolean isFireResistant(ItemStack stack) {
		var resistant = stack.get(DataComponents.DAMAGE_RESISTANT);
		return resistant != null && resistant.types()
			.unwrapKey()
			.filter(DamageTypeTags.IS_FIRE::equals)
			.isPresent();
	}

	@SubscribeEvent
	public static void breatheUnderwater(LivingBreatheEvent event) {
		LivingEntity entity = event.getEntity();
		Level level = entity.level();

		ItemStack helmet = getWornItem(entity);
		if (helmet.isEmpty())
			return;

		boolean lavaDiving = entity.isInLava();
		if (!isFireResistant(helmet) && lavaDiving)
			return;

		if (event.canBreathe() && !lavaDiving)
			return;

		List<ItemStack> backtanks = BacktankUtil.getAllWithAir(entity);
		if (backtanks.isEmpty())
			return;

		if (lavaDiving) {
			if (entity instanceof ServerPlayer sp)
				AllAdvancements.DIVING_SUIT_LAVA.awardTo(sp);
			if (backtanks.stream()
				.noneMatch(DivingHelmetItem::isFireResistant))
				return;
		}


		if (level.getGameTime() % 20 == 0)
			BacktankUtil.consumeAir(entity, backtanks.get(0), 1);

		if (lavaDiving)
			return;

		if (entity instanceof ServerPlayer sp)
			AllAdvancements.DIVING_SUIT.awardTo(sp);
		event.setCanBreathe(true);
		event.setRefillAirAmount(entity.getMaxAirSupply());
	}
}
