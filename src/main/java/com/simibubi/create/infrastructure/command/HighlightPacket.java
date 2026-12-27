package com.simibubi.create.infrastructure.command;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import com.simibubi.create.AllSpecialTextures;

import io.netty.buffer.ByteBuf;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.shapes.Shapes;

import net.neoforged.api.distmarker.Dist;

public record HighlightPacket(BlockPos pos) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, HighlightPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(HighlightPacket::new, p -> p.pos);

	public void handle(LocalPlayer player) {
		if (!player.level().isLoaded(pos)) {
			return;
		}

		Outliner.getInstance().showAABB("highlightCommand", Shapes.block().bounds().move(pos), 200)
			.lineWidth(1 / 32f)
			.colored(0xEeEeEe)
			.withFaceTexture(AllSpecialTextures.SELECTION);
	}

	public static final Type<HighlightPacket> TYPE = new Type<>(Create.asResource("block_highlight"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(HighlightPacket packet, IPayloadContext context) {
		packet.handle((LocalPlayer) context.player());
	}
}
