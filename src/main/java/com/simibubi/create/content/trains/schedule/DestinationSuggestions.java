package com.simibubi.create.content.trains.schedule;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.lib.data.IntAttached;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.util.Mth;

public class DestinationSuggestions {

	private static final int LINES = 7;
	private static final int FILL_COLOR = 0xee_303030;

	private final Minecraft minecraft;
	private final EditBox textBox;
	private final Font font;
	private final List<IntAttached<String>> viableStations;
	private final boolean anchorToBottom;
	private final int yOffset;

	private String previous = "<>";
	private boolean active;
	private boolean allowSuggestions;
	private @Nullable SuggestionsList suggestions;
	List<String> currentSuggestions = List.of();

	public DestinationSuggestions(Minecraft pMinecraft, Screen pScreen, EditBox pInput, Font pFont,
		List<IntAttached<String>> viableStations, boolean anchorToBottom, int yOffset) {
		this.minecraft = pMinecraft;
		this.textBox = pInput;
		this.font = pFont;
		this.viableStations = viableStations;
		this.anchorToBottom = anchorToBottom;
		this.yOffset = yOffset;
		active = false;
	}

	public void setAllowSuggestions(boolean allowSuggestions) {
		this.allowSuggestions = allowSuggestions;
		if (!allowSuggestions)
			suggestions = null;
	}

	public void tick() {
		if (suggestions == null)
			textBox.setSuggestion("");
		if (active == textBox.isFocused())
			return;
		active = textBox.isFocused();
		updateCommandInfo();
	}

	public void updateCommandInfo() {
		if (textBox.getValue()
			.length() < textBox.getCursorPosition())
			return;

		String trimmed = textBox.getValue()
			.substring(0, textBox.getCursorPosition());

		if (!textBox.getHighlighted()
			.isBlank())
			trimmed = trimmed.replace(textBox.getHighlighted(), "");

		final String value = trimmed;

		if (value.equals(previous))
			return;
		if (!active) {
			suggestions = null;
			return;
		}

		previous = value;
		currentSuggestions = viableStations.stream()
			.filter(ia -> !ia.getValue()
				.equals(value) && ia.getValue()
					.toLowerCase()
					.startsWith(value.toLowerCase()))
			.sorted((ia1, ia2) -> Integer.compare(ia1.getFirst(), ia2.getFirst()))
			.map(IntAttached::getValue)
			.toList();

		showSuggestions(false);
	}

	public void showSuggestions(boolean pNarrateFirstSuggestion) {
		if (currentSuggestions.isEmpty() || !allowSuggestions) {
			suggestions = null;
			return;
		}

		int width = 0;
		for (String suggestion : currentSuggestions)
			width = Math.max(width, this.font.width(suggestion));
		int x = Mth.clamp(textBox.getScreenX(0), 0, textBox.getScreenX(0) + textBox.getInnerWidth() - width);
		suggestions = new SuggestionsList(x, 72 + yOffset, width, currentSuggestions);
	}

	public boolean isEmpty() {
		return viableStations.isEmpty();
	}

	public void hide() {
		suggestions = null;
	}

	public boolean isVisible() {
		return suggestions != null;
	}

	public boolean keyPressed(KeyEvent event) {
		return suggestions != null && suggestions.keyPressed(event);
	}

	public boolean mouseScrolled(double scroll) {
		return suggestions != null && suggestions.mouseScrolled(Mth.clamp(scroll, -1.0, 1.0));
	}

