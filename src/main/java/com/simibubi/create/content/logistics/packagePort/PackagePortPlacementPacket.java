package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PackagePortPlacementPacket(PackagePortTarget target, BlockPos pos) implements CustomPacketPayload {
	public static final Type<PackagePortPlacementPacket> TYPE = new Type<>(Create.asResource("place_package_port"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PackagePortPlacementPacket> STREAM_CODEC = StreamCodec.composite(
		PackagePortTarget.STREAM_CODEC, PackagePortPlacementPacket::target,
		BlockPos.STREAM_CODEC, PackagePortPlacementPacket::pos,
		PackagePortPlacementPacket::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PackagePortPlacementPacket packet, IPayloadContext context) {
		if (!(context.player() instanceof ServerPlayer player) || player.isSpectator() || !player.mayBuild())
			return;
		Level world = player.level();
		BlockPos pos = packet.pos;
		if (!world.isLoaded(pos) || player.distanceToSqr(pos.getCenter()) > 64 * 64)
			return;
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (!(blockEntity instanceof PackagePortBlockEntity ppbe))
			return;
		PackagePortTarget target = packet.target;
		if (!target.canSupport(ppbe))
			return;

		Vec3 targetLocation = target.getExactTargetLocation(ppbe, world, pos);
		if (targetLocation == Vec3.ZERO || !targetLocation.closerThan(Vec3.atBottomCenterOf(pos),
			AllConfigs.PACKAGE_PORT_RANGE.get() + 2))
			return;

		target.setup(ppbe, world, pos);
		ppbe.target = target;
		ppbe.notifyUpdate();
		ppbe.use(player);
	}

	public record ClientBoundRequest(BlockPos pos) implements CustomPacketPayload {
		public static final Type<ClientBoundRequest> TYPE = new Type<>(Create.asResource("place_package_port_request"));

		public static final StreamCodec<ByteBuf, ClientBoundRequest> STREAM_CODEC = BlockPos.STREAM_CODEC
			.map(ClientBoundRequest::new, ClientBoundRequest::pos);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public static void handle(ClientBoundRequest packet, IPayloadContext context) {
			PackagePortTargetSelectionHandler.flushSettings(packet.pos);
		}
	}
}
