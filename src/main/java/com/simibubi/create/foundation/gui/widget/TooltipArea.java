package com.simibubi.create.foundation.gui.widget;

import net.minecraft.client.input.MouseButtonEvent;
import java.util.List;

import com.simibubi.create.foundation.lib.gui.widget.AbstractSimiWidget;
import net.minecraft.network.chat.Component;

public class TooltipArea extends AbstractSimiWidget {

	public TooltipArea(int x, int y, int width, int height) {
		super(x, y, width, height);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return false;
	}

	public TooltipArea withTooltip(List<Component> tooltip) {
		this.toolTip = tooltip;
		return this;
	}

}
