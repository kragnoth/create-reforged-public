package com.simibubi.create.content.trains.entity;

import java.util.UUID;

import com.simibubi.create.Create;
import com.simibubi.create.content.contraptions.ContraptionRelocationPacket;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TrainRelocationPacket(UUID trainId, BlockPos pos, Vec3 lookAngle, int entityId, boolean direction,
									BezierTrackPointLocation hoveredBezier) implements CustomPacketPayload {

	public static final StreamCodec<ByteBuf, TrainRelocationPacket> STREAM_CODEC = StreamCodec.composite(
			UUIDUtil.STREAM_CODEC, TrainRelocationPacket::trainId,
			BlockPos.STREAM_CODEC, TrainRelocationPacket::pos,
			CatnipStreamCodecs.VEC3, TrainRelocationPacket::lookAngle,
			ByteBufCodecs.INT, TrainRelocationPacket::entityId,
			ByteBufCodecs.BOOL, TrainRelocationPacket::direction,
			CatnipStreamCodecBuilders.nullable(BezierTrackPointLocation.STREAM_CODEC), TrainRelocationPacket::hoveredBezier,
	        TrainRelocationPacket::new
	);

	public static final Type<TrainRelocationPacket> TYPE = new Type<>(Create.asResource("relocate_train"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(TrainRelocationPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer sender) {
		Train train = Create.RAILWAYS.trains.get(trainId);
		Entity entity = sender.level().getEntity(entityId);

		String messagePrefix = sender.getName()
				.getString() + " could not relocate Train ";

		if (train == null || !(entity instanceof CarriageContraptionEntity cce)) {
			Create.LOGGER.warn(messagePrefix + trainId.toString()
					.substring(0, 5) + ": not present on server");
			return;
		}

		if (!train.id.equals(cce.trainId))
			return;

		int verifyDistance = AllConfigs.maxTrackPlacementLength() * 2;
		if (!sender.isWithinBlockInteractionRange(pos, verifyDistance)) {
			Create.LOGGER.warn(messagePrefix + train.name.getString() + ": player too far from clicked pos");
			return;
		}
		if (!sender.isWithinEntityInteractionRange(cce, verifyDistance)) {
			Create.LOGGER.warn(messagePrefix + train.name.getString() + ": player too far from carriage entity");
			return;
		}

		if (TrainRelocator.relocate(train, sender.level(), pos, hoveredBezier, direction, lookAngle, false)) {
			sender.sendOverlayMessage(CreateLang.translateDirect("train.relocate.success")
					.withStyle(ChatFormatting.GREEN));
			train.carriages.forEach(c -> c.forEachPresentEntity(e -> {
				e.nonDamageTicks = 10;
				PacketDistributor.sendToPlayersTrackingEntity(e,
						new ContraptionRelocationPacket(e.getId()));
			}));
			return;
		}

		Create.LOGGER.warn(messagePrefix + train.name.getString() + ": relocation failed server-side");
	}
}
