package com.simibubi.create.content.equipment.clipboard;

import net.minecraft.core.UUIDUtil;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ClipboardBlockEntity extends SmartBlockEntity {
	private UUID lastEdit;

	public ClipboardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void initialize() {
		super.initialize();
		updateWrittenState();
	}

	public void onEditedBy(Player player) {
		lastEdit = player.getUUID();
		notifyUpdate();
		updateWrittenState();
	}

	public void updateWrittenState() {
		BlockState blockState = getBlockState();
		if (!blockState.is(AllBlocks.CLIPBOARD.get()))
			return;
		if (level.isClientSide())
			return;
		boolean isWritten = blockState.getValue(ClipboardBlock.WRITTEN);
		boolean shouldBeWritten = components().has(AllDataComponents.CLIPBOARD_CONTENT.get());
		if (isWritten == shouldBeWritten)
			return;
		level.setBlockAndUpdate(worldPosition, blockState.setValue(ClipboardBlock.WRITTEN, shouldBeWritten));
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	@Override
	protected void write(ValueOutput tag, boolean clientPacket) {
		super.write(tag, clientPacket);

		if (clientPacket) {
			tag.store("SyncedComponents", DataComponentMap.CODEC, components());
			tag.storeNullable("LastEdit", UUIDUtil.CODEC, lastEdit);
		}
	}

	@Override
	protected void read(ValueInput tag, boolean clientPacket) {
		super.read(tag, clientPacket);

		if (clientPacket) {
			tag.read("SyncedComponents", DataComponentMap.CODEC)
				.ifPresent(this::setComponents);
			UUID editor = tag.read("LastEdit", UUIDUtil.CODEC)
				.orElse(null);
			if (level != null && level.isClientSide())
				ClipboardScreen.onBlockEntityUpdate(this, editor);
		}
	}

	@Override
	public void setComponents(DataComponentMap components) {
		super.setComponents(components);
	}
}
