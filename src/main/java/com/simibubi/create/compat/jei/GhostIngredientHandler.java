package com.simibubi.create.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.logistics.filter.AttributeFilterScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.menu.GhostItemMenu;
import com.simibubi.create.foundation.gui.menu.GhostItemSubmitPacket;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@SuppressWarnings("rawtypes")
public class GhostIngredientHandler implements IGhostIngredientHandler<AbstractSimiContainerScreen> {

	@Override
	public <I> List<Target<I>> getTargetsTyped(AbstractSimiContainerScreen gui, ITypedIngredient<I> ingredient,
		boolean doStart) {
		List<Target<I>> targets = new ArrayList<>();
		if (!(gui.getMenu() instanceof GhostItemMenu<?> menu) || ingredient.getType() != VanillaTypes.ITEM_STACK)
			return targets;

		boolean isAttributeFilter = gui instanceof AttributeFilterScreen;
		for (int i = 36; i < menu.slots.size(); i++) {
			Slot slot = menu.slots.get(i);
			if (slot.isActive())
				targets.add(new GhostTarget<>(menu, new Rect2i(gui.getGuiLeft() + slot.x, gui.getGuiTop() + slot.y, 16, 16),
					i - 36, isAttributeFilter));
			if (isAttributeFilter)
				break;
		}
		return targets;
	}

	@Override
	public void onComplete() {}

	private record GhostTarget<I>(GhostItemMenu<?> menu, Rect2i getArea, int slot, boolean isAttributeFilter)
		implements Target<I> {

		@Override
		public void accept(I ingredient) {
			ItemStack stack = ((ItemStack) ingredient).copyWithCount(1);
			menu.ghostInventory.setStackInSlot(slot, stack);
			if (isAttributeFilter)
				return;
			ClientPacketDistributor.sendToServer(new GhostItemSubmitPacket(stack, slot));
		}
	}

}
