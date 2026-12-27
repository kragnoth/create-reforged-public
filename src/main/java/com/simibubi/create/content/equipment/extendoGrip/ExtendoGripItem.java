package com.simibubi.create.content.equipment.extendoGrip;

import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Create.ID)
public class ExtendoGripItem extends Item {
	public static final int MAX_DAMAGE = 200;

	public static final AttributeModifier singleRangeAttributeModifier = new AttributeModifier(
		Create.asResource("single_range_attribute_modifier"), 3, AttributeModifier.Operation.ADD_VALUE);
	public static final AttributeModifier doubleRangeAttributeModifier = new AttributeModifier(
		Create.asResource("double_range_attribute_modifier"), 5, AttributeModifier.Operation.ADD_VALUE);

	private static DamageSource lastActiveDamageSource;

	public ExtendoGripItem(Properties properties) {
		super(properties.durability(MAX_DAMAGE));
	}

	@SubscribeEvent
	public static void holdingExtendoGripIncreasesRange(PlayerTickEvent.Pre event) {
		Player player = event.getEntity();
		boolean inOff = player.getOffhandItem()
			.is(AllItems.EXTENDO_GRIP.get());
		boolean inMain = player.getMainHandItem()
			.is(AllItems.EXTENDO_GRIP.get());
		apply(player, Attributes.BLOCK_INTERACTION_RANGE, inOff, inMain);
		apply(player, Attributes.ENTITY_INTERACTION_RANGE, inOff, inMain);
		if (player.tickCount % 20 == 0 && !player.level()
			.isClientSide()) {
			if (inOff || inMain)
				AllAdvancements.EXTENDO_GRIP.awardTo(player);
			if (inOff && inMain)
				AllAdvancements.EXTENDO_GRIP_DUAL.awardTo(player);
		}
	}

	private static void apply(Player player, Holder<Attribute> attribute, boolean inOff, boolean inMain) {
		AttributeInstance reach = player.getAttribute(attribute);
		if (reach == null)
			return;
		toggle(reach, singleRangeAttributeModifier, inOff ^ inMain);
		toggle(reach, doubleRangeAttributeModifier, inOff && inMain);
	}

	private static void toggle(AttributeInstance reach, AttributeModifier modifier, boolean active) {
		if (reach.hasModifier(modifier.id()) == active)
			return;
		if (active)
			reach.addTransientModifier(modifier);
		else
			reach.removeModifier(modifier.id());
	}

	public static int extendPlacementRange(Player player, int range) {
		AttributeInstance reach = player == null ? null : player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
		return reach != null && reach.hasModifier(singleRangeAttributeModifier.id()) ? range + 4 : range;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void consumeDurabilityOnBlockBreak(BreakBlockEvent event) {
		findAndDamageExtendoGrip(event.getPlayer());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void consumeDurabilityOnPlace(EntityPlaceEvent event) {
		if (event.getEntity() instanceof Player player)
			findAndDamageExtendoGrip(player);
	}

	private static void findAndDamageExtendoGrip(Player player) {
		if (player == null || player.level()
			.isClientSide())
			return;
		EquipmentSlot equipmentSlot = EquipmentSlot.MAINHAND;
		ItemStack extendo = player.getMainHandItem();
		if (!extendo.is(AllItems.EXTENDO_GRIP.get())) {
			extendo = player.getOffhandItem();
			equipmentSlot = EquipmentSlot.OFFHAND;
		}
		if (!extendo.is(AllItems.EXTENDO_GRIP.get()))
			return;
		if (!BacktankUtil.canAbsorbDamage(player, maxUses()))
			extendo.hurtAndBreak(1, player, equipmentSlot);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return BacktankUtil.isBarVisible(stack, maxUses());
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return BacktankUtil.getBarWidth(stack, maxUses());
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return BacktankUtil.getBarColor(stack, maxUses());
	}

	private static int maxUses() {
		return AllConfigs.maxExtendoGripActions();
	}

	@Override
	public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
		return true;
	}

	@SubscribeEvent
	public static void bufferLivingAttackEvent(LivingIncomingDamageEvent event) {
		lastActiveDamageSource = event.getSource();
		if (lastActiveDamageSource != null && lastActiveDamageSource.getEntity() instanceof Player player)
			findAndDamageExtendoGrip(player);
	}

	@SubscribeEvent
	public static void attacksByExtendoGripHaveMoreKnockback(LivingKnockBackEvent event) {
		if (lastActiveDamageSource == null)
			return;
		var entity = lastActiveDamageSource.getDirectEntity();
		lastActiveDamageSource = null;
		if (entity instanceof Player player && isHoldingExtendoGrip(player))
			event.setStrength(event.getStrength() + 2);
	}

	public static boolean isHoldingExtendoGrip(LivingEntity entity) {
		return entity.getOffhandItem()
			.is(AllItems.EXTENDO_GRIP.get()) || entity.getMainHandItem()
			.is(AllItems.EXTENDO_GRIP.get());
	}

}
