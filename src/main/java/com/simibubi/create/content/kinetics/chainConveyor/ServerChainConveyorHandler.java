package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.HashSet;
import java.util.UUID;

import com.simibubi.create.Create;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Create.ID)
public class ServerChainConveyorHandler {

	private static final Object2IntMap<UUID> hangingPlayers = new Object2IntOpenHashMap<>();

	private static int ticks;

	static void handleTTLPacket(Player player) {
		int count = hangingPlayers.size();
		hangingPlayers.put(player.getUUID(), 20);

		if (hangingPlayers.size() != count)
			sync();
	}

	static void handleStopRidingPacket(Player player) {
		if (hangingPlayers.removeInt(player.getUUID()) != 0)
			sync();
	}

	public static void tick() {
		ticks++;

		int before = hangingPlayers.size();

		ObjectIterator<Object2IntMap.Entry<UUID>> iterator = hangingPlayers.object2IntEntrySet()
			.iterator();
		while (iterator.hasNext()) {
			Object2IntMap.Entry<UUID> entry = iterator.next();
			int newTTL = entry.getIntValue() - 1;
			if (newTTL <= 0)
				iterator.remove();
			else
				entry.setValue(newTTL);
		}

		int after = hangingPlayers.size();

		if (before == after && (after == 0 || ticks % 10 != 0))
			return;

		sync();
	}

	@SubscribeEvent
	static void onChainUsedOnConveyor(PlayerInteractEvent.RightClickBlock event) {
		Player player = event.getEntity();
		if (event.getLevel()
			.isClientSide() || player instanceof FakePlayer || !player.mayBuild()
			|| !event.getItemStack()
				.is(Items.IRON_CHAIN)
			|| !(event.getLevel()
				.getBlockEntity(event.getPos()) instanceof ChainLinkBlockEntity))
			return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.CONSUME);
	}

	private static void sync() {
		PacketDistributor.sendToAllPlayers(
			new ClientboundChainConveyorRidingPacket(new HashSet<>(hangingPlayers.keySet())));
	}

}
