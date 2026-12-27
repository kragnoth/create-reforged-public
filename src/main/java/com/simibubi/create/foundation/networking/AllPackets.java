package com.simibubi.create.foundation.networking;

import com.simibubi.create.content.equipment.zapper.terrainzapper.ConfigureWorldshaperPacket;
import com.simibubi.create.content.equipment.zapper.ZapperBeamPacket;
import com.simibubi.create.content.equipment.blueprint.BlueprintAssignCompleteRecipePacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxDisposeAllPacket;
import com.simibubi.create.content.equipment.toolbox.ToolboxEquipPacket;
import com.simibubi.create.content.equipment.clipboard.ClipboardEditPacket;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonPacket;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkConfigurationPacket;
import com.simibubi.create.content.contraptions.ContraptionBlockChangedPacket;
import com.simibubi.create.content.contraptions.ContraptionColliderLockPacket;
import com.simibubi.create.content.contraptions.ContraptionDisassemblyPacket;
import com.simibubi.create.content.contraptions.ContraptionStallPacket;
import com.simibubi.create.content.contraptions.MountedStorageSyncPacket;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionDisableActorPacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactEditPacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorTargetFloorPacket;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionUpdatePacket;
import com.simibubi.create.content.contraptions.glue.GlueEffectPacket;
import com.simibubi.create.content.contraptions.glue.SuperGlueRemovalPacket;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionPacket;
import com.simibubi.create.content.contraptions.minecart.CouplingCreationPacket;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartControllerUpdatePacket;
import com.simibubi.create.content.contraptions.sync.ClientMotionPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionSeatMappingPacket;
import com.simibubi.create.content.contraptions.sync.LimbSwingUpdatePacket;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ClientboundChainConveyorRidingPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ServerboundChainConveyorRidingPacket;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmPlacementPacket;
import com.simibubi.create.content.kinetics.transmission.sequencer.ConfigureSequencedGearshiftPacket;
import com.simibubi.create.content.logistics.depot.EjectorElytraPacket;
import com.simibubi.create.content.logistics.depot.EjectorPlacementPacket;
import com.simibubi.create.content.logistics.depot.EjectorTriggerPacket;
import com.simibubi.create.content.logistics.filter.FilterScreenPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerBindPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerInputPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerPacketBase;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerStopLecternPacket;
import com.simibubi.create.content.redstone.thresholdSwitch.ConfigureThresholdSwitchPacket;
import com.simibubi.create.content.schematics.cannon.ConfigureSchematicannonPacket;
import com.simibubi.create.content.schematics.packet.InstantSchematicPacket;
import com.simibubi.create.content.schematics.packet.SchematicPlacePacket;
import com.simibubi.create.content.schematics.packet.SchematicSyncPacket;
import com.simibubi.create.content.schematics.packet.SchematicUploadPacket;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsPacket;
import com.simibubi.create.foundation.gui.menu.ClearMenuPacket;
import com.simibubi.create.foundation.gui.menu.GhostItemSubmitPacket;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import com.simibubi.create.infrastructure.debugInfo.ServerDebugInfoPacket;

import net.minecraft.network.protocol.Packet;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import com.simibubi.create.content.contraptions.MountedStorageSyncPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket;
import com.simibubi.create.content.contraptions.sync.ClientMotionPacket;
import com.simibubi.create.content.contraptions.sync.LimbSwingUpdatePacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerInputPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerBindPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerStopLecternPacket;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerPacketBase;
import com.simibubi.create.content.redstone.thresholdSwitch.ConfigureThresholdSwitchPacket;
import com.simibubi.create.content.logistics.depot.EjectorPlacementPacket;
import com.simibubi.create.content.logistics.depot.EjectorTriggerPacket;
import com.simibubi.create.content.logistics.depot.EjectorElytraPacket;
import com.simibubi.create.content.contraptions.minecart.CouplingCreationPacket;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartControllerUpdatePacket;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionDisableActorPacket;
import com.simibubi.create.content.contraptions.sync.ContraptionSeatMappingPacket;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionUpdatePacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorContactEditPacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorFloorListPacket;
import com.simibubi.create.content.contraptions.elevator.ElevatorTargetFloorPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ServerboundChainConveyorRidingPacket;
import com.simibubi.create.content.equipment.symmetryWand.ConfigureSymmetryWandPacket;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryEffectPacket;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectPacket;
import com.simibubi.create.content.logistics.packagerLink.WiFiEffectPacket;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.LogisticalStockResponsePacket;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderRequestPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryEditPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryHidingPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryRefundPacket;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperLockPacket;
import com.simibubi.create.content.logistics.packagePort.PackagePortConfigurationPacket;
import com.simibubi.create.content.logistics.packagePort.PackagePortPlacementPacket;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterConfigurationPacket;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterEffectPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConfigurationPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnectionPacket;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelEffectPacket;
import com.simibubi.create.content.trains.station.StationEditPacket;
import com.simibubi.create.content.trains.station.TrainEditPacket;
import com.simibubi.create.content.trains.schedule.ScheduleEditPacket;
public class AllPackets {

