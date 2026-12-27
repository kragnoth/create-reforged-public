package com.simibubi.create.content.logistics.factoryBoard;

import java.util.Collections;
import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class FactoryPanelSetItemScreen extends AbstractSimiContainerScreen<FactoryPanelSetItemMenu> {

	private IconButton confirmButton;
	private List<Rect2i> extraAreas = Collections.emptyList();

	public FactoryPanelSetItemScreen(FactoryPanelSetItemMenu container, Inventory inv, Component title) {
		super(container, inv, title, AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getWidth(),
			AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getHeight() + AllGuiTextures.PLAYER_INVENTORY.getHeight());
	}

	@Override
	protected void init() {
		int bgHeight = AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getHeight();
		int bgWidth = AllGuiTextures.FACTORY_GAUGE_SET_ITEM.getWidth();
		super.init();
		clearWidgets();
		int x = getGuiLeft();
		int y = getGuiTop();

		confirmButton = new IconButton(x + bgWidth - 40, y + bgHeight - 25, AllIcons.I_CONFIRM);
		confirmButton.withCallback(() -> minecraft.player.closeContainer());
		addRenderableWidget(confirmButton);
		
		extraAreas = List.of(new Rect2i(x + bgWidth, y + bgHeight - 30, 40, 20));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
		super.extractBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
		int x = getGuiLeft();
		int y = getGuiTop();
		AllGuiTextures.FACTORY_GAUGE_SET_ITEM.render(pGuiGraphics, x - 5, y);
		renderPlayerInventory(pGuiGraphics, x + 5, y + 94);

		ItemStack stack = new ItemStack(AllBlocks.FACTORY_GAUGE.get());
		Component title = CreateLang.translate("gui.factory_panel.place_item_to_monitor")
			.component();
		pGuiGraphics.text(font, title, x + imageWidth / 2 - font.width(title) / 2 - 5, y + 4, 0xFF3D3C48, false);

		pGuiGraphics.pose()
			.pushMatrix();
		pGuiGraphics.pose()
			.translate(x + 180, y + 48);
		pGuiGraphics.pose()
			.scale(3, 3);
		pGuiGraphics.fakeItem(stack, 0, 0);
		pGuiGraphics.pose()
			.popMatrix();
	}
	
	@Override
	public List<Rect2i> getExtraAreas() {
		return extraAreas;
	}

}
