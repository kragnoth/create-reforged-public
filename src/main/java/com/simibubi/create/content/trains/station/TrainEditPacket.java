package com.simibubi.create.content.trains.station;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.UUID;

import com.mojang.datafixers.util.Function4;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public abstract class TrainEditPacket implements CustomPacketPayload {
	protected final UUID id;
	protected final String name;
	protected final Identifier iconType;
	protected final int mapColor;

	protected TrainEditPacket(UUID id, String name, Identifier iconType, int mapColor) {
		this.id = id;
		this.name = name;
		this.iconType = iconType;
		this.mapColor = mapColor;
	}

	private static <T extends TrainEditPacket> StreamCodec<ByteBuf, T> codec(Function4<UUID, String, Identifier, Integer, T> factory) {
		return StreamCodec.composite(
				UUIDUtil.STREAM_CODEC, packet -> packet.id,
				ByteBufCodecs.stringUtf8(256), packet -> packet.name,
				Identifier.STREAM_CODEC, packet -> packet.iconType,
				ByteBufCodecs.INT, packet -> packet.mapColor,
				factory
		);
	}
	
	public void handleSided(Player sender) {
		Level level = sender == null ? null : sender.level();
		Train train = Create.RAILWAYS.sided(level).trains.get(id);
		if (train == null)
			return;
		if (!name.isBlank()) {
			train.name = Component.literal(name);
		}
		train.icon = TrainIconType.byId(iconType);
		train.mapColorIndex = mapColor;
		if (sender != null)
			PacketDistributor.sendToAllPlayers(new TrainEditReturnPacket(id, name, iconType, mapColor));
	}

	public static class Serverbound extends TrainEditPacket {
		public static final StreamCodec<ByteBuf, Serverbound> STREAM_CODEC = codec(Serverbound::new);

		public Serverbound(UUID id, String name, Identifier iconType, int mapColor) {
			super(id, name, iconType, mapColor);
		}

		public static void handle(Serverbound packet, IPayloadContext context) {
			packet.handleSided(context.player());
		}

		public static final Type<Serverbound> TYPE = new Type<>(Create.asResource("c_configure_train"));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static class TrainEditReturnPacket extends TrainEditPacket {
		public static final StreamCodec<ByteBuf, TrainEditReturnPacket> STREAM_CODEC = codec(TrainEditReturnPacket::new);

		public TrainEditReturnPacket(UUID id, String name, Identifier iconType,  int mapColor) {
			super(id, name, iconType, mapColor);
		}

		public static void handle(TrainEditReturnPacket packet, IPayloadContext context) {
			packet.handleSided(null);
		}

		public static final Type<TrainEditReturnPacket> TYPE = new Type<>(Create.asResource("s_configure_train"));

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

}
