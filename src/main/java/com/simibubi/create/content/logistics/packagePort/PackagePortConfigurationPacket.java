package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PackagePortConfigurationPacket extends BlockEntityConfigurationPacket<PackagePortBlockEntity> {
	public static final Type<PackagePortConfigurationPacket> TYPE = new Type<>(Create.asResource("package_port_configuration"));

	public static final StreamCodec<ByteBuf, PackagePortConfigurationPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, packet -> packet.pos,
		ByteBufCodecs.stringUtf8(256), packet -> packet.newFilter,
		ByteBufCodecs.BOOL, packet -> packet.acceptPackages,
		PackagePortConfigurationPacket::new
	);

	private final String newFilter;
	private final boolean acceptPackages;

	public PackagePortConfigurationPacket(BlockPos pos, String newFilter, boolean acceptPackages) {
		super(pos);
		this.newFilter = newFilter;
		this.acceptPackages = acceptPackages;
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	@Override
	protected void applySettings(ServerPlayer player, PackagePortBlockEntity be) {
		if (be.addressFilter.equals(newFilter) && be.acceptsPackages == acceptPackages)
			return;
		be.addressFilter = newFilter;
		be.acceptsPackages = acceptPackages;
		be.filterChanged();
		be.notifyUpdate();
	}

}
