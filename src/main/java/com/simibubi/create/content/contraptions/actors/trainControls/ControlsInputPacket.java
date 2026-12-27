package com.simibubi.create.content.contraptions.actors.trainControls;

import com.simibubi.create.Create;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public record ControlsInputPacket(List<Integer> activatedButtons, boolean press, int contraptionEntityId,
								  BlockPos controlsPos, boolean stopControlling) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, ControlsInputPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ControlsInputPacket::activatedButtons,
			ByteBufCodecs.BOOL, ControlsInputPacket::press,
			ByteBufCodecs.INT, ControlsInputPacket::contraptionEntityId,
			BlockPos.STREAM_CODEC, ControlsInputPacket::controlsPos,
			ByteBufCodecs.BOOL, ControlsInputPacket::stopControlling,
	        ControlsInputPacket::new
	);

	public static final Type<ControlsInputPacket> TYPE = new Type<>(Create.asResource("controls_input"));

	public static void handle(ControlsInputPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public ControlsInputPacket(Collection<Integer> activatedButtons, boolean press, int contraptionEntityId, BlockPos controlsPos, boolean stopControlling) {
		this(List.copyOf(activatedButtons), press, contraptionEntityId, controlsPos, stopControlling);
	}

	public void handle(ServerPlayer player) {
		Level world = player.level();
		UUID uniqueID = player.getUUID();

		if (player.isSpectator() && press)
			return;

		Entity entity = world.getEntity(contraptionEntityId);
		if (!(entity instanceof AbstractContraptionEntity ace))
			return;
		if (stopControlling) {
			ace.stopControlling(controlsPos);
			return;
		}

		if (ace.canInteractWithBlock(player, controlsPos, 16))
			ControlsServerHandler.receivePressed(world, ace, controlsPos, uniqueID, activatedButtons, press);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
