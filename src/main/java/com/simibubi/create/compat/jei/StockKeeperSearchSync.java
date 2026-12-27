package com.simibubi.create.compat.jei;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.logistics.stockTicker.StockSearchSync;

import mezz.jei.api.runtime.IJeiRuntime;

record StockKeeperSearchSync(IJeiRuntime runtime) implements StockSearchSync {

	@Override
	public boolean slotSync() {
		return false;
	}

	@Override
	public void set(String value) {
		runtime.getIngredientFilter()
			.setFilterText(value);
	}

	@Override
	public @Nullable String get(boolean force) {
		if (!force && !runtime.getIngredientListOverlay()
			.hasKeyboardFocus())
			return null;
		return runtime.getIngredientFilter()
			.getFilterText();
	}
}
