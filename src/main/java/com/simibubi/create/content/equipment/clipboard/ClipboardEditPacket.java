package com.simibubi.create.content.equipment.clipboard;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;

import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.api.nbt.NBTProcessors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record ClipboardEditPacket(int hotbarSlot, @Nullable ClipboardContent clipboardContent,
								  @Nullable BlockPos targetedBlock) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ClipboardEditPacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, ClipboardEditPacket::hotbarSlot,
		CatnipStreamCodecBuilders.nullable(ClipboardContent.STREAM_CODEC), ClipboardEditPacket::clipboardContent,
		CatnipStreamCodecBuilders.nullable(BlockPos.STREAM_CODEC), ClipboardEditPacket::targetedBlock,
		ClipboardEditPacket::new
	);

	public void handle(ServerPlayer sender) {
		ClipboardContent processedContent = clipboardProcessor(clipboardContent);

		if (targetedBlock != null) {
			Level world = sender.level();
			if (!world.isLoaded(targetedBlock))
				return;
			if (!sender.isWithinBlockInteractionRange(targetedBlock, 20))
				return;
			if (world.getBlockEntity(targetedBlock) instanceof ClipboardBlockEntity cbe) {
				PatchedDataComponentMap map = new PatchedDataComponentMap(cbe.components());
				if (processedContent == null) {
					map.remove(AllDataComponents.CLIPBOARD_CONTENT.get());
				} else {
					map.set(AllDataComponents.CLIPBOARD_CONTENT.get(), processedContent);
				}
				cbe.setComponents(map);
				cbe.onEditedBy(sender);
			}
			return;
		}

		ItemStack itemStack = sender.getInventory()
				.getItem(hotbarSlot);
		if (!itemStack.is(AllBlocks.CLIPBOARD.asItem()))
			return;
		if (processedContent == null) {
			itemStack.remove(AllDataComponents.CLIPBOARD_CONTENT.get());
		} else {
			itemStack.set(AllDataComponents.CLIPBOARD_CONTENT.get(), processedContent);
		}
	}

	public static final Type<ClipboardEditPacket> TYPE = new Type<>(Create.asResource("clipboard_edit"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ClipboardEditPacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public static @Nullable ClipboardContent clipboardProcessor(@Nullable ClipboardContent content) {
		if (content == null)
			return null;

		for (List<ClipboardEntry> page : content.pages()) {
			for (ClipboardEntry entry : page) {
				if (NBTProcessors.textComponentHasClickEvent(entry.text))
					return null;
			}
		}

		return content;
	}
}
