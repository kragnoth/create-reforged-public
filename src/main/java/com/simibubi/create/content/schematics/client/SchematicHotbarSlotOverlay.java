package com.simibubi.create.content.schematics.client;

import com.mojang.blaze3d.platform.Window;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class SchematicHotbarSlotOverlay  {

	public void renderOn(GuiGraphicsExtractor graphics, int slot) {
		Window mainWindow = Minecraft.getInstance().getWindow();
		int x = mainWindow.getGuiScaledWidth() / 2 - 88;
		int y = mainWindow.getGuiScaledHeight() - 19;
		AllGuiTextures.SCHEMATIC_SLOT.render(graphics, x + 20 * slot, y);
		Minecraft mc = Minecraft.getInstance();
		ItemStack stack = mc.player.getInventory()
			.getItem(slot);
		graphics.item(mc.player, stack, x + 20 * slot, y, slot + 1);
		graphics.itemDecorations(mc.font, stack, x + 20 * slot, y);
	}

}
