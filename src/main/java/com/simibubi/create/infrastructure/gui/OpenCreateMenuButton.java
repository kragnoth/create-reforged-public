package com.simibubi.create.infrastructure.gui;

import java.util.List;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.config.CClient;

import net.createmod.catnip.api.client.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

public class OpenCreateMenuButton extends Button {

	private static final Identifier ICON = Create.asResource("textures/item/goggles.png");

	public OpenCreateMenuButton(int x, int y) {
		super(x, y, 20, 20, CommonComponents.EMPTY, OpenCreateMenuButton::click, DEFAULT_NARRATION);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		extractDefaultSprite(graphics);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ICON, getX() + 2, getY() + 2, 0, 0, 16, 16, 16, 16);
	}

	public static void click(Button b) {
		ScreenOpener.open(new CreateMainMenuScreen(Minecraft.getInstance().screen));
	}

	public record SingleMenuRow(String leftTextKey, String rightTextKey) {
		public SingleMenuRow(String centerTextKey) {
			this(centerTextKey, centerTextKey);
		}
	}

	public record MenuRows(List<SingleMenuRow> rows) {
		public static final MenuRows MAIN_MENU = new MenuRows(List.of(
			new SingleMenuRow("menu.singleplayer"),
			new SingleMenuRow("menu.multiplayer"),
			new SingleMenuRow("fml.menu.mods", "menu.online"),
			new SingleMenuRow("options.language", "options.accessibility")
		));

		public static final MenuRows INGAME_MENU = new MenuRows(List.of(
			new SingleMenuRow("menu.returnToGame"),
			new SingleMenuRow("gui.advancements", "gui.stats"),
			new SingleMenuRow("menu.sendFeedback", "menu.reportBugs"),
			new SingleMenuRow("menu.options", "menu.shareToLan"),
			new SingleMenuRow("menu.returnToMenu")
		));
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	public static class OpenConfigButtonHandler {

		@SubscribeEvent
		static void onGuiInit(ScreenEvent.Init.Post event) {
			Screen screen = event.getScreen();

			MenuRows menu;
			int rowIdx;
			int offsetX;
			if (screen instanceof TitleScreen) {
				menu = MenuRows.MAIN_MENU;
				rowIdx = CClient.mainMenuConfigButtonRow();
				offsetX = CClient.mainMenuConfigButtonOffsetX();
			} else if (screen instanceof PauseScreen) {
				menu = MenuRows.INGAME_MENU;
				rowIdx = CClient.ingameMenuConfigButtonRow();
				offsetX = CClient.ingameMenuConfigButtonOffsetX();
			} else {
				return;
			}

			if (rowIdx == 0)
				return;

			boolean onLeft = offsetX < 0;
			SingleMenuRow row = menu.rows()
				.get(rowIdx - 1);
			String targetMessage = I18n.get(onLeft ? row.leftTextKey() : row.rightTextKey());

			event.getListenersList()
				.stream()
				.filter(AbstractWidget.class::isInstance)
				.map(AbstractWidget.class::cast)
				.filter(w -> w.getMessage()
					.getString()
					.equals(targetMessage))
				.findFirst()
				.ifPresent(w -> event.addListener(
					new OpenCreateMenuButton(w.getX() + offsetX + (onLeft ? -20 : w.getWidth()), w.getY())));
		}

	}

}
