package com.simibubi.create.content.equipment.toolbox;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.joml.Matrix3x2fStack;
import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public class ToolboxScreen extends AbstractSimiContainerScreen<ToolboxMenu> {

	protected static final AllGuiTextures BG = AllGuiTextures.TOOLBOX;
	protected static final AllGuiTextures PLAYER = AllGuiTextures.PLAYER_INVENTORY;

	protected Slot hoveredToolboxSlot;
	private IconButton confirmButton;
	private IconButton disposeButton;

	private List<Rect2i> extraAreas = Collections.emptyList();

	public ToolboxScreen(ToolboxMenu menu, Inventory inv, Component title) {
		super(menu, inv, title, 30 + BG.getWidth(), BG.getHeight() + PLAYER.getHeight() - 24);
		init();
	}

	@Override
	protected void init() {
		setWindowOffset(-11, 0);
		super.init();
		clearWidgets();

		confirmButton = new IconButton(
			leftPos + 30 + BG.getWidth() - 33,
			topPos + BG.getHeight() - 24,
			AllIcons.I_CONFIRM
		);
		confirmButton.withCallback(() -> {
			minecraft.player.closeContainer();
		});
		addRenderableWidget(confirmButton);

		disposeButton = new IconButton(leftPos + 30 + 81, topPos + 69, AllIcons.I_TOOLBOX);
		disposeButton.withCallback(() -> {
			ClientPacketDistributor.sendToServer(new ToolboxDisposeAllPacket(menu.contentHolder.getBlockPos()));
		});
		disposeButton.setToolTip(CreateLang.translateDirect("toolbox.depositBox"));
		addRenderableWidget(disposeButton);

		extraAreas = ImmutableList.of(new Rect2i(
			leftPos + 30 + BG.getWidth(),
			topPos + BG.getHeight() - 15 - 34 - 6,
			72,
			68
		));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		menu.renderPass = true;
		super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
		menu.renderPass = false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(graphics, mouseX, mouseY, partialTicks);
		partialTicks = AnimationTickHolder.getPartialTicksUI(minecraft.getDeltaTracker());
		int x = this.leftPos + imageWidth - BG.getWidth();

		BG.render(graphics, x, topPos);
		graphics.text(font, title, x + 15, topPos + 4, 0xFF592424, false);

		int invX = this.leftPos;
		int invY = topPos + imageHeight - PLAYER.getHeight();
		renderPlayerInventory(graphics, invX, invY);

		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.translate(x + BG.getWidth() + 4, topPos + BG.getHeight() - 52);
		ms.scale(3.5f);
		graphics.item(menu.contentHolder.getBlockState()
			.getBlock()
			.asItem()
			.getDefaultInstance(), 0, 0);
		ms.popMatrix();

		hoveredToolboxSlot = null;
		for (int compartment = 0; compartment < 8; compartment++) {
			int baseIndex = compartment * ToolboxInventory.STACKS_PER_COMPARTMENT;
			Slot slot = menu.slots.get(baseIndex);
			ItemStack itemstack = slot.getItem();
			int i = slot.x + this.leftPos;
			int j = slot.y + topPos;

			if (itemstack.isEmpty()) {
				itemstack = menu.getFilter(compartment);
			}

			if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
				hoveredToolboxSlot = slot;
				int slotColor = 0x80FFFFFF;
				graphics.fillGradient(i, j, i + 16, j + 16, slotColor, slotColor);
			}

			if (!itemstack.isEmpty()) {
				int count = menu.totalCountInCompartment(compartment);
				String s = String.valueOf(count);
				graphics.item(minecraft.player, itemstack, i, j, 0);
				graphics.itemDecorations(font, itemstack, i, j, s);
			}
		}
	}

	@Override
	protected void renderForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		if (hoveredToolboxSlot != null) {
			hoveredSlot = hoveredToolboxSlot;
		}
		super.renderForeground(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public List<Rect2i> getExtraAreas() {
		return extraAreas;
	}

}
