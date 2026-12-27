package com.simibubi.create.content.trains.track;

import net.minecraft.core.registries.BuiltInRegistries;
import com.simibubi.create.Create;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.apache.commons.lang3.mutable.MutableObject;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.track.TrackTargetingBlockItem.OverlapResult;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class CurvedTrackSelectionPacket extends BlockEntityConfigurationPacket<TrackBlockEntity> {
	public static final StreamCodec<ByteBuf, CurvedTrackSelectionPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, packet -> packet.pos,
			BlockPos.STREAM_CODEC, packet -> packet.targetPos,
			ByteBufCodecs.BOOL, packet -> packet.front,
			ByteBufCodecs.VAR_INT, packet -> packet.segment,
			ByteBufCodecs.VAR_INT, packet -> packet.slot,
			CurvedTrackSelectionPacket::new
	);

	private final BlockPos targetPos;
	private final boolean front;
	private final int segment;
	private final int slot;

	public CurvedTrackSelectionPacket(BlockPos pos, BlockPos targetPos, boolean front, int segment, int slot) {
		super(pos);
		this.targetPos = targetPos;
		this.front = front;
		this.segment = segment;
		this.slot = slot;
	}

	@Override
	protected void applySettings(ServerPlayer player, TrackBlockEntity be) {
		if (player.getInventory().getSelectedSlot() != slot)
			return;
		ItemStack stack = player.getInventory()
			.getItem(slot);
		if (!(stack.getItem() instanceof TrackTargetingBlockItem))
			return;
		if (player.isShiftKeyDown() && stack.has(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS.get())) {
			player.sendOverlayMessage(CreateLang.translateDirect("track_target.clear"));
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS.get());
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_DIRECTION.get());
			stack.remove(AllDataComponents.TRACK_TARGETING_ITEM_BEZIER.get());
			AllSoundEvents.CONTROLLER_CLICK.playOnServer(player.level(), pos, 1, .5f);
			return;
		}

		EdgePointType<?> type = stack.is(BuiltInRegistries.ITEM.getValue(Create.asResource("track_signal"))) ? EdgePointType.SIGNAL : EdgePointType.STATION;
		MutableObject<OverlapResult> result = new MutableObject<>(null);
		BezierTrackPointLocation bezierTrackPointLocation = new BezierTrackPointLocation(targetPos, segment);
		TrackTargetingBlockItem.withGraphLocation(player.level(), pos, front,
				bezierTrackPointLocation, type, (overlap, location) -> result.setValue(overlap));

		if (result.getValue().feedback != null) {
			player.sendOverlayMessage(CreateLang.translateDirect(result.getValue().feedback)
				.withStyle(ChatFormatting.RED));
			AllSoundEvents.DENY.playOnServer(player.level(), pos, .5f, 1);
			return;
		}

		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_POS.get(), pos);
		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_SELECTED_DIRECTION.get(), front);
		stack.set(AllDataComponents.TRACK_TARGETING_ITEM_BEZIER.get(), bezierTrackPointLocation);

		player.sendOverlayMessage(CreateLang.translateDirect("track_target.set"));
		AllSoundEvents.CONTROLLER_CLICK.playOnServer(player.level(), pos);
	}

	@Override
	protected int maxRange() {
		return AllConfigs.maxTrackPlacementLength() + 16;
	}

	public static final Type<CurvedTrackSelectionPacket> TYPE = new Type<>(Create.asResource("select_curved_track"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
