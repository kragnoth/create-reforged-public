package com.simibubi.create.content.equipment.blueprint;

import com.simibubi.create.foundation.gui.menu.GhostItemMenu;
import net.minecraft.world.item.ItemStack;
import com.simibubi.create.AllItems;
import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import static com.simibubi.create.foundation.gui.AllGuiTextures.PLAYER_INVENTORY;

public class BlueprintScreen extends AbstractSimiContainerScreen<BlueprintMenu> {

	protected AllGuiTextures background;
	private List<Rect2i> extraAreas = Collections.emptyList();

	private @Nullable IconButton resetButton;
	private @Nullable IconButton confirmButton;

	public BlueprintScreen(BlueprintMenu menu, Inventory inv, Component title) {
		super(
			menu,
			inv,
			title,
			AllGuiTextures.BLUEPRINT.getWidth(),
			AllGuiTextures.BLUEPRINT.getHeight() + 4 + PLAYER_INVENTORY.getHeight()
		);
		this.background = AllGuiTextures.BLUEPRINT;
	}

	@Override
	protected void init() {
		setWindowOffset(1, 0);
		super.init();

		resetButton = new IconButton(leftPos + imageWidth - 62, topPos + background.getHeight() - 24, AllIcons.I_TRASH);
		resetButton.withCallback(() -> {
			menu.clearContents();
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, GhostItemMenu.CLEAR_BUTTON);
		});
		confirmButton = new IconButton(
			leftPos + imageWidth - 33,
			topPos + background.getHeight() - 24,
			AllIcons.I_CONFIRM
		);
		confirmButton.withCallback(() -> {
			minecraft.player.closeContainer();
		});

		addRenderableWidget(resetButton);
		addRenderableWidget(confirmButton);

		extraAreas = ImmutableList.of(new Rect2i(leftPos + imageWidth, topPos + background.getHeight() - 36, 56, 44));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(graphics, mouseX, mouseY, partialTicks);
		int invX = getLeftOfCentered(PLAYER_INVENTORY.getWidth());
		int invY = topPos + background.getHeight() + 4;
		renderPlayerInventory(graphics, invX, invY);

		background.render(graphics, leftPos, topPos);
		graphics.text(font, title, leftPos + 15, topPos + 4, 0xFFFFFFFF, false);

		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(leftPos + imageWidth + 4, topPos + background.getHeight() - 44);
		graphics.pose()
			.scale(3, 3);
		graphics.fakeItem(new ItemStack(AllItems.CRAFTING_BLUEPRINT.get()), 0, 0);
		graphics.pose()
			.popMatrix();
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
		if (!menu.getCarried().isEmpty() || hoveredSlot == null || hoveredSlot.container == menu.playerInventory) {
			super.extractTooltip(graphics, x, y);
			return;
		}

		List<Component> list = new LinkedList<>();
		if (hoveredSlot.hasItem()) {
			list = getTooltipFromContainerItem(hoveredSlot.getItem());
		}

		graphics.setComponentTooltipForNextFrame(font, addToTooltip(list, hoveredSlot.getContainerSlot()), x, y);
	}

	private List<Component> addToTooltip(List<Component> list, int slot) {
		if (slot < 0 || slot > 10) {
			return list;
		}

		if (slot < 9) {
			list.add(CreateLang.translateDirect("crafting_blueprint.crafting_slot").withStyle(ChatFormatting.GOLD));
			list.add(CreateLang.translateDirect("crafting_blueprint.filter_items_viable")
				.withStyle(ChatFormatting.GRAY));
		} else if (slot == 9) {
			list.add(CreateLang.translateDirect("crafting_blueprint.display_slot").withStyle(ChatFormatting.GOLD));
		} else {
			list.add(CreateLang.translateDirect("crafting_blueprint.secondary_display_slot")
				.withStyle(ChatFormatting.GOLD));
			list.add(CreateLang.translateDirect("crafting_blueprint.optional").withStyle(ChatFormatting.GRAY));
		}

		return list;
	}

	@Override
	protected void containerTick() {
		if (!menu.contentHolder.isEntityAlive()) {
			minecraft.player.closeContainer();
		}

		super.containerTick();
	}

	@Override
	public List<Rect2i> getExtraAreas() {
		return extraAreas;
	}

}
