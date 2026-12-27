package com.simibubi.create.compat.jei;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.stockTicker.CraftableBigItemStack;
import com.simibubi.create.content.logistics.stockTicker.CraftableInput;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.foundation.utility.CreateLang;

import it.unimi.dsi.fastutil.ints.IntSet;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public class StockKeeperTransferHandler implements IUniversalRecipeTransferHandler<StockKeeperRequestMenu> {

	private final IRecipeTransferHandlerHelper helper;

	public StockKeeperTransferHandler(IRecipeTransferHandlerHelper helper) {
		this.helper = helper;
	}

	@Override
	public Class<? extends StockKeeperRequestMenu> getContainerClass() {
		return StockKeeperRequestMenu.class;
	}

	@Override
	public Optional<MenuType<StockKeeperRequestMenu>> getMenuType() {
		return Optional.of(AllMenuTypes.STOCK_KEEPER_REQUEST.get());
	}

	@Override
	public @Nullable IRecipeTransferError transferRecipe(StockKeeperRequestMenu container, Object object,
		IRecipeSlotsView recipeSlots, Player player, boolean maxTransfer, boolean doTransfer) {
		if (!(object instanceof RecipeHolder<?> holder)
			|| !(container.screenReference instanceof StockKeeperRequestScreen screen))
			return helper.createInternalError();

		List<IRecipeSlotView> inputSlots = recipeSlots.getSlotViews(RecipeIngredientRole.INPUT);
		boolean crafting = holder.value() instanceof CraftingRecipe && inputSlots.size() <= 9;
		CraftableInput input = CraftableInput.create(crafting);
		int used = 0;
		for (int i = 0; i < inputSlots.size(); i++) {
			List<ItemStack> stacks = inputSlots.get(i)
				.getItemStacks()
				.toList();
			if (stacks.isEmpty())
				continue;
			for (int n = 0; n < stacks.getFirst()
				.getCount(); n++, used++)
				input.add(stacks.stream()
					.map(s -> s.copyWithCount(1))
					.toList(), i);
		}
		if (used == 0 || used > 9)
			return helper.createInternalError();

		Optional<ItemStack> result = recipeSlots.getSlotViews(RecipeIngredientRole.OUTPUT)
			.stream()
			.flatMap(IRecipeSlotView::getItemStacks)
			.findFirst();
		if (result.isEmpty())
			return error("gui.stock_keeper.recipe_result_empty");

		for (CraftableBigItemStack cbis : screen.recipesToOrder)
			if (cbis.id.equals(holder.id()
				.identifier()))
				return error("gui.stock_keeper.already_ordering_recipe");

		if (screen.itemsToOrder.size() >= 9)
			return error("gui.stock_keeper.slots_full");

		InventorySummary summary = screen.getMenu().contentHolder.getLastClientsideStockSnapshotAsSummary();
		if (summary == null)
			return helper.createInternalError();

		List<BigItemStack> available = summary.getStacksByCount();
		IntSet missing = input.getMissing(available);
		if (!missing.isEmpty())
			return helper.createUserErrorForMissingSlots(CreateLang.translate("gui.stock_keeper.not_in_stock")
				.component(), missing.intStream()
					.mapToObj(inputSlots::get)
					.toList());

		if (!doTransfer)
			return null;

		CraftableBigItemStack cbis = new CraftableBigItemStack(holder.id()
			.identifier(), input, result.get());
		screen.recipesToOrder.add(cbis);
		screen.searchBox.setValue("");
		screen.refreshSearchNextTick = true;
		screen.requestCraftable(cbis, maxTransfer ? cbis.stack.getMaxStackSize() : 1);
		return null;
	}

	private IRecipeTransferError error(String key) {
		return helper.createUserErrorWithTooltip(CreateLang.translate(key)
			.component());
	}
}
