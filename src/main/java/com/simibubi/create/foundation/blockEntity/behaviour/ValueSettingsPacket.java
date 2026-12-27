package com.simibubi.create.foundation.blockEntity.behaviour;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ValueSettingsPacket(BlockPos pos, int row, int value, @Nullable InteractionHand interactHand,
	@Nullable BlockHitResult hitResult, Direction side, boolean ctrlDown, int behaviourIndex)
	implements CustomPacketPayload {

	public static final Type<ValueSettingsPacket> TYPE = new Type<>(Create.asResource("value_settings"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ValueSettingsPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, ValueSettingsPacket::pos,
		ByteBufCodecs.VAR_INT, ValueSettingsPacket::row,
		ByteBufCodecs.VAR_INT, ValueSettingsPacket::value,
		ByteBufCodecs.optional(InteractionHand.STREAM_CODEC), p -> Optional.ofNullable(p.interactHand),
		ByteBufCodecs.optional(StreamCodec.of(FriendlyByteBuf::writeBlockHitResult, FriendlyByteBuf::readBlockHitResult)),
		p -> Optional.ofNullable(p.hitResult),
		Direction.STREAM_CODEC, ValueSettingsPacket::side,
		ByteBufCodecs.BOOL, ValueSettingsPacket::ctrlDown,
		ByteBufCodecs.VAR_INT, ValueSettingsPacket::behaviourIndex,
		(pos, row, value, hand, hit, side, ctrlDown, index) -> new ValueSettingsPacket(pos, row, value,
			hand.orElse(null), hit.orElse(null), side, ctrlDown, index));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ValueSettingsPacket packet, IPayloadContext context) {
		if (!(context.player() instanceof ServerPlayer player))
			return;
		if (player.isSpectator() || !player.mayBuild())
			return;
		Level world = player.level();
		if (!world.isLoaded(packet.pos))
			return;
		if (!player.isWithinBlockInteractionRange(packet.pos, 20))
			return;
		BlockEntity blockEntity = world.getBlockEntity(packet.pos);
		if (!(blockEntity instanceof SmartBlockEntity be))
			return;

		packet.applySettings(player, be);
		be.sendData();
		be.setChanged();
	}

	private void applySettings(ServerPlayer player, SmartBlockEntity be) {
		for (BlockEntityBehaviour behaviour : be.getAllBehaviours()) {
			if (!(behaviour instanceof ValueSettingsBehaviour valueSettingsBehaviour))
				continue;
			if (!valueSettingsBehaviour.acceptsValueSettings())
				continue;
			if (behaviourIndex != valueSettingsBehaviour.netId())
				continue;
			if (interactHand != null) {
				if (hitResult != null)
					valueSettingsBehaviour.onShortInteract(player, interactHand, side, hitResult);
				return;
			}
			valueSettingsBehaviour.setValueSettings(player, new ValueSettings(row, value), ctrlDown);
			return;
		}
	}
}
