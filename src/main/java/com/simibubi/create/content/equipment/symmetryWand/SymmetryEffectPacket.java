package com.simibubi.create.content.equipment.symmetryWand;

import java.util.List;

import com.simibubi.create.Create;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SymmetryEffectPacket(BlockPos mirror, List<BlockPos> positions) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, SymmetryEffectPacket> STREAM_CODEC = StreamCodec.composite(
	        BlockPos.STREAM_CODEC, SymmetryEffectPacket::mirror,
			CatnipStreamCodecBuilders.list(BlockPos.STREAM_CODEC), SymmetryEffectPacket::positions,
	        SymmetryEffectPacket::new
	);

	public static final Type<SymmetryEffectPacket> TYPE = new Type<>(Create.asResource("symmetry_effect"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SymmetryEffectPacket packet, IPayloadContext context) {
		packet.handle(context.player());
	}

	public void handle(Player player) {
		if (player.position().distanceTo(Vec3.atLowerCornerOf(mirror)) > 100)
			return;
		for (BlockPos to : positions)
			SymmetryHandlerClient.drawEffect(mirror, to);
	}
}
