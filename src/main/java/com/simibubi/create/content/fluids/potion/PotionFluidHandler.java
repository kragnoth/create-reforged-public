package com.simibubi.create.content.fluids.potion;

import java.util.function.Consumer;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.fluids.potion.PotionFluid.BottleType;
import com.simibubi.create.foundation.fluid.FluidHelper;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStackTemplate;
import com.simibubi.create.Create;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class PotionFluidHandler {
	public static final TagKey<Item> NOT_POTION = ItemTags.create(Create.asResource("not_potion"));

	public static boolean isPotionItem(ItemStack stack) {
		if (!(stack.getItem() instanceof PotionItem) || stack.is(NOT_POTION))
			return false;
		ItemStackTemplate remainder = stack.getCraftingRemainder();
		return remainder == null || !(remainder.create()
			.getItem() instanceof BucketItem);
	}

	public static Pair<FluidStack, ItemStack> emptyPotion(ItemStack stack, boolean simulate) {
		FluidStack fluid = getFluidFromPotionItem(stack);
		if (!simulate)
			stack.shrink(1);
		return Pair.of(fluid, new ItemStack(Items.GLASS_BOTTLE));
	}

	public static SizedFluidIngredient potionIngredient(Holder<Potion> potion, int amount) {
		FluidStack stack = FluidHelper.copyStackWithAmount(PotionFluidHandler
			.getFluidFromPotionItem(PotionContents.createItemStack(Items.POTION, potion)), amount);
		return new SizedFluidIngredient(DataComponentFluidIngredient.of(false, stack), amount);
	}

	public static FluidStack getFluidFromPotionItem(ItemStack stack) {
		PotionContents potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		BottleType bottleTypeFromItem = bottleTypeFromItem(stack.getItem());
		if (potion.is(Potions.WATER) && potion.customEffects().isEmpty() && bottleTypeFromItem == BottleType.REGULAR)
			return new FluidStack(Fluids.WATER, 250);
		FluidStack fluid = getFluidFromPotion(potion, bottleTypeFromItem, 250);
		fluid.set(AllDataComponents.POTION_FLUID_BOTTLE_TYPE.get(), bottleTypeFromItem);
		return fluid;
	}

	public static FluidStack getFluidFromPotion(PotionContents potionContents, BottleType bottleType, int amount) {
		if (potionContents.is(Potions.WATER) && bottleType == BottleType.REGULAR)
			return new FluidStack(Fluids.WATER, amount);
		return PotionFluid.of(amount, potionContents, bottleType);
	}

	public static BottleType bottleTypeFromItem(Item item) {
		if (item == Items.LINGERING_POTION)
			return BottleType.LINGERING;
		if (item == Items.SPLASH_POTION)
			return BottleType.SPLASH;
		return BottleType.REGULAR;
	}

	public static ItemLike itemFromBottleType(BottleType type) {
		return switch (type) {
			case LINGERING -> Items.LINGERING_POTION;
			case SPLASH -> Items.SPLASH_POTION;
			default -> Items.POTION;
		};
	}

	public static int getRequiredAmountForFilledBottle(ItemStack stack, FluidStack availableFluid) {
		return 250;
	}

	public static ItemStack fillBottle(ItemStack stack, FluidStack availableFluid) {
		ItemStack potionStack = new ItemStack(itemFromBottleType(availableFluid.getOrDefault(AllDataComponents.POTION_FLUID_BOTTLE_TYPE.get(), BottleType.REGULAR)));
		potionStack.set(DataComponents.POTION_CONTENTS, availableFluid.get(DataComponents.POTION_CONTENTS));
		return potionStack;
	}

	public static void addPotionTooltip(FluidStack fs, Consumer<Component> tooltipAdder, float durationFactor,
		float tickRate) {
		PotionContents.addPotionTooltip(fs.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
			.getAllEffects(), tooltipAdder, durationFactor, tickRate);
	}

}