	public boolean mouseClicked(MouseButtonEvent event) {
		return suggestions != null && suggestions.mouseClicked((int) event.x(), (int) event.y());
	}

	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (suggestions != null)
			suggestions.extractRenderState(graphics, mouseX, mouseY);
	}

	private class SuggestionsList {
		private final Rect2i rect;
		private final String originalContents;
		private final List<String> suggestionList;
		private int offset;
		private int current;
		private int lastMouseX;
		private int lastMouseY;
		private boolean tabCycles;

		private SuggestionsList(int x, int y, int width, List<String> suggestionList) {
			int height = Math.min(suggestionList.size(), LINES) * 12;
			int listX = x - (textBox.isBordered() ? 0 : 1);
			int listY = anchorToBottom ? y - 3 - height : y - (textBox.isBordered() ? 1 : 0);
			this.rect = new Rect2i(listX, listY, width + 1, height);
			this.originalContents = textBox.getValue();
			this.suggestionList = suggestionList;
			select(0);
		}

		private void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
			int left = rect.getX();
			int top = rect.getY();
			int right = left + rect.getWidth();
			int bottom = top + rect.getHeight();
			int limit = Math.min(suggestionList.size(), LINES);
			boolean hasPrevious = offset > 0;
			boolean hasNext = suggestionList.size() > offset + limit;
			boolean mouseMoved = lastMouseX != mouseX || lastMouseY != mouseY;
			lastMouseX = mouseX;
			lastMouseY = mouseY;

			if (hasPrevious || hasNext) {
				graphics.fill(left, top - 1, right, top, FILL_COLOR);
				graphics.fill(left, bottom, right, bottom + 1, FILL_COLOR);
				for (int x = 0; x < rect.getWidth(); x += 2) {
					if (hasPrevious)
						graphics.fill(left + x, top - 1, left + x + 1, top, -1);
					if (hasNext)
						graphics.fill(left + x, bottom, left + x + 1, bottom + 1, -1);
				}
			}

			for (int i = 0; i < limit; i++) {
				int lineTop = top + 12 * i;
				graphics.fill(left, lineTop, right, lineTop + 12, FILL_COLOR);
				if (mouseMoved && mouseX > left && mouseX < right && mouseY > lineTop && mouseY < lineTop + 12)
					select(i + offset);
				graphics.text(font, suggestionList.get(i + offset), left + 1, lineTop + 2,
					i + offset == current ? 0xFFFFFF00 : 0xFFAAAAAA);
			}
		}

		private boolean mouseClicked(int x, int y) {
			if (!rect.contains(x, y))
				return false;
			int line = (y - rect.getY()) / 12 + offset;
			if (line >= 0 && line < suggestionList.size()) {
				select(line);
				useSuggestion();
			}
			return true;
		}

		private boolean mouseScrolled(double scroll) {
			int mouseX = (int) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
			int mouseY = (int) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
			if (!rect.contains(mouseX, mouseY))
				return false;
			offset = Mth.clamp((int) (offset - scroll), 0, Math.max(suggestionList.size() - LINES, 0));
			return true;
		}

		private boolean keyPressed(KeyEvent event) {
			if (event.isUp()) {
				cycle(-1);
				tabCycles = false;
				return true;
			}
			if (event.isDown()) {
				cycle(1);
				tabCycles = false;
				return true;
			}
			if (event.isCycleFocus()) {
				if (tabCycles)
					cycle(event.hasShiftDown() ? -1 : 1);
				useSuggestion();
				return true;
			}
			if (event.isEscape()) {
				hide();
				textBox.setSuggestion(null);
				return true;
			}
			return false;
		}

		private void cycle(int direction) {
			select(current + direction);
			int last = Math.max(suggestionList.size() - LINES, 0);
			if (current < offset)
				offset = Mth.clamp(current, 0, last);
			else if (current > offset + LINES - 1)
				offset = Mth.clamp(current - LINES, 0, last);
		}

		private void select(int index) {
			current = Math.floorMod(index, suggestionList.size());
			String full = suggestionList.get(current);
			String typed = textBox.getValue();
			textBox.setSuggestion(full.startsWith(typed) ? full.substring(typed.length()) : null);
		}

		private void useSuggestion() {
			textBox.setValue(suggestionList.get(current));
			textBox.moveCursorToEnd(false);
			select(current);
			tabCycles = true;
		}
	}

}
