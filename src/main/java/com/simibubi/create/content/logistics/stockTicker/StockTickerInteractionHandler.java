package com.simibubi.create.content.logistics.stockTicker;


import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem.ShoppingList;
import com.simibubi.create.foundation.item.ItemHelper;
import net.createmod.catnip.api.data.Couple;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
@EventBusSubscriber(modid = Create.ID)
public class StockTickerInteractionHandler {

	@SubscribeEvent
	public static void interactWithLogisticsManager(PlayerInteractEvent.EntityInteractSpecific event) {
		Entity entity = event.getTarget();
		Player player = event.getEntity();
		if (player == null || entity == null)
			return;
		if (player.isSpectator())
			return;

		Level level = event.getLevel();
		BlockPos targetPos = getStockTickerPosition(entity);
		if (targetPos == null)
			return;

		if (interactWithLogisticsManagerAt(player, level, targetPos)) {
			event.setCancellationResult(InteractionResult.SUCCESS);
			event.setCanceled(true);
		}
	}

	public static boolean interactWithLogisticsManagerAt(Player player, Level level, BlockPos targetPos) {
		ItemStack mainHandItem = player.getMainHandItem();

		if (mainHandItem.is(AllItems.SHOPPING_LIST.get())) {
			interactWithShop(player, level, targetPos, mainHandItem);
			return true;
		}

		if (level.isClientSide())
			return true;
		if (!(level.getBlockEntity(targetPos) instanceof StockTickerBlockEntity stbe))
			return false;

		if (!stbe.behaviour.mayInteract(player)) {
			player.sendOverlayMessage(CreateLang.translate("stock_keeper.locked")
				.style(ChatFormatting.RED)
				.component());
			return true;
		}

		if (player instanceof ServerPlayer sp) {
			boolean showLockOption =
				stbe.behaviour.mayAdministrate(player) && Create.LOGISTICS.isLockable(stbe.behaviour.freqId);
			boolean isCurrentlyLocked = Create.LOGISTICS.isLocked(stbe.behaviour.freqId);

			sp.openMenu(stbe.new RequestMenuProvider(), buf -> {
				buf.writeBoolean(showLockOption);
				buf.writeBoolean(isCurrentlyLocked);
				buf.writeBlockPos(targetPos);
			});
			stbe.getRecentSummary()
				.divideAndSendTo(sp, targetPos);
		}

		return true;
	}

	private static void interactWithShop(Player player, Level level, BlockPos targetPos, ItemStack mainHandItem) {
		if (level.isClientSide())
			return;
		if (!(level.getBlockEntity(targetPos) instanceof StockTickerBlockEntity tickerBE))
			return;

		ShoppingList list = ShoppingListItem.getList(mainHandItem);
		if (list == null)
			return;

		if (!tickerBE.behaviour.freqId.equals(list.shopNetwork())) {
			AllSoundEvents.DENY.playOnServer(level, player.blockPosition());
			CreateLang.translate("stock_keeper.wrong_network")
				.style(ChatFormatting.RED)
				.sendStatus(player);
			return;
		}

		Couple<InventorySummary> bakeEntries = list.bakeEntries(level, null);
		InventorySummary paymentEntries = bakeEntries.getSecond();
		InventorySummary orderEntries = bakeEntries.getFirst();
		PackageOrder order = new PackageOrder(orderEntries.getStacksByCount());

		tickerBE.getAccurateSummary();

		InventorySummary recentSummary = tickerBE.getRecentSummary();
		for (BigItemStack entry : order.stacks()) {
			if (recentSummary.getCountOf(entry.stack) >= entry.count)
				continue;

			AllSoundEvents.DENY.playOnServer(level, player.blockPosition());
			CreateLang.translate("stock_keeper.stock_level_too_low")
				.style(ChatFormatting.RED)
				.sendStatus(player);
			return;
		}

		int occupiedSlots = 0;
		for (BigItemStack entry : paymentEntries.getStacksByCount())
			occupiedSlots += Mth.ceil(entry.count / (float) entry.stack.getMaxStackSize());
		for (int i = 0; i < tickerBE.receivedPayments.getSlots(); i++)
			if (tickerBE.receivedPayments.getStackInSlot(i)
				.isEmpty())
				occupiedSlots--;

		if (occupiedSlots > 0) {
			AllSoundEvents.DENY.playOnServer(level, player.blockPosition());
			CreateLang.translate("stock_keeper.cash_register_full")
				.style(ChatFormatting.RED)
				.sendStatus(player);
			return;
		}

		if (!takePayment(player, tickerBE, paymentEntries)) {
			AllSoundEvents.DENY.playOnServer(level, player.blockPosition());
			CreateLang.translate("stock_keeper.too_broke")
				.style(ChatFormatting.RED)
				.sendStatus(player);
			return;
		}

		tickerBE.broadcastPackageRequest(RequestType.PLAYER, order, null, ShoppingListItem.getAddress(mainHandItem));
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		if (!order.isEmpty())
			level.playSound(null, tickerBE.getBlockPos(), AllSoundEvents.STOCK_TICKER_TRADE.get(), SoundSource.BLOCKS, 1, 1);
	}

	private static boolean takePayment(Player player, StockTickerBlockEntity tickerBE, InventorySummary payment) {
		ResourceHandler<ItemResource> pockets = PlayerInventoryWrapper.of(player)
			.getMainSlots();
		try (Transaction transaction = Transaction.openRoot()) {
			for (BigItemStack entry : payment.getStacksByCount()) {
				ItemResource resource = ItemResource.of(entry.stack);
				if (pockets.extract(resource, entry.count, transaction) != entry.count)
					return false;
				ItemHelper.insertItemStacked(tickerBE.receivedPayments, resource.toStack(entry.count), transaction);
			}
			transaction.commit();
		}
		return true;
	}

	public static BlockPos getStockTickerPosition(Entity entity) {
		Entity rootVehicle = entity.getRootVehicle();
		if (!(rootVehicle instanceof SeatEntity))
			return null;
		if (!(entity instanceof LivingEntity))
			return null;
		if (entity instanceof PackageEntity)
			return null;

		BlockPos pos = entity.blockPosition();
		int stations = 0;
		BlockPos targetPos = null;

		for (Direction d : Iterate.horizontalDirections) {
			for (int y : Iterate.zeroAndOne) {
				BlockPos workstationPos = pos.relative(d)
					.above(y);
				if (!(entity.level()
					.getBlockState(workstationPos)
					.getBlock() instanceof StockTickerBlock))
					continue;
				targetPos = workstationPos;
				stations++;
			}
		}

		if (stations != 1)
			return null;
		return targetPos;
	}

}
