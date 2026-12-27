package com.simibubi.create.content.trains.graph;

import java.util.UUID;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.GlobalRailwayManager;

import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;

public abstract class TrackGraphPacket implements CustomPacketPayload {

	public UUID graphId;
	public int netId;
	public boolean packetDeletesGraph;

	public void handle(LocalPlayer player) {
		this.handle(CreateClient.RAILWAYS, CreateClient.RAILWAYS.getOrCreateGraph(graphId, netId));
	}

	protected abstract void handle(GlobalRailwayManager manager, TrackGraph graph);


	public static void handle(TrackGraphPacket packet, IPayloadContext context) {
		packet.handle((LocalPlayer) context.player());
	}

}
