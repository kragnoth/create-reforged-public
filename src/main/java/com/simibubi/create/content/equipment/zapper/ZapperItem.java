package com.simibubi.create.content.equipment.zapper;

import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperClient;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.ItemUseAnimation;
import java.util.function.Consumer;


import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.api.nbt.NBTProcessors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;


public abstract class ZapperItem extends Item {

	public ZapperItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
		Consumer<Component> tooltip, TooltipFlag flag) {
		BlockState used = stack.get(AllDataComponents.SHAPER_BLOCK_USED.get());
		if (used != null)
			tooltip.accept(CreateLang.translateDirect("terrainzapper.usingBlock", used.getBlock()
				.getName()
				.withStyle(ChatFormatting.GRAY))
				.withStyle(ChatFormatting.DARK_GRAY));
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		boolean differentBlock = false;
		if (oldStack.has(AllDataComponents.SHAPER_BLOCK_USED.get()) && newStack.has(AllDataComponents.SHAPER_BLOCK_USED.get()))
			differentBlock = oldStack.get(AllDataComponents.SHAPER_BLOCK_USED.get()) != newStack.get(AllDataComponents.SHAPER_BLOCK_USED.get());
		return slotChanged || !isZapper(newStack) || differentBlock;
	}

	public boolean isZapper(ItemStack newStack) {
		return newStack.getItem() instanceof ZapperItem;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() != null && context.getPlayer()
			.isShiftKeyDown()) {
			if (context.getLevel().isClientSide()) {
				openHandgunGUI(context.getItemInHand(), context.getHand());
				context.getPlayer()
					.getCooldowns()
					.addCooldown(context.getItemInHand(), 10);
			}
			return InteractionResult.SUCCESS;
		}
		return super.useOn(context);
	}

	@Override
	public InteractionResult use(Level world, Player player, InteractionHand hand) {
		ItemStack item = player.getItemInHand(hand);
		boolean mainHand = hand == InteractionHand.MAIN_HAND;

		if (player.isShiftKeyDown()) {
			if (world.isClientSide()) {
				openHandgunGUI(item, hand);
				player.getCooldowns()
					.addCooldown(item, 10);
			}
			return InteractionResult.SUCCESS;
		}

		if (ShootableGadgetItemMethods.shouldSwap(player, item, hand, this::isZapper))
			return InteractionResult.FAIL;

		Component msg = validateUsage(item);
		if (msg != null) {
			world.playSound(player, player.blockPosition(), AllSoundEvents.DENY.get(), SoundSource.BLOCKS, 1, 0.5f);
			if (world.isClientSide())
				player.sendOverlayMessage(msg.copy()
					.withStyle(ChatFormatting.RED));
			return InteractionResult.FAIL;
		}

		BlockState stateToUse = Blocks.AIR.defaultBlockState();
		if (item.has(AllDataComponents.SHAPER_BLOCK_USED.get()))
			stateToUse = item.get(AllDataComponents.SHAPER_BLOCK_USED.get());
		stateToUse = BlockHelper.setZeroAge(stateToUse);
		CompoundTag data = null;
		if (AllBlockTags.SAFE_NBT.matches(stateToUse) && item.has(AllDataComponents.SHAPER_BLOCK_DATA.get())) {
			data = item.get(AllDataComponents.SHAPER_BLOCK_DATA.get());
		}

		Vec3 start = player.position()
			.add(0, player.getEyeHeight(), 0);
		Vec3 range = player.getLookAngle()
			.scale(getZappingRange(item));
		BlockHitResult raytrace =
			world.clip(new ClipContext(start, start.add(range), Block.OUTLINE, Fluid.NONE, player));
		BlockPos pos = raytrace.getBlockPos();
		BlockState stateReplaced = world.getBlockState(pos);

		if (pos == null || stateReplaced.getBlock() == Blocks.AIR) {
			ShootableGadgetItemMethods.applyCooldown(player, item, hand, this::isZapper, getCooldownDelay(item));
			return InteractionResult.SUCCESS;
		}

		Vec3 barrelPos = ShootableGadgetItemMethods.getGunBarrelVec(player, mainHand, new Vec3(.35f, -0.1f, 1));

		if (world.isClientSide()) {
			WorldshaperClient.RENDER_HANDLER.dontAnimateItem(hand);
			return InteractionResult.SUCCESS;
		}

		if (activate(world, player, item, stateToUse, raytrace, data)) {
			ShootableGadgetItemMethods.applyCooldown(player, item, hand, this::isZapper, getCooldownDelay(item));
			ShootableGadgetItemMethods.sendPackets(player,
				b -> new ZapperBeamPacket(barrelPos, hand, b, raytrace.getLocation()));
		}

		return InteractionResult.SUCCESS;
	}

	public Component validateUsage(ItemStack item) {
		if (!canActivateWithoutSelectedBlock(item) && !item.has(AllDataComponents.SHAPER_BLOCK_USED.get()))
			return CreateLang.translateDirect("terrainzapper.leftClickToSet");
		return null;
	}

	protected abstract boolean activate(Level world, Player player, ItemStack item, BlockState stateToUse,
		BlockHitResult raytrace, CompoundTag data);

	protected abstract void openHandgunGUI(ItemStack item, InteractionHand hand);

	protected abstract int getCooldownDelay(ItemStack item);

	protected abstract int getZappingRange(ItemStack stack);

	protected boolean canActivateWithoutSelectedBlock(ItemStack stack) {
		return false;
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
		return true;
	}

	@Override
	public boolean canDestroyBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, LivingEntity user) {
		return false;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.NONE;
	}

	public static void setBlockEntityData(Level world, BlockPos pos, BlockState state, CompoundTag data, Player player) {
		if (data != null && AllBlockTags.SAFE_NBT.matches(state)) {
			BlockEntity blockEntity = world.getBlockEntity(pos);
			if (blockEntity != null) {
				data = NBTProcessors.process(state, blockEntity, data, !player.isCreative());
				if (data == null)
					return;
				data.putInt("x", pos.getX());
				data.putInt("y", pos.getY());
				data.putInt("z", pos.getZ());
				blockEntity.loadWithComponents(
					TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), data));
			}
		}
	}

}
