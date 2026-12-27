package com.simibubi.create.foundation.blockEntity.behaviour;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;
public class ValueSettingsInputHandler {

	public interface ClientHooks {
		void cancelIfWarmupAlreadyStarted(PlayerInteractEvent.RightClickBlock event);

		void startInteractionWith(BlockPos pos, BehaviourType<?> behaviourType, InteractionHand hand,
			Direction side);
	}

	public static ClientHooks clientHooks = null;

	public static void onBlockActivated(PlayerInteractEvent.RightClickBlock event) {
		Level world = event.getLevel();
		BlockPos pos = event.getPos();
		Player player = event.getEntity();
		InteractionHand hand = event.getHand();

		if (!canInteract(player))
			return;
		if (player.getMainHandItem()
			.is(AllBlocks.CLIPBOARD.asItem()))
			return;
		if (!(world.getBlockEntity(pos) instanceof SmartBlockEntity sbe))
			return;

		if (world.isClientSide() && clientHooks != null)
			clientHooks.cancelIfWarmupAlreadyStarted(event);

		if (event.isCanceled())
			return;

		for (BlockEntityBehaviour behaviour : sbe.getAllBehaviours()) {
			if (!(behaviour instanceof ValueSettingsBehaviour valueSettingsBehaviour))
				continue;
			if (valueSettingsBehaviour.bypassesInput(player.getMainHandItem()))
				continue;
			if (!valueSettingsBehaviour.mayInteract(player))
				continue;

			BlockHitResult ray = event.getHitVec();
			if (ray == null)
				return;
			if (behaviour instanceof SidedFilteringBehaviour sided && sided.get(ray.getDirection()) == null)
				continue;

			if (!valueSettingsBehaviour.isActive())
				continue;
			if (valueSettingsBehaviour.onlyVisibleWithWrench() && !isWrench(player, hand))
				continue;
			if (valueSettingsBehaviour.getSlotPositioning() instanceof ValueBoxTransform.Sided sidedSlot) {
				if (!sidedSlot.isSideActive(sbe.getBlockState(), ray.getDirection()))
					continue;
				sidedSlot.fromSide(ray.getDirection());
			}

			boolean fakePlayer = player instanceof FakePlayer;
			if (!valueSettingsBehaviour.testHit(ray.getLocation()) && !fakePlayer)
				continue;

			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);

			if (!valueSettingsBehaviour.acceptsValueSettings() || fakePlayer) {
				valueSettingsBehaviour.onShortInteract(player, hand, ray.getDirection(), ray);
				return;
			}

			if (world.isClientSide() && clientHooks != null)
				clientHooks.startInteractionWith(pos, behaviour.getType(), hand, ray.getDirection());

			return;
		}
	}

	private static boolean isWrench(Player player, InteractionHand hand) {
		return player.getItemInHand(hand)
			.is(Tags.Items.TOOLS_WRENCH) || player.getItemInHand(hand)
			.getItem() instanceof WrenchItem;
	}

	public static boolean canInteract(Player player) {
		return player != null && !player.isSpectator() && !player.isShiftKeyDown() && player.mayBuild();
	}
}
