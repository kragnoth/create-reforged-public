package com.simibubi.create.content.kinetics.deployer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.tuple.Pair;

import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity.Mode;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.schematics.SchematicInstances;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.nbt.NBTHelper;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.createmod.catnip.api.level.wrapper.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
public class DeployerMovementBehaviour implements MovementBehaviour {

	@Override
	public Vec3 getActiveAreaOffset(MovementContext context) {
		return Vec3.atLowerCornerOf(context.state.getValue(DeployerBlock.FACING)
			.getUnitVec3i())
			.scale(2);
	}

	@Override
	public void visitNewPosition(MovementContext context, BlockPos pos) {
		if (context.world.isClientSide())
			return;

		tryGrabbingItem(context);
		DeployerFakePlayer player = getPlayer(context);
		Mode mode = getMode(context);
		if (mode == Mode.USE && !DeployerHandler.shouldActivate(player.getMainHandItem(), context.world, pos, null))
			return;

		activate(context, pos, player, mode);
		checkForTrackPlacementAdvancement(context, player);
		tryDisposeOfExcess(context);
		context.stall = player.blockBreakingProgress != null;
	}

	protected void checkForTrackPlacementAdvancement(MovementContext context, DeployerFakePlayer player) {
		if ((context.contraption instanceof MountedContraption || context.contraption instanceof com.simibubi.create.content.trains.entity.CarriageContraption)
			&& player.placedTracks && context.blockEntityData != null && context.blockEntityData.contains("Owner"))
			context.blockEntityData.read("Owner", UUIDUtil.CODEC).map(context.world::getPlayerByUUID)
				.ifPresent(com.simibubi.create.foundation.advancement.AllAdvancements.SELF_DEPLOYING::awardTo);
	}
	public void activate(MovementContext context, BlockPos pos, DeployerFakePlayer player, Mode mode) {
		player.placedTracks = false;

		FilterItemStack filter = context.getFilterFromBE();
		if (filter.item()
			.is(AllItems.SCHEMATIC.get())) {
			activateAsSchematicPrinter(context, pos, player, context.world, filter.item());
			return;
		}

		Vec3 facingVec = Vec3.atLowerCornerOf(context.state.getValue(DeployerBlock.FACING)
			.getUnitVec3i());
		facingVec = context.rotation.apply(facingVec);
		Vec3 vec = context.position.subtract(facingVec.scale(2));

		float xRot = AbstractContraptionEntity.pitchFromVector(facingVec) - 90;
		if (Math.abs(xRot) > 89) {
			Vec3 initial = new Vec3(0, 0, 1);
			if (context.contraption.entity instanceof OrientedContraptionEntity oce)
				initial = VecHelper.rotate(initial, oce.getInitialYaw(), Direction.Axis.Y);
			if (context.contraption.entity instanceof com.simibubi.create.content.trains.entity.CarriageContraptionEntity)
				initial = VecHelper.rotate(initial, 90, Direction.Axis.Y);
			facingVec = context.rotation.apply(initial);
		}

		player.setYRot(AbstractContraptionEntity.yawFromVector(facingVec));
		player.setXRot(xRot);

		DeployerHandler.activate(player, vec, pos, facingVec, mode);
	}

	@Override
	public void tick(MovementContext context) {
		if (context.world.isClientSide())
			return;
		if (!context.stall)
			return;

		DeployerFakePlayer player = getPlayer(context);
		Mode mode = getMode(context);

		Pair<BlockPos, Float> blockBreakingProgress = player.blockBreakingProgress;
		if (blockBreakingProgress != null) {
			int timer = context.data.getIntOr("Timer", 0);
			if (timer < 20) {
				timer++;
				context.data.putInt("Timer", timer);
				return;
			}

			context.data.remove("Timer");
			activate(context, blockBreakingProgress.getKey(), player, mode);
			tryDisposeOfExcess(context);
		}

		context.stall = player.blockBreakingProgress != null;
	}

	@Override
	public void cancelStall(MovementContext context) {
		if (context.world.isClientSide())
			return;

		MovementBehaviour.super.cancelStall(context);
		DeployerFakePlayer player = getPlayer(context);
		if (player == null)
			return;
		if (player.blockBreakingProgress == null)
			return;
		context.world.destroyBlockProgress(player.getId(), player.blockBreakingProgress.getKey(), -1);
		player.blockBreakingProgress = null;
	}

	@Override
	public void stopMoving(MovementContext context) {
		if (context.world.isClientSide())
			return;

		DeployerFakePlayer player = getPlayer(context);
		if (player == null)
			return;

		cancelStall(context);
		saveInventory(context, player.getInventory());
		player.discard();
	}

	protected void activateAsSchematicPrinter(MovementContext context, BlockPos pos, DeployerFakePlayer player,
		Level level, ItemStack filter) {
		if (!filter.has(AllDataComponents.SCHEMATIC_ANCHOR)
			|| !filter.getOrDefault(AllDataComponents.SCHEMATIC_DEPLOYED, false) || !level.getBlockState(pos)
				.canBeReplaced())
			return;
		SchematicLevel schematicWorld = SchematicInstances.get(level, filter);
		if (schematicWorld == null || !schematicWorld.getBounds()
			.isInside(pos.subtract(schematicWorld.anchor)))
			return;
		BlockState blockState = schematicWorld.getBlockState(pos);
		ItemRequirement requirement = ItemRequirement.of(blockState, schematicWorld.getBlockEntity(pos));
		if (requirement.isInvalid() || requirement.isEmpty() || blockState.is(AllBlocks.BELT.get()))
			return;

		List<ItemRequirement.StackRequirement> requiredItems = requirement.getRequiredItems();
		ItemStack contextStack = requiredItems.isEmpty() ? ItemStack.EMPTY : requiredItems.get(0).stack;

		if (!context.contraption.hasUniversalCreativeCrate) {
			ResourceHandler<ItemResource> itemHandler = context.contraption.getStorage()
				.getItemHandler();
			contextStack = extractAll(itemHandler, requiredItems);
			if (contextStack.isEmpty() && !requiredItems.isEmpty())
				return;
		}

		CompoundTag data = BlockHelper.prepareBlockEntityData(level, blockState, schematicWorld.getBlockEntity(pos));
		BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
		BlockHelper.placeSchematicBlock(level, blockState, pos, contextStack, data);
		if (EventHooks.onBlockPlace(player, snapshot, Direction.UP))
			snapshot.restore(Block.UPDATE_CLIENTS);
		else if (blockState.getBlock() instanceof net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension
			|| blockState.getBlock() instanceof com.simibubi.create.content.trains.track.ITrackBlock)
			player.placedTracks = true;
	}

