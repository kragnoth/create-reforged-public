package com.simibubi.create.content.equipment.tool;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber
public class CardboardSwordItem extends Item {

	public CardboardSwordItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		return enchantment.is(Enchantments.KNOCKBACK);
	}

	@SubscribeEvent
	public static void cardboardSwordsMakeNoiseOnClick(PlayerInteractEvent.LeftClickBlock event) {
		if (!event.getItemStack()
			.is(AllItems.CARDBOARD_SWORD.get()))
			return;
		if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START)
			return;
		Player player = event.getEntity();
		event.getLevel()
			.playSound(player, event.getPos(), AllSoundEvents.CARDBOARD_SWORD.get(), SoundSource.PLAYERS, 0.5f, 1.85f);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void cardboardSwordsCannotHurtYou(AttackEntityEvent event) {
		Player attacker = event.getEntity();
		Entity entity = event.getTarget();
		if (!(entity instanceof LivingEntity target) || target.getType()
			.builtInRegistryHolder()
			.is(EntityTypeTags.ARTHROPOD))
			return;
		ItemStack stack = attacker.getItemInHand(InteractionHand.MAIN_HAND);
		if (!stack.is(AllItems.CARDBOARD_SWORD.get()))
			return;

		attacker.level()
			.playSound(attacker, attacker.getX(), attacker.getY(), attacker.getZ(), AllSoundEvents.CARDBOARD_SWORD.get(),
				SoundSource.PLAYERS, 0.75f, 1.85f);

		event.setCanceled(true);

		float knockbackStrength = (float) (attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK) + 2);
		if (attacker.level() instanceof ServerLevel serverLevel)
			knockbackStrength = EnchantmentHelper.modifyKnockback(serverLevel, stack, target,
				serverLevel.damageSources()
					.playerAttack(attacker),
				knockbackStrength);
		if (attacker.isSprinting() && attacker.getAttackStrengthScale(0.5f) > 0.9f)
			++knockbackStrength;

		if (knockbackStrength <= 0)
			return;

		float yRot = attacker.getYRot();
		target.stopRiding();
		target.knockback(knockbackStrength * 0.5F, Mth.sin(yRot * Mth.DEG_TO_RAD), -Mth.cos(yRot * Mth.DEG_TO_RAD));

		if (target instanceof ServerPlayer)
			target.hurtMarked = true;

		MobCategory targetType = target.getClassification(false);
		if ((targetType == MobCategory.MISC || targetType == MobCategory.CREATURE) && !(target instanceof Player))
			target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 9, true, false, false));

		attacker.setDeltaMovement(attacker.getDeltaMovement()
			.multiply(0.6D, 1.0D, 0.6D));
		attacker.setSprinting(false);
	}
}
