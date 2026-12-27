package com.simibubi.create.content.equipment.goggles;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.lib.gui.AbstractSimiScreen;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.CClient;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class GoggleConfigScreen extends AbstractSimiScreen {

	private int offsetX;
	private int offsetY;
	private final List<Component> tooltip;

	public GoggleConfigScreen() {
		Component componentSpacing = Component.literal("    ");
		tooltip = new ArrayList<>();
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay1")));
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay2")
				.withStyle(ChatFormatting.GRAY)));
		tooltip.add(CommonComponents.EMPTY);
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay3")));
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay4")));
		tooltip.add(CommonComponents.EMPTY);
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay5")
				.withStyle(ChatFormatting.GRAY)));
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay6")
				.withStyle(ChatFormatting.GRAY)));
		tooltip.add(CommonComponents.EMPTY);
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay7")));
		tooltip.add(componentSpacing.plainCopy()
			.append(CreateLang.translateDirect("gui.config.overlay8")));
	}

	@Override
	protected void init() {
		this.width = minecraft.getWindow()
			.getGuiScaledWidth();
		this.height = minecraft.getWindow()
			.getGuiScaledHeight();

		offsetX = CClient.overlayOffsetX();
		offsetY = CClient.overlayOffsetY();
	}

	@Override
	public void removed() {
		CClient.OVERLAY_OFFSET_X.set(offsetX);
		CClient.OVERLAY_OFFSET_Y.set(offsetY);
		CClient.SPEC.save();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		updateOffset(event.x(), event.y());

		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		updateOffset(event.x(), event.y());

		return true;
	}

	private void updateOffset(double windowX, double windowY) {
		offsetX = (int) (windowX - (this.width / 2));
		offsetY = (int) (windowY - (this.height / 2));

		int tooltipTextWidth = tooltipTextWidth();
		int tooltipHeight = tooltipHeight();

		offsetX = Mth.clamp(offsetX, -(width / 2) - 5, (width / 2) - tooltipTextWidth - 20);
		offsetY = Mth.clamp(offsetY, -(height / 2) + 17, (height / 2) - tooltipHeight + 5);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int posX = this.width / 2 + offsetX;
		int posY = this.height / 2 + offsetY;
		GoggleOverlayRenderer.drawHoveringText(graphics, font, tooltip, posX, posY, width, height, tooltipTextWidth(),
			tooltipHeight(), 1);
		graphics.item(AllItems.GOGGLES.toStack(), posX + 10, posY - 16);
	}

	private int tooltipTextWidth() {
		int tooltipTextWidth = 0;
		for (Component textLine : tooltip)
			tooltipTextWidth = Math.max(tooltipTextWidth, font.width(textLine));
		return tooltipTextWidth;
	}

	private int tooltipHeight() {
		return 10 + (tooltip.size() - 1) * 10;
	}
}
