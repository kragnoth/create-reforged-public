package com.simibubi.create.content.schematics.table;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SchematicTableBlockEntity extends SmartBlockEntity implements MenuProvider, Clearable {
	public SchematicTableInventory inventory;
	public boolean isUploading;
	public String uploadingSchematic;
	public float uploadingProgress;
	public boolean sendUpdate;

	public class SchematicTableInventory extends SimpleContainer {
		public SchematicTableInventory() {
			super(2);
		}

		@Override
		public void setChanged() {
			super.setChanged();
			SchematicTableBlockEntity.this.setChanged();
		}
	}

	public SchematicTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory = new SchematicTableInventory();
		uploadingSchematic = null;
		uploadingProgress = 0;
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		inventory.getItems()
			.clear();
		ContainerHelper.loadAllItems(compound.childOrEmpty("Inventory"), inventory.getItems());
		super.read(compound, clientPacket);
		if (!clientPacket)
			return;
		if (compound.getBooleanOr("Uploading", false)) {
			isUploading = true;
			uploadingSchematic = compound.getStringOr("Schematic", "");
			uploadingProgress = compound.getFloatOr("Progress", 0);
		} else {
			isUploading = false;
			uploadingSchematic = null;
			uploadingProgress = 0;
		}
	}

	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		ContainerHelper.saveAllItems(compound.child("Inventory"), inventory.getItems());
		super.write(compound, clientPacket);
		if (clientPacket && isUploading) {
			compound.putBoolean("Uploading", true);
			compound.putString("Schematic", uploadingSchematic);
			compound.putFloat("Progress", uploadingProgress);
		}
	}

	@Override
	public void clearContent() {
		inventory.clearContent();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (level != null)
			Containers.dropContents(level, worldPosition, inventory);
	}

	@Override
	public void tick() {
		if (sendUpdate) {
			sendUpdate = false;
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 6);
		}
	}

	public void startUpload(String schematic) {
		isUploading = true;
		uploadingProgress = 0;
		uploadingSchematic = schematic;
		sendUpdate = true;
		inventory.setItem(0, ItemStack.EMPTY);
	}

	public void finishUpload() {
		isUploading = false;
		uploadingProgress = 0;
		uploadingSchematic = null;
		sendUpdate = true;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return SchematicTableMenu.create(id, inv, this);
	}

	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("gui.schematicTable.title");
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}
}
