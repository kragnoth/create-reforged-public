package com.simibubi.create.infrastructure.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.compat.jei.animation.MachineCanvas;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.lib.gui.AbstractSimiScreen;
import com.simibubi.create.foundation.lib.lang.FontHelper.Palette;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.api.client.gui.ScreenOpener;
import net.createmod.catnip.api.client.gui.element.BoxElement;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.theme.Color;
import net.createmod.ponder.impl.client.gui.PonderTagIndexScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.neoforged.fml.ModList;

public class CreateMainMenuScreen extends AbstractSimiScreen {

	private static final Component CURSEFORGE_TOOLTIP = Component.literal("CurseForge")
		.withStyle(s -> s.withColor(0xFC785C)
			.withBold(true));
	private static final Component MODRINTH_TOOLTIP = Component.literal("Modrinth")
		.withStyle(s -> s.withColor(0x3FD32B)
			.withBold(true));

	public static final String CURSEFORGE_LINK = "https://www.curseforge.com/minecraft/mc-mods/create";
	public static final String MODRINTH_LINK = "https://modrinth.com/mod/create";
	public static final String ISSUE_TRACKER_LINK = "https://github.com/Creators-of-Create/Create/issues";
	public static final String SUPPORT_LINK = "https://github.com/Creators-of-Create/Create/wiki/Supporting-the-Project";

	protected final Screen parent;

	private final String version;
	private long firstRenderTime;
	private Button gettingStarted;

	public CreateMainMenuScreen(Screen parent) {
		this.parent = parent;
		version = ModList.get()
			.getModContainerById(Create.ID)
			.map(container -> container.getModInfo()
				.getVersion()
				.toString())
			.orElse("");
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (parent instanceof TitleScreen)
			CreatePanorama.render(graphics, width, height);
		else
			super.extractBackground(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (!(parent instanceof TitleScreen))
			super.renderWindowBackground(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (firstRenderTime == 0L)
			firstRenderTime = Util.getMillis();
		float alpha = Mth.clamp((Util.getMillis() - firstRenderTime) / 1000.0F, 0.0F, 1.0F);

		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(width / 2 - 32, 32);
		graphics.pose()
			.scale(.25f, .25f);
		AllGuiTextures.LOGO.render(graphics, 0, 0);
		graphics.pose()
			.popMatrix();

		new BoxElement().withBackground(0x88_000000)
			.flatBorder(new Color(0x01_000000))
			.at(width / 2 - 64, 88)
			.withBounds(128, 11)
			.submit(graphics);

		MachineCanvas.submit(graphics, width / 2, 60, canvas -> renderCogs(canvas, alpha));

		graphics.centeredText(font, Component.literal(Create.NAME)
			.withStyle(ChatFormatting.BOLD)
			.append(Component.literal(" v" + version)
				.withStyle(ChatFormatting.BOLD, ChatFormatting.WHITE)),
			width / 2, 89, 0xFF_E4BB67);
	}

	private static void renderCogs(MachineCanvas canvas, float alpha) {
		PoseStack ms = canvas.ms;
		double time = Util.getMillis();
		for (int side : Iterate.positiveAndNegative) {
			ms.pushPose();
			ms.scale(24 * side, 24 * side, 24);
			ms.translate(-1.75 * ((alpha * alpha) / 2f + .5f), .25f, 0);
			ms.mulPose(Axis.XP.rotationDegrees(45));
			canvas.block(AllBlocks.LARGE_COGWHEEL.get()
				.defaultBlockState())
				.rotateBlock(0, time / 32 * side % 360, 0)
				.draw();
			ms.translate(-1, 0, -1);
			canvas.block(AllBlocks.COGWHEEL.get()
				.defaultBlockState())
				.rotateBlock(0, (time / -16 * side + 22.5) % 360, 0)
				.draw();
			ms.popPose();
		}
	}

	@Override
	protected void init() {
		super.init();
		addButtons();
	}

	private void addButtons() {
		int yStart = height / 4 + 40;
		int center = width / 2;
		int bHeight = 20;
		int bShortWidth = 98;
		int bLongWidth = 200;

		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.return"), $ -> linkTo(parent))
			.bounds(center - 100, yStart + 92, bLongWidth, bHeight)
			.build());
		addRenderableWidget(
			Button.builder(CreateLang.translateDirect("menu.configure"), $ -> linkTo(CreateConfigScreen.create(this)))
				.bounds(center - 100, yStart + 24 + -16, bLongWidth, bHeight)
				.build());

		gettingStarted =
			Button.builder(CreateLang.translateDirect("menu.ponder_index"), $ -> linkTo(new PonderTagIndexScreen()))
				.bounds(center + 2, yStart + 48 + -16, bShortWidth, bHeight)
				.build();
		gettingStarted.active = !(parent instanceof TitleScreen);
		addRenderableWidget(gettingStarted);

		addRenderableWidget(new PlatformIconButton(center - 100, yStart + 48 + -16, bShortWidth / 2, bHeight,
			AllGuiTextures.CURSEFORGE_LOGO, 0.085f, $ -> linkTo(CURSEFORGE_LINK), Tooltip.create(CURSEFORGE_TOOLTIP)));
		addRenderableWidget(new PlatformIconButton(center - 50, yStart + 48 + -16, bShortWidth / 2, bHeight,
			AllGuiTextures.MODRINTH_LOGO, 0.0575f, $ -> linkTo(MODRINTH_LINK), Tooltip.create(MODRINTH_TOOLTIP)));

		addRenderableWidget(
			Button.builder(CreateLang.translateDirect("menu.report_bugs"), $ -> linkTo(ISSUE_TRACKER_LINK))
				.bounds(center + 2, yStart + 68, bShortWidth, bHeight)
				.build());
		addRenderableWidget(Button.builder(CreateLang.translateDirect("menu.support"), $ -> linkTo(SUPPORT_LINK))
			.bounds(center - 100, yStart + 68, bShortWidth, bHeight)
			.build());
	}

	@Override
	protected void renderWindowForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWindowForeground(graphics, mouseX, mouseY, partialTicks);

		if (parent instanceof TitleScreen && gettingStarted.isHovered())
			graphics.setComponentTooltipForNextFrame(font,
				TooltipHelper.cutTextComponent(CreateLang.translateDirect("menu.only_ingame"), Palette.ALL_GRAY), mouseX,
				mouseY);
	}

	private void linkTo(Screen screen) {
		ScreenOpener.open(screen);
	}

	private void linkTo(String url) {
		ScreenOpener.open(new ConfirmLinkScreen(confirmed -> {
			if (confirmed)
				Util.getPlatform()
					.openUri(url);
			minecraft.setScreen(this);
		}, url, true));
	}

	@Override
	public boolean isPauseScreen() {
		return true;
	}

	protected static class PlatformIconButton extends Button {
		protected final AllGuiTextures icon;
		protected final float scale;

		public PlatformIconButton(int x, int y, int width, int height, AllGuiTextures icon, float scale,
			OnPress onPress, Tooltip tooltip) {
			super(x, y, width, height, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
			this.icon = icon;
			this.scale = scale;
			setTooltip(tooltip);
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
			extractDefaultSprite(graphics);
			graphics.pose()
				.pushMatrix();
			graphics.pose()
				.translate(getX() + width / 2 - (icon.getWidth() * scale) / 2,
					getY() + height / 2 - (icon.getHeight() * scale) / 2);
			graphics.pose()
				.scale(scale, scale);
			icon.render(graphics, 0, 0);
			graphics.pose()
				.popMatrix();
		}
	}

}
