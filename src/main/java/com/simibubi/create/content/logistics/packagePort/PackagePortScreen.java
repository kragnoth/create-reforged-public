package com.simibubi.create.content.logistics.packagePort;

import java.util.Collections;
import java.util.List;

import org.joml.Matrix3x2fStack;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.lib.gui.widget.AbstractSimiWidget;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PackagePortScreen extends AbstractSimiContainerScreen<PackagePortMenu> {

	private static final AllGuiTextures BG = AllGuiTextures.FROGPORT_BG;

	private final boolean frogMode;
	private final ItemStack icon;

	private EditBox addressBox;
	private IconButton confirmButton;
	private IconButton dontAcceptPackages;
	private IconButton acceptPackages;

	private List<Rect2i> extraAreas = Collections.emptyList();

	public PackagePortScreen(PackagePortMenu container, Inventory inv, Component title) {
		super(container, inv, title, BG.getWidth(), BG.getHeight() + AllGuiTextures.PLAYER_INVENTORY.getHeight());
		frogMode = container.contentHolder instanceof FrogportBlockEntity;
		icon = new ItemStack(container.contentHolder.getBlockState()
			.getBlock()
			.asItem());
	}

	@Override
	protected void init() {
		super.init();
		clearWidgets();

		int x = leftPos;
		int y = topPos;

		addressBox = new EditBox(font, x + 23, y - 11, BG.getWidth() - 20, 10, Component.empty());
		addressBox.setTextShadow(false);
		addressBox.setBordered(false);
		addressBox.setMaxLength(25);
		addressBox.setTextColor(0xFF3D3C48);
		addressBox.setValue(menu.contentHolder.addressFilter);
		addressBox.setFocused(false);
		addressBox.mouseClicked(new MouseButtonEvent(0, 0, new MouseButtonInfo(0, 0)), false);
		addressBox.setResponder(s -> addressBox.setX(nameBoxX(s, addressBox)));
		addressBox.setX(nameBoxX(addressBox.getValue(), addressBox));
		addRenderableWidget(addressBox);

		confirmButton = new IconButton(x + BG.getWidth() - 33, y + BG.getHeight() - 24, AllIcons.I_CONFIRM);
		confirmButton.withCallback(() -> minecraft.player.closeContainer());
		addRenderableWidget(confirmButton);

		acceptPackages = new IconButton(x + 37, y + BG.getHeight() - 24, AllIcons.I_SEND_AND_RECEIVE);
		acceptPackages.withCallback(() -> {
			acceptPackages.green = true;
			dontAcceptPackages.green = false;
		});
		acceptPackages.green = menu.contentHolder.acceptsPackages;
		acceptPackages.setToolTip(CreateLang.translateDirect("gui.package_port.send_and_receive"));
		addRenderableWidget(acceptPackages);

		dontAcceptPackages = new IconButton(x + 37 + 18, y + BG.getHeight() - 24, AllIcons.I_SEND_ONLY);
		dontAcceptPackages.withCallback(() -> {
			acceptPackages.green = false;
			dontAcceptPackages.green = true;
		});
		dontAcceptPackages.green = !menu.contentHolder.acceptsPackages;
		dontAcceptPackages.setToolTip(CreateLang.translateDirect("gui.package_port.send_only"));
		addRenderableWidget(dontAcceptPackages);

		containerTick();

		extraAreas = ImmutableList.of(new Rect2i(x + BG.getWidth(), y + BG.getHeight() - 50, 70, 60));
	}

	private int nameBoxX(String s, EditBox nameBox) {
		return leftPos + BG.getWidth() / 2 - (Math.min(font.width(s), nameBox.getWidth()) + 10) / 2;
	}

	@Override
	protected void containerTick() {
		acceptPackages.visible = menu.contentHolder.target != null;
		dontAcceptPackages.visible = menu.contentHolder.target != null;
		super.containerTick();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(graphics, mouseX, mouseY, partialTicks);
		int x = leftPos;
		int y = topPos;

		AllGuiTextures header = frogMode ? AllGuiTextures.FROGPORT_HEADER : AllGuiTextures.POSTBOX_HEADER;
		header.render(graphics, x, y - header.getHeight());
		BG.render(graphics, x, y);

		String text = addressBox.getValue();
		if (!addressBox.isFocused()) {
			if (text.isEmpty()) {
				text = icon.getHoverName()
					.getString();
				graphics.text(font, text, nameBoxX(text, addressBox), y - 11, 0xFF3D3C48, false);
			}
			AllGuiTextures.FROGPORT_EDIT_NAME.render(graphics, nameBoxX(text, addressBox) + font.width(text) + 5, y - 14);
		}

		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.translate(x + BG.getWidth() + 6, y + BG.getHeight() - 56);
		ms.scale(4);
		graphics.item(icon, 0, 0);
		ms.popMatrix();

		renderPlayerInventory(graphics, x + 30, y + 8 + imageHeight - AllGuiTextures.PLAYER_INVENTORY.getHeight());

		if (menu.contentHolder.target == null)
			return;

		x += 13;
		y += 58;
		AllGuiTextures.FROGPORT_SLOT.render(graphics, x, y);
		graphics.item(menu.contentHolder.target.getIcon(), x + 1, y + 1);

		if (addressBox.isHovered()) {
			graphics.setComponentTooltipForNextFrame(font,
				List.of(CreateLang.translate("gui.package_port.catch_packages")
					.color(AbstractSimiWidget.HEADER_RGB.getRGB())
					.component(),
					CreateLang.translate("gui.package_port.catch_packages_empty")
						.style(ChatFormatting.GRAY)
						.component(),
					CreateLang.translate("gui.package_port.catch_packages_wildcard")
						.style(ChatFormatting.GRAY)
						.component()),
				mouseX, mouseY);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		boolean hitEnter = getFocused() instanceof EditBox
			&& (input.key() == InputConstants.KEY_RETURN || input.key() == InputConstants.KEY_NUMPADENTER);

		if (hitEnter && addressBox.isFocused()) {
			addressBox.setFocused(false);
			return true;
		}

		return super.keyPressed(input);
	}

	@Override
	public void removed() {
		minecraft.player.connection.send(new PackagePortConfigurationPacket(menu.contentHolder.getBlockPos(),
			addressBox.getValue(), acceptPackages.green));
		super.removed();
	}

	@Override
	public List<Rect2i> getExtraAreas() {
		return extraAreas;
	}

}
