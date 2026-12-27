package com.simibubi.create.content.trains;

import com.simibubi.create.content.trains.graph.TrackGraphPacket;
import com.simibubi.create.content.trains.graph.TrackGraphRequestPacket;
import com.simibubi.create.content.trains.graph.TrackGraphRollCallPacket;
import com.simibubi.create.content.trains.graph.TrackGraphSyncPacket;
import com.simibubi.create.content.trains.signal.SignalEdgeGroupPacket;
import com.simibubi.create.content.trains.track.CurvedTrackDestroyPacket;
import com.simibubi.create.content.trains.track.CurvedTrackSelectionPacket;
import com.simibubi.create.content.trains.track.PlaceExtendedCurvePacket;
import com.simibubi.create.foundation.blockEntity.RemoveBlockEntityPacket;
import com.simibubi.create.foundation.networking.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class TrackPackets {

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(AllPackets.NETWORK_VERSION);
		registrar.playToClient(TrackGraphSyncPacket.TYPE, TrackGraphSyncPacket.STREAM_CODEC, TrackGraphPacket::handle);
		registrar.playToClient(TrackGraphRollCallPacket.TYPE, TrackGraphRollCallPacket.STREAM_CODEC,
			TrackGraphRollCallPacket::handle);
		registrar.playToClient(SignalEdgeGroupPacket.TYPE, SignalEdgeGroupPacket.STREAM_CODEC,
			SignalEdgeGroupPacket::handle);
		registrar.playToClient(RemoveBlockEntityPacket.TYPE, RemoveBlockEntityPacket.STREAM_CODEC,
			RemoveBlockEntityPacket::handle);
		registrar.playToServer(TrackGraphRequestPacket.TYPE, TrackGraphRequestPacket.STREAM_CODEC,
			TrackGraphRequestPacket::handle);
		registrar.playToServer(CurvedTrackDestroyPacket.TYPE, CurvedTrackDestroyPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(CurvedTrackSelectionPacket.TYPE, CurvedTrackSelectionPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(PlaceExtendedCurvePacket.TYPE, PlaceExtendedCurvePacket.STREAM_CODEC,
			PlaceExtendedCurvePacket::handle);
		registrar.playToClient(com.simibubi.create.content.trains.entity.AddTrainPacket.TYPE,
			com.simibubi.create.content.trains.entity.AddTrainPacket.STREAM_CODEC,
			com.simibubi.create.content.trains.entity.AddTrainPacket::handle);
		registrar.playToClient(com.simibubi.create.content.trains.entity.RemoveTrainPacket.TYPE,
			com.simibubi.create.content.trains.entity.RemoveTrainPacket.STREAM_CODEC,
			com.simibubi.create.content.trains.entity.RemoveTrainPacket::handle);
		registrar.playToClient(com.simibubi.create.content.trains.entity.TrainPromptPacket.TYPE,
			com.simibubi.create.content.trains.entity.TrainPromptPacket.STREAM_CODEC,
			com.simibubi.create.content.trains.entity.TrainPromptPacket::handle);
		registrar.playToServer(com.simibubi.create.content.trains.entity.TrainRelocationPacket.TYPE,
			com.simibubi.create.content.trains.entity.TrainRelocationPacket.STREAM_CODEC,
			com.simibubi.create.content.trains.entity.TrainRelocationPacket::handle);
		registrar.playToClient(com.simibubi.create.content.contraptions.ContraptionRelocationPacket.TYPE,
			com.simibubi.create.content.contraptions.ContraptionRelocationPacket.STREAM_CODEC,
			com.simibubi.create.content.contraptions.ContraptionRelocationPacket::handle);
		registrar.playToServer(com.simibubi.create.content.contraptions.TrainCollisionPacket.TYPE,
			com.simibubi.create.content.contraptions.TrainCollisionPacket.STREAM_CODEC,
			com.simibubi.create.content.contraptions.TrainCollisionPacket::handle);
	}

}
