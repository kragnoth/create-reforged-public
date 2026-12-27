package com.simibubi.create.content.equipment.potatoCannon;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetItemMethods;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PotatoCannonItem extends Item {
	public PotatoCannonItem(Properties properties) {
		super(properties);
	}

	public static @Nullable Ammo getAmmo(Player player, ItemStack heldStack) {
		for (InteractionHand hand : new InteractionHand[] {InteractionHand.OFF_HAND, InteractionHand.MAIN_HAND}) {
			Ammo ammo = asAmmo(player, player.getItemInHand(hand));
			if (ammo != null)
				return ammo;
		}
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			Ammo ammo = asAmmo(player, inventory.getItem(i));
			if (ammo != null)
				return ammo;
		}
		return null;
	}

	private static @Nullable Ammo asAmmo(Player player, ItemStack stack) {
		if (stack.isEmpty() || stack.getItem() instanceof PotatoCannonItem)
			return null;
		return PotatoCannonProjectileType.getTypeForItem(player.level()
			.registryAccess(), stack.getItem())
			.map(type -> new Ammo(stack, type.value()))
			.orElse(null);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		return use(context.getLevel(), context.getPlayer(), context.getHand());
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack heldStack = player.getItemInHand(hand);
		if (ShootableGadgetItemMethods.shouldSwap(player, heldStack, hand, s -> s.getItem() instanceof PotatoCannonItem)) {
			return InteractionResult.FAIL;
		}

		Ammo ammo = getAmmo(player, heldStack);
		if (ammo == null) {
			return InteractionResult.PASS;
		}
		ItemStack ammoStack = ammo.stack();
		PotatoCannonProjectileType projectileType = ammo.type();

		if (level.isClientSide()) {
			PotatoCannonClient.RENDER_HANDLER.dontAnimateItem(hand);
			return InteractionResult.SUCCESS;
		}

		Vec3 barrelPos = ShootableGadgetItemMethods.getGunBarrelVec(player, hand == InteractionHand.MAIN_HAND,
			new Vec3(.75f, -0.15f, 1.5f));
		Vec3 correction =
			ShootableGadgetItemMethods.getGunBarrelVec(player, hand == InteractionHand.MAIN_HAND, new Vec3(-.05f, 0, 0))
				.subtract(player.position()
					.add(0, player.getEyeHeight(), 0));

		Vec3 lookVec = player.getLookAngle();
		Vec3 motion = lookVec.add(correction)
			.normalize()
			.scale(2)
			.scale(projectileType.velocityMultiplier());

		float soundPitch = projectileType.soundPitch() + (level.getRandom().nextFloat() - .5f) / 4f;

		boolean spray = projectileType.split() > 1;
		Vec3 sprayBase = VecHelper.rotate(new Vec3(0, 0.1, 0), 360 * level.getRandom().nextFloat(), Axis.Z);
		float sprayChange = 360f / projectileType.split();

		ItemStack ammoStackCopy = ammoStack.copy();

		for (int i = 0; i < projectileType.split(); i++) {
			PotatoProjectileEntity projectile = new PotatoProjectileEntity(AllEntityTypes.POTATO_PROJECTILE.get(), level);
			projectile.setItem(ammoStackCopy);
			projectile.setEnchantmentEffectsFromCannon(heldStack);

			Vec3 splitMotion = motion;
			if (spray) {
				float imperfection = 40 * (level.getRandom().nextFloat() - 0.5f);
				Vec3 sprayOffset = VecHelper.rotate(sprayBase, i * sprayChange + imperfection, Axis.Z);
				splitMotion = splitMotion.add(VecHelper.lookAt(sprayOffset, motion));
			}

			if (i != 0)
				projectile.recoveryChance = 0;

			projectile.setPos(barrelPos.x, barrelPos.y, barrelPos.z);
			projectile.setDeltaMovement(splitMotion);
			projectile.setOwner(player);
			level.addFreshEntity(projectile);
		}

		if (!player.isCreative()) {
			ammoStack.shrink(1);
			if (ammoStack.isEmpty())
				player.getInventory().removeItem(ammoStack);
		}

		if (!BacktankUtil.canAbsorbDamage(player, maxUses()))
			heldStack.hurtAndBreak(1, player, hand.asEquipmentSlot());

		ShootableGadgetItemMethods.applyCooldown(player, heldStack, hand, s -> s.getItem() instanceof PotatoCannonItem, projectileType.reloadTicks());
		ShootableGadgetItemMethods.sendPackets(player,
			b -> new PotatoCannonPacket(barrelPos, lookVec.normalize(), ammoStackCopy, hand, soundPitch, b));
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		Player player = BacktankUtil.ClientPlayer.get();
		if (player == null) {
			super.appendHoverText(stack, context, display, tooltip, flag);
			return;
		}

		Ammo ammo = getAmmo(player, stack);
		if (ammo == null) {
			super.appendHoverText(stack, context, display, tooltip, flag);
			return;
		}
		ItemStack ammoStack = ammo.stack();
		PotatoCannonProjectileType type = ammo.type();

		HolderLookup.Provider registries = context.registries();
		if (registries == null)
			return;

		HolderLookup<Enchantment> lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
		int power = stack.getEnchantmentLevel(lookup.getOrThrow(Enchantments.POWER));
		int punch = stack.getEnchantmentLevel(lookup.getOrThrow(Enchantments.PUNCH));
		final float additionalDamageMult = 1 + power * .2f;
		final float additionalKnockback = punch * .5f;

		String _attack = "potato_cannon.ammo.attack_damage";
		String _reload = "potato_cannon.ammo.reload_ticks";
		String _knockback = "potato_cannon.ammo.knockback";

		tooltip.accept(CommonComponents.EMPTY);
		tooltip.accept(Component.translatable(ammoStack.getItem().getDescriptionId()).append(Component.literal(":"))
			.withStyle(ChatFormatting.GRAY));
		MutableComponent spacing = CommonComponents.space();
		ChatFormatting green = ChatFormatting.GREEN;
		ChatFormatting darkGreen = ChatFormatting.DARK_GREEN;

		float damageF = type.damage() * additionalDamageMult;
		MutableComponent damage = Component.literal(damageF == Mth.floor(damageF) ? "" + Mth.floor(damageF) : "" + damageF);
		MutableComponent reloadTicks = Component.literal("" + type.reloadTicks());
		MutableComponent knockback =
			Component.literal("" + (type.knockback() + additionalKnockback));

		damage = damage.withStyle(additionalDamageMult > 1 ? green : darkGreen);
		knockback = knockback.withStyle(additionalKnockback > 0 ? green : darkGreen);
		reloadTicks = reloadTicks.withStyle(darkGreen);

		tooltip.accept(spacing.plainCopy()
			.append(CreateLang.translateDirect(_attack, damage)
				.withStyle(darkGreen)));
		tooltip.accept(spacing.plainCopy()
			.append(CreateLang.translateDirect(_reload, reloadTicks)
				.withStyle(darkGreen)));
		tooltip.accept(spacing.plainCopy()
			.append(CreateLang.translateDirect(_knockback, knockback)
				.withStyle(darkGreen)));
	}

	@Override
	public boolean canDestroyBlock(ItemStack stack, BlockState state, Level level, BlockPos pos, LivingEntity user) {
		return false;
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || newStack.getItem() != oldStack.getItem();
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		if (enchantment.is(Enchantments.INFINITY))
			return false;
		if (enchantment.is(Enchantments.LOOTING))
			return true;
		return super.supportsEnchantment(stack, enchantment);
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
		return AllConfigs.maxPotatoCannonShots();
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
		return true;
	}


	public record Ammo(ItemStack stack, PotatoCannonProjectileType type) {
	}
}
