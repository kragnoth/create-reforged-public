package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.content.schematics.SchematicInstances;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SchematicSyncPacket(int slot, boolean deployed, BlockPos anchor, Rotation rotation, Mirror mirror) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, SchematicSyncPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SchematicSyncPacket::slot,
			ByteBufCodecs.BOOL, SchematicSyncPacket::deployed,
			BlockPos.STREAM_CODEC, SchematicSyncPacket::anchor,
			CatnipStreamCodecs.ROTATION, SchematicSyncPacket::rotation,
			CatnipStreamCodecs.MIRROR, SchematicSyncPacket::mirror,
	        SchematicSyncPacket::new
	);

	public SchematicSyncPacket(int slot, StructurePlaceSettings settings, BlockPos anchor, boolean deployed) {
		this(slot, deployed, anchor, settings.getRotation(), settings.getMirror());
	}

	public static final Type<SchematicSyncPacket> TYPE = new Type<>(Create.asResource("sync_schematic"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SchematicSyncPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer player) {
		ItemStack stack;
		if (slot == -1) {
			stack = player.getMainHandItem();
		} else {
			stack = player.getInventory().getItem(slot);
		}
		if (!stack.is(AllItems.SCHEMATIC.get())) {
			return;
		}
		stack.set(AllDataComponents.SCHEMATIC_DEPLOYED, deployed);
		stack.set(AllDataComponents.SCHEMATIC_ANCHOR, anchor);
		stack.set(AllDataComponents.SCHEMATIC_ROTATION, rotation);
		stack.set(AllDataComponents.SCHEMATIC_MIRROR, mirror);
		SchematicInstances.clearHash(stack);
	}
}
