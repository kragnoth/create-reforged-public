package com.simibubi.create.content.equipment.armor;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import com.simibubi.create.foundation.advancement.AllAdvancements;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber
public class CardboardArmorHandler {

	private static final Set<Player> HELD_CROUCHING = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

	@SubscribeEvent
	public static void playerHitboxChangesWhenHidingAsBox(EntityEvent.Size event) {
		Entity entity = event.getEntity();
		if (!entity.isAddedToLevel())
			return;
		if (!testForStealth(entity))
			return;

		float scale = entity instanceof LivingEntity le ? le.getScale() : 1.0F;
		event.setNewSize(EntityDimensions.fixed(0.6F * scale, 0.8F * scale)
			.withEyeHeight(0.6F * scale));
		if (!entity.level()
			.isClientSide() && entity instanceof Player p)
			AllAdvancements.CARDBOARD_ARMOR.awardTo(p);
	}

	@SubscribeEvent
	public static void boxesStayCrouched(PlayerTickEvent.Pre event) {
		Player player = event.getEntity();
		if (player.isShiftKeyDown() && testForStealth(player)) {
			if (player.getForcedPose() == null) {
				player.setForcedPose(Pose.CROUCHING);
				HELD_CROUCHING.add(player);
			}
		} else if (HELD_CROUCHING.remove(player)) {
			player.setForcedPose(null);
		}
	}

	@SubscribeEvent
	public static void playerChangesEquipment(LivingEquipmentChangeEvent event) {
		if (event.getEntity() instanceof Player player && player.getPose() == Pose.CROUCHING && (
			isCardboardArmor(event.getFrom()) || isCardboardArmor(event.getTo())))
			player.refreshDimensions();
	}

	@SubscribeEvent
	public static void playersStealthWhenWearingCardboard(LivingEvent.LivingVisibilityEvent event) {
		if (testForStealth(event.getEntity()))
			event.modifyVisibility(0);
	}

	@SubscribeEvent
	public static void mobsMayLoseTargetWhenItIsWearingCardboard(EntityTickEvent.Pre event) {
		if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 16 != 0)
			return;

		if (testForStealth(mob.getTarget())) {
			mob.setTarget(null);
			if (mob.targetSelector != null)
				for (WrappedGoal goal : mob.targetSelector.getAvailableGoals()) {
					if (goal.isRunning() && goal.getGoal() instanceof TargetGoal tg)
						tg.stop();
				}
		}

		if (mob instanceof NeutralMob nMob && mob.level() instanceof ServerLevel sl
			&& testForStealth(EntityReference.getLivingEntity(nMob.getPersistentAngerTarget(), sl)))
			nMob.stopBeingAngry();

		if (testForStealth(mob.getLastHurtByMob())) {
			mob.setLastHurtByMob(null);
			mob.setLastHurtByPlayer((Player) null, 0);
		}
	}

	public static boolean testForStealth(Entity entityIn) {
		if (!(entityIn instanceof LivingEntity entity))
			return false;
		if (entity.getPose() != Pose.CROUCHING)
			return false;
		if (entity instanceof Player player && player.getAbilities().flying)
			return false;
		return isCardboardArmor(entity.getItemBySlot(EquipmentSlot.HEAD))
			&& isCardboardArmor(entity.getItemBySlot(EquipmentSlot.CHEST))
			&& isCardboardArmor(entity.getItemBySlot(EquipmentSlot.LEGS))
			&& isCardboardArmor(entity.getItemBySlot(EquipmentSlot.FEET));
	}

	public static boolean isCardboardArmor(ItemStack stack) {
		return stack.getItem() instanceof CardboardArmorItem;
	}

}
