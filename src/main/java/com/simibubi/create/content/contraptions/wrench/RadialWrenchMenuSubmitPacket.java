package com.simibubi.create.content.contraptions.wrench;

import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.lib.codecs.CatnipStreamCodecs;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RadialWrenchMenuSubmitPacket(BlockPos blockPos, BlockState newState) implements CustomPacketPayload {
	public static final Type<RadialWrenchMenuSubmitPacket> TYPE =
		new Type<>(Create.asResource("radial_wrench_menu_submit"));

	public static final StreamCodec<ByteBuf, RadialWrenchMenuSubmitPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, RadialWrenchMenuSubmitPacket::blockPos,
		CatnipStreamCodecs.BLOCK_STATE, RadialWrenchMenuSubmitPacket::newState,
		RadialWrenchMenuSubmitPacket::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void handle(ServerPlayer player) {
		Level level = player.level();

		if (player.isSpectator() || !player.mayBuild())
			return;
		if (!player.getMainHandItem()
			.is(AllItems.WRENCH.get()))
			return;
		if (!player.isWithinBlockInteractionRange(blockPos, 1) || !level.mayInteract(player, blockPos))
			return;
		if (!level.getBlockState(blockPos)
			.is(newState.getBlock()))
			return;

		BlockState updatedState = Block.updateFromNeighbourShapes(newState, level, blockPos);
		KineticBlockEntity.switchToBlockState(level, blockPos, updatedState);

		IWrenchable.playRotateSound(level, blockPos);
	}

	public static void handle(RadialWrenchMenuSubmitPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}
}
