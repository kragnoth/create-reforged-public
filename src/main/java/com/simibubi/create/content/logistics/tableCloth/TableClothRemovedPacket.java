package com.simibubi.create.content.logistics.tableCloth;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityDataPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public class TableClothRemovedPacket extends BlockEntityDataPacket<SmartBlockEntity> {
	public static final Type<TableClothRemovedPacket> TYPE = new Type<>(Create.asResource("table_cloth_removed"));
	public static final StreamCodec<ByteBuf, TableClothRemovedPacket> STREAM_CODEC =
		BlockPos.STREAM_CODEC.map(TableClothRemovedPacket::new, packet -> packet.pos);

	public TableClothRemovedPacket(BlockPos pos) {
		super(pos);
	}

	@Override
	protected void handlePacket(SmartBlockEntity be) {
		if (!be.hasLevel())
			return;
		be.getLevel()
			.removeBlockEntity(pos);
	}

	@Override
	public Type<TableClothRemovedPacket> type() {
		return TYPE;
	}
}
