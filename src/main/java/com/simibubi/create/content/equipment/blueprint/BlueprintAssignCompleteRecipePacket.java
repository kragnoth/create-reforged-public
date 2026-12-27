package com.simibubi.create.content.equipment.blueprint;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public record BlueprintAssignCompleteRecipePacket(Identifier recipeId) implements CustomPacketPayload {
	public static final StreamCodec<ByteBuf, BlueprintAssignCompleteRecipePacket> STREAM_CODEC = Identifier.STREAM_CODEC.map(
			BlueprintAssignCompleteRecipePacket::new, BlueprintAssignCompleteRecipePacket::recipeId
	);

	public void handle(ServerPlayer player) {
		if (player.containerMenu instanceof BlueprintMenu c) {
			player.level()
				.getServer()
				.getRecipeManager()
				.byKey(ResourceKey.create(Registries.RECIPE, recipeId))
					.ifPresent(r -> BlueprintItem.assignCompleteRecipe(c.player.level(), c.ghostInventory, r.value()));
		}
	}

	public static final Type<BlueprintAssignCompleteRecipePacket> TYPE = new Type<>(Create.asResource("blueprint_complete_recipe"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(BlueprintAssignCompleteRecipePacket packet, IPayloadContext context) {
		packet.handle((ServerPlayer) context.player());
	}
}
