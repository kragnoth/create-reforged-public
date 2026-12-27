package com.simibubi.create.content.schematics.cannon;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.foundation.gui.menu.MenuBase;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;


public class SchematicannonMenu extends MenuBase<SchematicannonBlockEntity> {

	public SchematicannonMenu(MenuType<?> type, int id, Inventory inv, RegistryFriendlyByteBuf buffer) {
		super(type, id, inv, buffer);
	}

	public SchematicannonMenu(MenuType<?> type, int id, Inventory inv, SchematicannonBlockEntity be) {
		super(type, id, inv, be);
	}

	public static SchematicannonMenu create(int id, Inventory inv, SchematicannonBlockEntity be) {
		return new SchematicannonMenu(AllMenuTypes.SCHEMATICANNON.get(), id, inv, be);
	}

	@Override
	protected SchematicannonBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
		return Minecraft.getInstance().level.getBlockEntity(extraData.readBlockPos()) instanceof SchematicannonBlockEntity cannon
			? cannon : null;
	}

	@Override
	protected void initAndReadInventory(SchematicannonBlockEntity contentHolder) {
	}

	@Override
	protected void addSlots() {
		int x = 0;
		int y = 0;

		addSlot(cannonSlot(0, x + 15, y + 65));
		addSlot(cannonSlot(1, x + 171, y + 65));
		addSlot(cannonSlot(2, x + 134, y + 19));
		addSlot(cannonSlot(3, x + 174, y + 19));
		addSlot(cannonSlot(4, x + 15, y + 19));

		addPlayerSlots(37, 161);
	}

	private Slot cannonSlot(int index, int x, int y) {
		return new Slot(contentHolder.inventory, index, x, y) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return container.canPlaceItem(getContainerSlot(), stack);
			}
		};
	}

	@Override
	protected void saveData(SchematicannonBlockEntity contentHolder) {
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		Slot clickedSlot = getSlot(index);
		if (!clickedSlot.hasItem())
			return ItemStack.EMPTY;
		ItemStack stack = clickedSlot.getItem();

		if (index < 5) {
			moveItemStackTo(stack, 5, slots.size(), true);
		} else {
			if (moveItemStackTo(stack, 0, 1, false) || moveItemStackTo(stack, 2, 3, false)
					|| moveItemStackTo(stack, 4, 5, false))
				;
		}

		return ItemStack.EMPTY;
	}

}
