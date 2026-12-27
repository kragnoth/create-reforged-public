package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.Create;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SchematicPlacePacket(ItemStack stack) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, SchematicPlacePacket> STREAM_CODEC = ItemStack.STREAM_CODEC.map(
			SchematicPlacePacket::new, SchematicPlacePacket::stack
	);

	public static final Type<SchematicPlacePacket> TYPE = new Type<>(Create.asResource("place_schematic"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(SchematicPlacePacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}

	public void handle(ServerPlayer player) {
		if (player == null) {
			return;
		}
		if (!player.isCreative()) {
			return;
		}

		Level level = player.level();
		SchematicPrinter printer = new SchematicPrinter();
		printer.loadSchematic(this.stack, level, !player.canUseGameMasterBlocks());
		if (!printer.isLoaded() || printer.isErrored()) {
			return;
		}

		boolean includeAir = AllConfigs.creativePrintIncludesAir();

		while (printer.advanceCurrentPos()) {
			if (!printer.shouldPlaceCurrent(level)) {
				continue;
			}

			printer.handleCurrentTarget((pos, state, blockEntity) -> {
				boolean placingAir = state.isAir();
				if (placingAir && !includeAir) {
					return;
				}

				CompoundTag data = BlockHelper.prepareBlockEntityData(level, state, blockEntity);
				BlockHelper.placeSchematicBlock(level, state, pos, null, data);
			}, (pos, entity) -> {
				level.addFreshEntity(entity);
			});
		}
	}
}
