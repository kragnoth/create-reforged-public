package com.simibubi.create.foundation.gui.widget;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.lib.gui.widget.AbstractSimiWidget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class Indicator extends AbstractSimiWidget {

	public State state;

	public Indicator(int x, int y, Component tooltip) {
		super(x, y, AllGuiTextures.INDICATOR.getWidth(), AllGuiTextures.INDICATOR.getHeight());
		this.state = State.OFF;
	}

	@Override
	public void doRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (!visible)
			return;
		AllGuiTextures toDraw = switch (state) {
			case ON -> AllGuiTextures.INDICATOR_WHITE;
			case OFF -> AllGuiTextures.INDICATOR;
			case RED -> AllGuiTextures.INDICATOR_RED;
			case YELLOW -> AllGuiTextures.INDICATOR_YELLOW;
			case GREEN -> AllGuiTextures.INDICATOR_GREEN;
		};
		toDraw.render(graphics, getX(), getY());
	}

	public enum State {
		OFF, ON, RED, YELLOW, GREEN;
	}
}
