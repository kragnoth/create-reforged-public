package com.simibubi.create.content.schematics.cannon;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SchematicannonInventory extends SimpleContainer {
	private final SchematicannonBlockEntity blockEntity;

	public SchematicannonInventory(SchematicannonBlockEntity blockEntity) {
		super(5);
		this.blockEntity = blockEntity;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		blockEntity.setChanged();
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return switch (slot) {
			case 0 -> stack.is(AllItems.SCHEMATIC.get());
			case 2 -> stack.is(Items.BOOK) || stack.is(Items.WRITTEN_BOOK) || stack.is(AllBlocks.CLIPBOARD.asItem());
			case 4 -> stack.is(Items.GUNPOWDER);
			default -> false;
		};
	}
}