	public static final String NETWORK_VERSION = "1";

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(NETWORK_VERSION);
		registrar.playToServer(ChainConveyorConnectionPacket.TYPE, ChainConveyorConnectionPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(ServerboundChainConveyorRidingPacket.TYPE,
			ServerboundChainConveyorRidingPacket.STREAM_CODEC, BlockEntityConfigurationPacket::handle);
		registrar.playToClient(ClientboundChainConveyorRidingPacket.TYPE,
			ClientboundChainConveyorRidingPacket.STREAM_CODEC, ClientboundChainConveyorRidingPacket::handle);
		registrar.playToServer(PackagePortConfigurationPacket.TYPE, PackagePortConfigurationPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(PackagePortPlacementPacket.TYPE, PackagePortPlacementPacket.STREAM_CODEC,
			PackagePortPlacementPacket::handle);
		registrar.playToClient(PackagePortPlacementPacket.ClientBoundRequest.TYPE,
			PackagePortPlacementPacket.ClientBoundRequest.STREAM_CODEC, PackagePortPlacementPacket.ClientBoundRequest::handle);
		registrar.playToServer(RedstoneRequesterConfigurationPacket.TYPE,
			RedstoneRequesterConfigurationPacket.STREAM_CODEC, BlockEntityConfigurationPacket::handle);
		registrar.playToClient(RedstoneRequesterEffectPacket.TYPE, RedstoneRequesterEffectPacket.STREAM_CODEC,
			RedstoneRequesterEffectPacket::handle);
		registrar.playToServer(FactoryPanelConnectionPacket.TYPE, FactoryPanelConnectionPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(FactoryPanelConfigurationPacket.TYPE, FactoryPanelConfigurationPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToClient(FactoryPanelEffectPacket.TYPE, FactoryPanelEffectPacket.STREAM_CODEC,
			FactoryPanelEffectPacket::handle);
		registrar.playToServer(ValueSettingsPacket.TYPE, ValueSettingsPacket.STREAM_CODEC, ValueSettingsPacket::handle);
		registrar.playToServer(ArmPlacementPacket.TYPE, ArmPlacementPacket.STREAM_CODEC, ArmPlacementPacket::handle);
		registrar.playToClient(ArmPlacementPacket.ClientBoundRequest.TYPE,
			ArmPlacementPacket.ClientBoundRequest.STREAM_CODEC, ArmPlacementPacket.ClientBoundRequest::handle);
		registrar.playToServer(ConfigureSequencedGearshiftPacket.TYPE, ConfigureSequencedGearshiftPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToClient(ServerSpeedProvider.Packet.TYPE, ServerSpeedProvider.Packet.STREAM_CODEC,
			ServerSpeedProvider.Packet::handle);
		registrar.playToServer(FilterScreenPacket.TYPE, FilterScreenPacket.STREAM_CODEC, FilterScreenPacket::handle);
		registrar.playToServer(GhostItemSubmitPacket.TYPE, GhostItemSubmitPacket.STREAM_CODEC,
			GhostItemSubmitPacket::handle);
		registrar.playToServer(ClearMenuPacket.TYPE, ClearMenuPacket.STREAM_CODEC, ClearMenuPacket::handle);
		registrar.playToServer(SuperGlueSelectionPacket.TYPE, SuperGlueSelectionPacket.STREAM_CODEC,
			SuperGlueSelectionPacket::handle);
		registrar.playToServer(SuperGlueRemovalPacket.TYPE, SuperGlueRemovalPacket.STREAM_CODEC,
			SuperGlueRemovalPacket::handle);
		registrar.playToServer(com.simibubi.create.content.kinetics.gauge.GaugeObservedPacket.TYPE,
			com.simibubi.create.content.kinetics.gauge.GaugeObservedPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToClient(GlueEffectPacket.TYPE, GlueEffectPacket.STREAM_CODEC, GlueEffectPacket::handle);
		registrar.playToClient(com.simibubi.create.infrastructure.command.HighlightPacket.TYPE,
			com.simibubi.create.infrastructure.command.HighlightPacket.STREAM_CODEC,
			com.simibubi.create.infrastructure.command.HighlightPacket::handle);
		registrar.playToClient(ServerDebugInfoPacket.TYPE, ServerDebugInfoPacket.STREAM_CODEC,
			ServerDebugInfoPacket::handle);
		registrar.playToServer(LinkedControllerInputPacket.TYPE, LinkedControllerInputPacket.STREAM_CODEC,
			LinkedControllerPacketBase::handle);
		registrar.playToServer(LinkedControllerBindPacket.TYPE, LinkedControllerBindPacket.STREAM_CODEC,
			LinkedControllerPacketBase::handle);
		registrar.playToServer(LinkedControllerStopLecternPacket.TYPE, LinkedControllerStopLecternPacket.STREAM_CODEC,
			LinkedControllerPacketBase::handle);
		registrar.playToServer(DisplayLinkConfigurationPacket.TYPE, DisplayLinkConfigurationPacket.STREAM_CODEC,
			DisplayLinkConfigurationPacket::handle);
		registrar.playToServer(StationEditPacket.TYPE, StationEditPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(TrainEditPacket.Serverbound.TYPE, TrainEditPacket.Serverbound.STREAM_CODEC,
			TrainEditPacket.Serverbound::handle);
		registrar.playToClient(TrainEditPacket.TrainEditReturnPacket.TYPE,
			TrainEditPacket.TrainEditReturnPacket.STREAM_CODEC, TrainEditPacket.TrainEditReturnPacket::handle);
		registrar.playToServer(ScheduleEditPacket.TYPE, ScheduleEditPacket.STREAM_CODEC, ScheduleEditPacket::handle);
		registrar.playToServer(ConfigureThresholdSwitchPacket.TYPE, ConfigureThresholdSwitchPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(EjectorPlacementPacket.TYPE, EjectorPlacementPacket.STREAM_CODEC,
			EjectorPlacementPacket::handle);
		registrar.playToClient(EjectorPlacementPacket.ClientBoundRequest.TYPE,
			EjectorPlacementPacket.ClientBoundRequest.STREAM_CODEC, EjectorPlacementPacket.ClientBoundRequest::handle);
		registrar.playToServer(ConfigureWorldshaperPacket.TYPE, ConfigureWorldshaperPacket.STREAM_CODEC,
			ConfigureWorldshaperPacket::handle);
		registrar.playToServer(LeftClickPacket.TYPE, LeftClickPacket.STREAM_CODEC, LeftClickPacket::handle);
		registrar.playToClient(ZapperBeamPacket.TYPE, ZapperBeamPacket.STREAM_CODEC, ZapperBeamPacket::handle);
		registrar.playToServer(BlueprintAssignCompleteRecipePacket.TYPE, BlueprintAssignCompleteRecipePacket.STREAM_CODEC,
			BlueprintAssignCompleteRecipePacket::handle);
		registrar.playToServer(ToolboxEquipPacket.TYPE, ToolboxEquipPacket.STREAM_CODEC, ToolboxEquipPacket::handle);
		registrar.playToServer(ToolboxDisposeAllPacket.TYPE, ToolboxDisposeAllPacket.STREAM_CODEC,
			ToolboxDisposeAllPacket::handle);
		registrar.playToClient(PersistentDataPacket.TYPE, PersistentDataPacket.STREAM_CODEC,
			PersistentDataPacket::handle);
		registrar.playToServer(ClipboardEditPacket.TYPE, ClipboardEditPacket.STREAM_CODEC,
			ClipboardEditPacket::handle);
		registrar.playToServer(EjectorTriggerPacket.TYPE, EjectorTriggerPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(EjectorElytraPacket.TYPE, EjectorElytraPacket.STREAM_CODEC,
			EjectorElytraPacket::handle);
		registrar.playToServer(CouplingCreationPacket.TYPE, CouplingCreationPacket.STREAM_CODEC,
			CouplingCreationPacket::handle);
		registrar.playToClient(MinecartControllerUpdatePacket.TYPE, MinecartControllerUpdatePacket.STREAM_CODEC,
			MinecartControllerUpdatePacket::handle);
		registrar.playToServer(ElevatorContactEditPacket.TYPE, ElevatorContactEditPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(ElevatorFloorListPacket.RequestFloorList.TYPE,
			ElevatorFloorListPacket.RequestFloorList.STREAM_CODEC, ElevatorFloorListPacket.RequestFloorList::handle);
		registrar.playToServer(ElevatorTargetFloorPacket.TYPE, ElevatorTargetFloorPacket.STREAM_CODEC,
			ElevatorTargetFloorPacket::handle);
		registrar.playToClient(ElevatorFloorListPacket.TYPE, ElevatorFloorListPacket.STREAM_CODEC,
			ElevatorFloorListPacket::handle);
		registrar.playToClient(GantryContraptionUpdatePacket.TYPE, GantryContraptionUpdatePacket.STREAM_CODEC,
			GantryContraptionUpdatePacket::handle);
		registrar.playToClient(ContraptionSeatMappingPacket.TYPE, ContraptionSeatMappingPacket.STREAM_CODEC,
			ContraptionSeatMappingPacket::handle);
		registrar.playToClient(ContraptionDisableActorPacket.TYPE, ContraptionDisableActorPacket.STREAM_CODEC,
			ContraptionDisableActorPacket::handle);
		registrar.playToServer(com.simibubi.create.content.contraptions.actors.trainControls.ControlsInputPacket.TYPE, com.simibubi.create.content.contraptions.actors.trainControls.ControlsInputPacket.STREAM_CODEC,
			com.simibubi.create.content.contraptions.actors.trainControls.ControlsInputPacket::handle);
		registrar.playToClient(com.simibubi.create.content.contraptions.actors.trainControls.ControlsStopControllingPacket.TYPE, com.simibubi.create.content.contraptions.actors.trainControls.ControlsStopControllingPacket.STREAM_CODEC,
			com.simibubi.create.content.contraptions.actors.trainControls.ControlsStopControllingPacket::handle);
		registrar.playToServer(com.simibubi.create.content.trains.TrainHUDUpdatePacket.Serverbound.TYPE, com.simibubi.create.content.trains.TrainHUDUpdatePacket.Serverbound.STREAM_CODEC,
			com.simibubi.create.content.trains.TrainHUDUpdatePacket.Serverbound::handle);
		registrar.playToServer(com.simibubi.create.content.trains.HonkPacket.Serverbound.TYPE, com.simibubi.create.content.trains.HonkPacket.Serverbound.STREAM_CODEC,
			com.simibubi.create.content.trains.HonkPacket.Serverbound::handle);
		registrar.playToClient(com.simibubi.create.content.trains.TrainHUDUpdatePacket.Clientbound.TYPE, com.simibubi.create.content.trains.TrainHUDUpdatePacket.Clientbound.STREAM_CODEC,
			com.simibubi.create.content.trains.TrainHUDUpdatePacket.Clientbound::handle);
		registrar.playToClient(com.simibubi.create.content.trains.HonkPacket.Clientbound.TYPE, com.simibubi.create.content.trains.HonkPacket.Clientbound.STREAM_CODEC,
			com.simibubi.create.content.trains.HonkPacket.Clientbound::handle);
		registrar.playToClient(ContraptionStallPacket.TYPE, ContraptionStallPacket.STREAM_CODEC,
			ContraptionStallPacket::handle);
		registrar.playToClient(MountedStorageSyncPacket.TYPE, MountedStorageSyncPacket.STREAM_CODEC,
			MountedStorageSyncPacket::handle);
		registrar.playToServer(ContraptionInteractionPacket.TYPE, ContraptionInteractionPacket.STREAM_CODEC,
			ContraptionInteractionPacket::handle);
		registrar.playToClient(ContraptionColliderLockPacket.TYPE, ContraptionColliderLockPacket.STREAM_CODEC,
			ContraptionColliderLockPacket::handle);
		registrar.playToServer(ContraptionColliderLockPacket.ContraptionColliderLockPacketRequest.TYPE,
			ContraptionColliderLockPacket.ContraptionColliderLockPacketRequest.STREAM_CODEC,
			ContraptionColliderLockPacket.ContraptionColliderLockPacketRequest::handle);
		registrar.playToServer(ClientMotionPacket.TYPE, ClientMotionPacket.STREAM_CODEC,
			ClientMotionPacket::handle);
		registrar.playToClient(LimbSwingUpdatePacket.TYPE, LimbSwingUpdatePacket.STREAM_CODEC,
			LimbSwingUpdatePacket::handle);
		registrar.playToClient(ContraptionDisassemblyPacket.TYPE, ContraptionDisassemblyPacket.STREAM_CODEC,
			ContraptionDisassemblyPacket::handle);
		registrar.playToClient(ContraptionBlockChangedPacket.TYPE, ContraptionBlockChangedPacket.STREAM_CODEC,
			ContraptionBlockChangedPacket::handle);
		registrar.playToClient(PotatoCannonPacket.TYPE, PotatoCannonPacket.STREAM_CODEC, PotatoCannonPacket::handle);
		registrar.playToClient(com.simibubi.create.content.logistics.tableCloth.ShopUpdatePacket.TYPE,
			com.simibubi.create.content.logistics.tableCloth.ShopUpdatePacket.STREAM_CODEC,
			com.simibubi.create.foundation.networking.BlockEntityDataPacket::handle);
		registrar.playToClient(com.simibubi.create.content.logistics.tableCloth.TableClothRemovedPacket.TYPE,
			com.simibubi.create.content.logistics.tableCloth.TableClothRemovedPacket.STREAM_CODEC,
			com.simibubi.create.foundation.networking.BlockEntityDataPacket::handle);
		registrar.playToClient(SymmetryEffectPacket.TYPE, SymmetryEffectPacket.STREAM_CODEC, SymmetryEffectPacket::handle);
		registrar.playToServer(ConfigureSymmetryWandPacket.TYPE, ConfigureSymmetryWandPacket.STREAM_CODEC, ConfigureSymmetryWandPacket::handle);
		registrar.playToServer(LogisticalStockRequestPacket.TYPE, LogisticalStockRequestPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(PackageOrderRequestPacket.TYPE, PackageOrderRequestPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(StockKeeperCategoryEditPacket.TYPE, StockKeeperCategoryEditPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(StockKeeperCategoryHidingPacket.TYPE, StockKeeperCategoryHidingPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(StockKeeperCategoryRefundPacket.TYPE, StockKeeperCategoryRefundPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToServer(StockKeeperLockPacket.TYPE, StockKeeperLockPacket.STREAM_CODEC,
			BlockEntityConfigurationPacket::handle);
		registrar.playToClient(LogisticalStockResponsePacket.TYPE, LogisticalStockResponsePacket.STREAM_CODEC,
			LogisticalStockResponsePacket::handle);
		registrar.playToClient(WiFiEffectPacket.TYPE, WiFiEffectPacket.STREAM_CODEC, WiFiEffectPacket::handle);
		registrar.playToServer(SchematicSyncPacket.TYPE, SchematicSyncPacket.STREAM_CODEC, SchematicSyncPacket::handle);
		registrar.playToServer(InstantSchematicPacket.TYPE, InstantSchematicPacket.STREAM_CODEC, InstantSchematicPacket::handle);
		registrar.playToServer(SchematicUploadPacket.TYPE, SchematicUploadPacket.STREAM_CODEC, SchematicUploadPacket::handle);
		registrar.playToServer(SchematicPlacePacket.TYPE, SchematicPlacePacket.STREAM_CODEC, SchematicPlacePacket::handle);
		registrar.playToServer(RadialWrenchMenuSubmitPacket.TYPE, RadialWrenchMenuSubmitPacket.STREAM_CODEC,
			RadialWrenchMenuSubmitPacket::handle);
		registrar.playToServer(ConfigureSchematicannonPacket.TYPE, ConfigureSchematicannonPacket.STREAM_CODEC, ConfigureSchematicannonPacket::handle);
		registrar.playToClient(SoulPulseEffectPacket.TYPE, SoulPulseEffectPacket.STREAM_CODEC, SoulPulseEffectPacket::handle);
	}

}
