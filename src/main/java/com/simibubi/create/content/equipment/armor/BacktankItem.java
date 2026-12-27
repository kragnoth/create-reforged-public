package com.simibubi.create.content.equipment.armor;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;

public class BacktankItem extends BlockItem {
	public static final EquipmentSlot SLOT = EquipmentSlot.CHEST;
	public static final int BAR_COLOR = 0xEFEFEF;

	public BacktankItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Nullable
	public static BacktankItem getWornBy(Entity entity) {
		if (!(entity instanceof LivingEntity livingEntity))
			return null;
		if (!(livingEntity.getItemBySlot(SLOT)
			.getItem() instanceof BacktankItem item))
			return null;
		return item;
	}

	public ItemStack getMaxAirStack() {
		ItemStack stack = getDefaultInstance();
		stack.set(AllDataComponents.BACKTANK_AIR.get(), BacktankUtil.maxAirWithoutEnchants());
		return stack;
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
		if (enchantment.is(Enchantments.MENDING) || enchantment.is(Enchantments.UNBREAKING))
			return false;
		return super.supportsEnchantment(stack, enchantment);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * Mth.clamp(getRemainingAir(stack) / ((float) BacktankUtil.maxAir(stack)), 0, 1));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return BAR_COLOR;
	}

	public static int getRemainingAir(ItemStack stack) {
		return stack.getOrDefault(AllDataComponents.BACKTANK_AIR.get(), 0);
	}
}
