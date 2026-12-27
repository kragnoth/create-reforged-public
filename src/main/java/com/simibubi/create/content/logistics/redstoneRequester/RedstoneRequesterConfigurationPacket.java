package com.simibubi.create.content.logistics.redstoneRequester;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrder;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class RedstoneRequesterConfigurationPacket extends BlockEntityConfigurationPacket<RedstoneRequesterBlockEntity> {
	public static final StreamCodec<ByteBuf, RedstoneRequesterConfigurationPacket> STREAM_CODEC = StreamCodec.composite(
	    BlockPos.STREAM_CODEC, packet -> packet.pos,
		ByteBufCodecs.STRING_UTF8, packet -> packet.address,
	    ByteBufCodecs.BOOL, packet -> packet.allowPartial,
		ByteBufCodecs.INT.apply(ByteBufCodecs.list()), packet -> packet.amounts,
	    RedstoneRequesterConfigurationPacket::new
	);

	public static final Type<RedstoneRequesterConfigurationPacket> TYPE =
		new Type<>(Create.asResource("configure_redstone_requester"));

	private final String address;
	private final boolean allowPartial;
	private final List<Integer> amounts;

	public RedstoneRequesterConfigurationPacket(BlockPos pos, String address, boolean allowPartial,
		List<Integer> amounts) {
		super(pos);
		this.address = address;
		this.allowPartial = allowPartial;
		this.amounts = amounts;
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	@Override
	protected void applySettings(ServerPlayer player, RedstoneRequesterBlockEntity be) {
		be.encodedTargetAdress = address;
		List<BigItemStack> stacks = new ArrayList<>(be.encodedRequest.stacks());
		for (int i = 0; i < stacks.size() && i < amounts.size(); i++) {
			ItemStack stack = stacks.get(i).stack;
			if (!stack.isEmpty())
				stacks.set(i, new BigItemStack(stack, amounts.get(i)));
		}
		be.encodedRequest = new PackageOrderWithCrafts(new PackageOrder(stacks), be.encodedRequest.orderedCrafts());
		if (!be.encodedRequest.orderedStacksMatchOrderedRecipes())
			be.encodedRequest = PackageOrderWithCrafts.simple(be.encodedRequest.stacks());
		be.allowPartialRequests = allowPartial;
	}

}
