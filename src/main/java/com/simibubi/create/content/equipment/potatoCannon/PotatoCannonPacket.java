package com.simibubi.create.content.equipment.potatoCannon;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.zapper.ShootGadgetPacket;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetRenderHandler;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class PotatoCannonPacket extends ShootGadgetPacket {
	public static final StreamCodec<RegistryFriendlyByteBuf, PotatoCannonPacket> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecs.VEC3, packet -> packet.location,
		CatnipStreamCodecs.VEC3, packet -> packet.motion,
		ItemStack.OPTIONAL_STREAM_CODEC, packet -> packet.item,
		CatnipStreamCodecs.HAND, packet -> packet.hand,
		ByteBufCodecs.FLOAT, packet -> packet.pitch,
		ByteBufCodecs.BOOL, packet -> packet.self,
		PotatoCannonPacket::new
	);
	public static final Type<PotatoCannonPacket> TYPE = new Type<>(Create.asResource("potato_cannon"));

	private final float pitch;
	private final Vec3 motion;
	private final ItemStack item;

	public PotatoCannonPacket(Vec3 location, Vec3 motion, ItemStack item, InteractionHand hand, float pitch, boolean self) {
		super(location, hand, self);
		this.motion = motion;
		this.item = item;
		this.pitch = pitch;
	}

	@Override
	protected void handleAdditional() {
		PotatoCannonClient.RENDER_HANDLER.beforeShoot(pitch, location, motion, item);
	}

	@Override
	protected ShootableGadgetRenderHandler getHandler() {
		return PotatoCannonClient.RENDER_HANDLER;
	}

	public static void handle(PotatoCannonPacket packet, IPayloadContext context) {
		packet.handle();
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
