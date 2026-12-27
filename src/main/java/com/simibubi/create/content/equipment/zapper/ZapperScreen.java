package com.simibubi.create.content.equipment.zapper;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;

import com.simibubi.create.foundation.lib.gui.AbstractSimiScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ZapperScreen extends AbstractSimiScreen {

	protected final Component patternSection = CreateLang.translateDirect("gui.terrainzapper.patternSection");

	protected AllGuiTextures background;
	protected ItemStack zapper;
	protected InteractionHand hand;

	protected float animationProgress;

	protected Component title;
	protected List<IconButton> patternButtons = new ArrayList<>(6);
	private IconButton confirmButton;
	protected int brightColor;
	protected int fontColor;

	protected PlacementPatterns currentPattern;

	public ZapperScreen(AllGuiTextures background, ItemStack zapper, InteractionHand hand) {
		this.background = background;
		this.zapper = zapper;
		this.hand = hand;
		title = CommonComponents.EMPTY;
		brightColor = 0xFFFEFEFE;
		fontColor = 0xFF575F7A;

		currentPattern = zapper.getOrDefault(AllDataComponents.PLACEMENT_PATTERN.get(), PlacementPatterns.Solid);
	}

	@Override
	protected void init() {
		setWindowSize(background.getWidth(), background.getHeight());
		setWindowOffset(-10, 0);
		super.init();

		animationProgress = 0;

		int x = guiLeft;
		int y = guiTop;

		confirmButton =
			new IconButton(x + background.getWidth() - 33, y + background.getHeight() - 24, AllIcons.I_CONFIRM);
		confirmButton.withCallback(this::onClose);
		addRenderableWidget(confirmButton);

		patternButtons.clear();
		for (int row = 0; row <= 1; row++) {
			for (int col = 0; col <= 2; col++) {
				int id = patternButtons.size();
				PlacementPatterns pattern = PlacementPatterns.values()[id];
				IconButton patternButton = new IconButton(x + background.getWidth() - 76 + col * 18, y + 21 + row * 18, pattern.icon);
				patternButton.withCallback(() -> {
					patternButtons.forEach(b -> b.green = false);
					patternButton.green = true;
					currentPattern = pattern;
				});
				patternButton.setToolTip(CreateLang.translateDirect("gui.terrainzapper.pattern." + pattern.translationKey));
				patternButtons.add(patternButton);
			}
		}

		patternButtons.get(currentPattern.ordinal()).green = true;

		addRenderableWidgets(patternButtons);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int x = guiLeft;
		int y = guiTop;

		background.render(graphics, x, y);
		drawOnBackground(graphics, x, y);

		renderBlock(graphics, x, y);
		renderZapper(graphics, x, y);
	}

	protected void drawOnBackground(GuiGraphicsExtractor graphics, int x, int y) {
		graphics.text(font, title, x + (background.getWidth() - font.width(title)) / 2, y + 4, 0xFF54214F, false);
	}

	@Override
	public void tick() {
		super.tick();
		animationProgress += 5;
	}

	@Override
	public void removed() {
		ConfigureZapperPacket packet = getConfigurationPacket();
		packet.configureZapper(zapper);
		ClientPacketDistributor.sendToServer(packet);
	}

	protected void renderZapper(GuiGraphicsExtractor graphics, int x, int y) {
		drawItem(graphics, zapper, x + background.getWidth(), y + background.getHeight() - 48, 4);
	}

	protected void renderBlock(GuiGraphicsExtractor graphics, int x, int y) {
		BlockState state = zapper.get(AllDataComponents.SHAPER_BLOCK_USED.get());
		if (state != null)
			drawItem(graphics, new ItemStack(state.getBlock()), x + 17, y + 24, 1.5f);
	}

	private static void drawItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float scale) {
		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(x, y);
		graphics.pose()
			.scale(scale, scale);
		graphics.fakeItem(stack, 0, 0);
		graphics.pose()
			.popMatrix();
	}

	protected abstract ConfigureZapperPacket getConfigurationPacket();

}