	private static ItemStack extractAll(ResourceHandler<ItemResource> inv,
		List<ItemRequirement.StackRequirement> requiredItems) {
		ItemStack last = ItemStack.EMPTY;
		try (Transaction transaction = Slots.open()) {
			for (ItemRequirement.StackRequirement required : requiredItems) {
				last = extractExactly(inv, required);
				if (last.isEmpty())
					return ItemStack.EMPTY;
			}
			transaction.commit();
		}
		return last;
	}

	private static ItemStack extractExactly(ResourceHandler<ItemResource> inv, ItemRequirement.StackRequirement required) {
		int count = required.stack.getCount();
		ItemResource first = ItemResource.EMPTY;
		int missing = count;
		try (Transaction transaction = Slots.open()) {
			for (int slot = 0; slot < inv.size() && missing > 0; slot++) {
				ItemResource resource = inv.getResource(slot);
				if (resource.isEmpty() || !required.matches(resource.toStack(inv.getAmountAsInt(slot))))
					continue;
				int taken = inv.extract(slot, resource, missing, transaction);
				if (taken > 0 && first.isEmpty())
					first = resource;
				missing -= taken;
			}
			if (missing > 0)
				return ItemStack.EMPTY;
			transaction.commit();
			return first.toStack(count);
		}
	}

	private void tryGrabbingItem(MovementContext context) {
		DeployerFakePlayer player = getPlayer(context);
		if (player == null)
			return;
		if (player.getMainHandItem()
			.isEmpty()) {
			FilterItemStack filter = context.getFilterFromBE();
			if (filter.item()
				.is(AllItems.SCHEMATIC.get()))
				return;
			ItemStack held = Slots.extractOne(context.contraption.getStorage()
				.getItemHandler(), stack -> filter.test(context.world, stack), false);
			player.setItemInHand(InteractionHand.MAIN_HAND, held);
		}
	}

	private void tryDisposeOfExcess(MovementContext context) {
		DeployerFakePlayer player = getPlayer(context);
		if (player == null)
			return;
		Inventory inv = player.getInventory();
		FilterItemStack filter = context.getFilterFromBE();

		for (int i = 0; i < inv.getContainerSize(); ++i) {
			ItemStack itemstack = inv.getItem(i);
			if (itemstack.isEmpty())
				continue;

			if (i == inv.getSelectedSlot() && filter.test(context.world, itemstack))
				continue;

			collectOrDropItem(context, itemstack);
			inv.setItem(i, ItemStack.EMPTY);
		}
	}

	@Override
	public void writeExtraData(MovementContext context) {
		DeployerFakePlayer player = getPlayer(context);
		if (player == null)
			return;
		context.data.store("HeldItem", ItemStack.OPTIONAL_CODEC, ops(context.world), player.getMainHandItem());
	}

	private DeployerFakePlayer getPlayer(MovementContext context) {
		if (!(context.temporaryData instanceof DeployerFakePlayer) && context.world instanceof ServerLevel serverLevel) {
			UUID owner = context.blockEntityData.read("Owner", UUIDUtil.CODEC)
				.orElse(null);
			DeployerFakePlayer deployerFakePlayer = new DeployerFakePlayer(serverLevel, owner);
			deployerFakePlayer.onMinecartContraption = context.contraption instanceof MountedContraption;
			loadInventory(context, deployerFakePlayer.getInventory());
			context.data.read("HeldItem", ItemStack.OPTIONAL_CODEC, ops(context.world))
				.ifPresent(stack -> deployerFakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stack));
			context.blockEntityData.remove("Inventory");
			context.temporaryData = deployerFakePlayer;
		}
		return (DeployerFakePlayer) context.temporaryData;
	}

	static void loadInventory(MovementContext context, Inventory inventory) {
		List<ItemStackWithSlot> slots = context.blockEntityData
			.read("Inventory", ItemStackWithSlot.CODEC.listOf(), ops(context.world))
			.orElse(List.of());
		inventory.clearContent();
		for (ItemStackWithSlot slot : slots)
			if (slot.isValidInContainer(inventory.getContainerSize()))
				inventory.setItem(slot.slot(), slot.stack());
	}

	private static void saveInventory(MovementContext context, Inventory inventory) {
		List<ItemStackWithSlot> slots = new ArrayList<>();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty())
				slots.add(new ItemStackWithSlot(i, stack));
		}
		context.blockEntityData.store("Inventory", ItemStackWithSlot.CODEC.listOf(), ops(context.world), slots);
	}

	static RegistryOps<Tag> ops(Level level) {
		return level.registryAccess()
			.createSerializationContext(NbtOps.INSTANCE);
	}

	private Mode getMode(MovementContext context) {
		return NBTHelper.readEnum(context.blockEntityData, "Mode", Mode.class);
	}

	@Override
	public boolean disableBlockEntityRendering() {
		return true;
	}
}
