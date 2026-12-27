package com.simibubi.create.content.equipment.zapper;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperClient;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler.LaserBeam;

import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public class ZapperBeamPacket extends ShootGadgetPacket {
	public static final Type<ZapperBeamPacket> TYPE = new Type<>(Create.asResource("beam_effect"));
	public static final StreamCodec<ByteBuf, ZapperBeamPacket> STREAM_CODEC = StreamCodec.composite(
			CatnipStreamCodecs.VEC3, packet -> packet.location,
			CatnipStreamCodecs.HAND, packet -> packet.hand,
			ByteBufCodecs.BOOL, packet -> packet.self,
			CatnipStreamCodecs.VEC3, packet -> packet.target,
			ZapperBeamPacket::new
	);

	private final Vec3 target;

	public ZapperBeamPacket(Vec3 start, InteractionHand hand, boolean self, Vec3 target) {
		super(start, hand, self);
		this.target = target;
	}

	@Override
	protected ShootableGadgetRenderHandler getHandler() {
		return WorldshaperClient.RENDER_HANDLER;
	}

	@Override
	protected void handleAdditional() {
		WorldshaperClient.RENDER_HANDLER.addBeam(new LaserBeam(location, target));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(ZapperBeamPacket packet, IPayloadContext context) {
		packet.handle();
	}

}
