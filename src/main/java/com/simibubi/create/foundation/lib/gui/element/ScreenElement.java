package com.simibubi.create.foundation.lib.gui.element;


import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ScreenElement extends net.createmod.catnip.api.client.gui.element.ScreenElement {

	@Override
	void render(GuiGraphicsExtractor graphics, int x, int y);

}
