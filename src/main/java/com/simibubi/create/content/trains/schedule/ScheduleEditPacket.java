package com.simibubi.create.content.trains.schedule;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.simibubi.create.Create;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record ScheduleEditPacket(Schedule schedule) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ScheduleEditPacket> STREAM_CODEC = Schedule.STREAM_CODEC.map(
			ScheduleEditPacket::new, ScheduleEditPacket::schedule
	);

	public static void handle(ScheduleEditPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	private void handle(ServerPlayer sender) {
		ItemStack mainHandItem = sender.getMainHandItem();
		if (!mainHandItem.is(AllItems.SCHEDULE.get()))
			return;

		if (schedule.entries.isEmpty()) {
			mainHandItem.remove(AllDataComponents.TRAIN_SCHEDULE);
		} else
			mainHandItem.set(AllDataComponents.TRAIN_SCHEDULE, schedule.write(sender.registryAccess()));

		sender.getCooldowns()
				.addCooldown(mainHandItem, 5);
	}

	public static final Type<ScheduleEditPacket> TYPE = new Type<>(Create.asResource("configure_schedule"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
