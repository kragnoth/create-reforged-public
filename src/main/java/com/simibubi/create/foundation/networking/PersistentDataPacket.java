package com.simibubi.create.foundation.networking;

import java.util.HashSet;

import com.simibubi.create.Create;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PersistentDataPacket(int entityId, CompoundTag data) implements CustomPacketPayload {

	public static final StreamCodec<FriendlyByteBuf, PersistentDataPacket> STREAM_CODEC =
		StreamCodec.composite(ByteBufCodecs.VAR_INT, PersistentDataPacket::entityId, ByteBufCodecs.COMPOUND_TAG,
			PersistentDataPacket::data, PersistentDataPacket::new);
	public static final Type<PersistentDataPacket> TYPE = new Type<>(Create.asResource("persistent_data"));

	public interface Listener {
		void onPersistentDataUpdated();
	}

	public PersistentDataPacket(Entity entity) {
		this(entity.getId(), entity.getPersistentData());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PersistentDataPacket packet, IPayloadContext context) {
		Entity entity = context.player()
			.level()
			.getEntity(packet.entityId);
		if (entity == null)
			return;
		CompoundTag data = entity.getPersistentData();
		new HashSet<>(data.keySet()).forEach(data::remove);
		data.merge(packet.data);
		if (entity instanceof Listener listener)
			listener.onPersistentDataUpdated();
	}
}
