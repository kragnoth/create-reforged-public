package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.network.handling.IPayloadContext;

public record FactoryPanelEffectPacket(FactoryPanelPosition fromPos, FactoryPanelPosition toPos, boolean success)
	implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, FactoryPanelEffectPacket> STREAM_CODEC = StreamCodec.composite(
		FactoryPanelPosition.STREAM_CODEC, FactoryPanelEffectPacket::fromPos,
		FactoryPanelPosition.STREAM_CODEC, FactoryPanelEffectPacket::toPos,
		ByteBufCodecs.BOOL, FactoryPanelEffectPacket::success,
		FactoryPanelEffectPacket::new
	);

	public static final Type<FactoryPanelEffectPacket> TYPE = new Type<>(Create.asResource("factory_panel_effect"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(FactoryPanelEffectPacket packet, IPayloadContext context) {
		packet.handle(context.player()
			.level());
	}

	private void handle(Level level) {
		BlockState blockState = level.getBlockState(fromPos.pos());
		if (!blockState.is(AllBlocks.FACTORY_GAUGE.get()))
			return;
		FactoryPanelBehaviour panelBehaviour = FactoryPanelBehaviour.at(level, toPos);
		if (panelBehaviour != null) {
			panelBehaviour.bulb.setValue(1);
			FactoryPanelConnection connection = panelBehaviour.targetedBy.get(fromPos);
			if (connection != null)
				connection.success = success;
		}
	}
}
