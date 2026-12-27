package com.simibubi.create.content.contraptions.minecart;

import com.simibubi.create.content.contraptions.minecart.capability.CapabilityMinecartController;

import com.simibubi.create.AllItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber
public class MinecartEvents {

	@SubscribeEvent
	public static void onChunkUnloaded(ChunkEvent.Unload event) {
		CapabilityMinecartController.onChunkUnloaded(event);
	}

	@SubscribeEvent
	public static void onServerWorldTick(LevelTickEvent.Post event) {
		Level world = event.getLevel();
		if (world.isClientSide())
			return;
		CapabilityMinecartController.tick(world);
		CouplingPhysics.tick(world);
	}

	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Pre event) {
		CapabilityMinecartController.entityTick(event);
	}

	@SubscribeEvent
	public static void attachData(EntityJoinLevelEvent event) {
		CapabilityMinecartController.attach(event);
	}

	@SubscribeEvent
	public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
		if (!event.getEntity()
			.isAlive())
			CapabilityMinecartController.onEntityDeath(event);
	}

	@SubscribeEvent
	public static void wrenchInstaKillsMinecarts(AttackEntityEvent event) {
		Entity target = event.getTarget();
		if (!(target instanceof AbstractMinecart minecart))
			return;
		Player player = event.getEntity();
		ItemStack heldItem = player.getMainHandItem();
		if (!heldItem.is(AllItems.WRENCH.get()))
			return;
		if (player.isCreative())
			return;
		if (minecart.level() instanceof ServerLevel level)
			minecart.hurtServer(level, minecart.damageSources().playerAttack(player), 100);
	}

	@SubscribeEvent
	public static void startTracking(PlayerEvent.StartTracking event) {
		CapabilityMinecartController.startTracking(event);
	}
}
