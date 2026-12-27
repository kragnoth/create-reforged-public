package com.simibubi.create.content.trains;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.track.AllPortalTracks;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Create.ID)
public class TrackEvents {

	@SubscribeEvent
	static void onServerTick(ServerTickEvent.Post event) {
		Create.RAILWAYS.sync.serverTick();
	}

	@SubscribeEvent
	static void onLevelTick(LevelTickEvent.Post event) {
		Level level = event.getLevel();
		if (level.isClientSide())
			return;
		Create.RAILWAYS.tick(level);
	}

	@SubscribeEvent
	static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		Create.RAILWAYS.playerLogin(event.getEntity());
	}

	@SubscribeEvent
	static void playerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
		Create.RAILWAYS.playerLogout(event.getEntity());
	}

	@SubscribeEvent
	static void onLoadWorld(LevelEvent.Load event) {
		Create.RAILWAYS.levelLoaded(event.getLevel());
	}

	@EventBusSubscriber(modid = Create.ID)
	public static class TrackModEvents {
		@SubscribeEvent
		static void commonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) {
			event.enqueueWork(AllPortalTracks::registerDefaults);
		}

		@SubscribeEvent
		static void registerPackets(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
			TrackPackets.register(event);
		}
	}

}
