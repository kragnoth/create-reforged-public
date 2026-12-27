package com.simibubi.create.compat.jei;

import java.util.Optional;

import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;

import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IIngredientManager;

record StockKeeperGuiContainerHandler(IIngredientManager ingredientManager)
	implements IGuiContainerHandler<StockKeeperRequestScreen> {

	@Override
	public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(StockKeeperRequestScreen screen,
		double mouseX, double mouseY) {
		return screen.getHoveredIngredient((int) mouseX, (int) mouseY)
			.flatMap(pair -> ingredientManager.createClickableIngredient(pair.getFirst(), pair.getSecond(), true));
	}
}
