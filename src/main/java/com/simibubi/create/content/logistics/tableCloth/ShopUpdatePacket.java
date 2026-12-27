package com.simibubi.create.content.logistics.tableCloth;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityDataPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;

public class ShopUpdatePacket extends BlockEntityDataPacket<TableClothBlockEntity> {
	public static final StreamCodec<ByteBuf, ShopUpdatePacket> STREAM_CODEC = BlockPos.STREAM_CODEC
		.map(ShopUpdatePacket::new, i -> i.pos);

	public ShopUpdatePacket(BlockPos pos) {
		super(pos);
	}

	@Override
	protected void handlePacket(TableClothBlockEntity be) {
		if (!be.hasLevel()) {
			return;
		}

		be.invalidateItemsForRender();
	}

	public static final Type<ShopUpdatePacket> TYPE = new Type<>(Create.asResource("shop_update"));

	@Override
	public Type<ShopUpdatePacket> type() {
		return TYPE;
	}
}
