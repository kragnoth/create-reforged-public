package com.simibubi.create.content.contraptions.elevator;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.List;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.foundation.lib.platform.CatnipServices;

import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import io.netty.buffer.ByteBuf;

import net.createmod.catnip.api.data.Couple;
import com.simibubi.create.foundation.lib.data.IntAttached;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;

public record ElevatorFloorListPacket(int entityId, List<IntAttached<Couple<String>>> floors) implements CustomPacketPayload {
	private static final StreamCodec<ByteBuf, IntAttached<Couple<String>>> FLOOR_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, IntAttached::getFirst,
		Couple.streamCodec(ByteBufCodecs.STRING_UTF8), IntAttached::getValue,
		IntAttached::with);

	public static final StreamCodec<ByteBuf, com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket::entityId,
			CatnipStreamCodecBuilders.list(FLOOR_CODEC), com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket::floors,
			com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket::new
	);

	public ElevatorFloorListPacket(AbstractContraptionEntity entity, List<IntAttached<Couple<String>>> floors) {
		this(entity.getId(), floors);
	}

	public void handle(LocalPlayer player) {
		Entity entityByID = player.level().getEntity(entityId);
		if (!(entityByID instanceof AbstractContraptionEntity ace))
			return;
		if (!(ace.getContraption() instanceof ElevatorContraption ec))
			return;

		ec.namesList = this.floors;
		ec.syncControlDisplays();
	}

	public static final Type<ElevatorFloorListPacket> TYPE = new Type<>(Create.asResource("update_elevator_floors"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ElevatorFloorListPacket packet, IPayloadContext context) {
		packet.handle((LocalPlayer) context.player());
	}

	public record RequestFloorList(int entityId) implements CustomPacketPayload {
		public static final StreamCodec<ByteBuf, RequestFloorList> STREAM_CODEC = ByteBufCodecs.INT.map(
				RequestFloorList::new, RequestFloorList::entityId
		);

		public RequestFloorList(AbstractContraptionEntity entity) {
			this(entity.getId());
		}

		public void handle(ServerPlayer sender) {
			Entity entityByID = sender.level()
					.getEntity(entityId);
			if (!(entityByID instanceof AbstractContraptionEntity ace))
				return;
			if (!(ace.getContraption()instanceof ElevatorContraption ec))
				return;
			PacketDistributor.sendToPlayer(sender,
					new ElevatorFloorListPacket(ace, ec.namesList));
		}

		public static final Type<RequestFloorList> TYPE = new Type<>(Create.asResource("request_floor_list"));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public static void handle(RequestFloorList packet, IPayloadContext context) {
			packet.handle((ServerPlayer) context.player());
		}
	}

}
