package com.simibubi.create.content.logistics.filter;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.recipe.ItemCopyingRecipe.SupportsItemCopying;
import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public abstract class FilterItem extends Item implements MenuProvider, SupportsItemCopying {
	public static ListFilterItem regular(Properties properties) {
		return new ListFilterItem(properties);
	}

	public static AttributeFilterItem attribute(Properties properties) {
		return new AttributeFilterItem(properties);
	}

	protected FilterItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() == null)
			return InteractionResult.PASS;
		return use(context.getLevel(), context.getPlayer(), context.getHand());
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
		Consumer<Component> tooltip, TooltipFlag flag) {
		if (Minecraft.getInstance()
			.hasShiftDown())
			return;
		List<Component> makeSummary = makeSummary(stack);
		if (makeSummary.isEmpty())
			return;
		tooltip.accept(CommonComponents.SPACE);
		makeSummary.forEach(tooltip);
	}

	public abstract List<Component> makeSummary(ItemStack filter);

	@Override
	public InteractionResult use(Level world, Player player, InteractionHand hand) {
		ItemStack heldItem = player.getItemInHand(hand);

		if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
			if (!world.isClientSide() && player instanceof ServerPlayer serverPlayer)
				serverPlayer.openMenu(this, buf -> ItemStack.STREAM_CODEC.encode(buf, heldItem));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public abstract AbstractContainerMenu createMenu(int id, Inventory inv, Player player);

	@Override
	public Component getDisplayName() {
		return components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY);
	}

	public static boolean testDirect(ItemStack filter, ItemStack stack, boolean matchNBT) {
		boolean packages = com.simibubi.create.content.logistics.box.PackageItem.isPackage(filter)
			&& com.simibubi.create.content.logistics.box.PackageItem.isPackage(stack);
		if (matchNBT) {
			if (packages)
				return doPackagesHaveSameData(filter, stack);
			return ItemStack.isSameItemSameComponents(filter, stack);
		}
		if (packages)
			return true;
		return ItemHelper.sameItem(filter, stack);
	}

	public static boolean doPackagesHaveSameData(ItemStack a, ItemStack b) {
		if (a.isEmpty())
			return false;
		return packageData(a).equals(packageData(b));
	}

	private static DataComponentPatch packageData(ItemStack stack) {
		return stack.getComponentsPatch()
			.forget(type -> type == AllDataComponents.PACKAGE_ORDER_DATA.get()
				|| type == AllDataComponents.PACKAGE_ORDER_CONTEXT.get());
	}

	public List<DataComponentType<?>> getComponentTypes() {
		return List.of(getComponentType());
	}

	@Override
	public abstract DataComponentType<?> getComponentType();

	public abstract FilterItemStack makeStackWrapper(ItemStack filter);

	public abstract ItemStack[] getFilterItems(ItemStack stack);
}
