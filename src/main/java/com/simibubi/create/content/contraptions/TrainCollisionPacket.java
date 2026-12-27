package com.simibubi.create.content.contraptions;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.damageTypes.CreateDamageSources;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TrainCollisionPacket(int damage, int contraptionEntityId) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, TrainCollisionPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.INT, TrainCollisionPacket::damage,
		ByteBufCodecs.INT, TrainCollisionPacket::contraptionEntityId,
		TrainCollisionPacket::new);

	public static final Type<TrainCollisionPacket> TYPE = new Type<>(Create.asResource("train_collision"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(TrainCollisionPacket packet, IPayloadContext context) {
		if (context.player() instanceof ServerPlayer player)
			packet.handle(player);
	}

	public void handle(ServerPlayer player) {
		Level level = player.level();
		Entity entity = level.getEntity(contraptionEntityId);
		if (!(entity instanceof CarriageContraptionEntity cce))
			return;

		CreateDamageSources.hurt(player, CreateDamageSources.runOver(level, cce), damage);
		level.playSound(player, entity.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 1, .75f);
	}
}
