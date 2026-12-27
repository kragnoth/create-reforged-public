package com.simibubi.create;

import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import net.createmod.ponder.api.client.PonderIndex;
import com.simibubi.create.content.equipment.toolbox.ToolboxRenderer;
import com.simibubi.create.content.equipment.bell.SoulBaseParticle;
import com.simibubi.create.content.equipment.bell.SoulParticle;
import com.simibubi.create.foundation.particle.AirParticle;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkClient;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.simibubi.create.content.contraptions.ContraptionHandler;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsRenderer;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.simibubi.create.content.contraptions.actors.roller.RollerRenderer;
import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import com.simibubi.create.content.contraptions.chassis.ChassisRangeDisplay;
import com.simibubi.create.content.contraptions.chassis.StickerRenderer;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyRenderer;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonRenderer;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import com.simibubi.create.content.contraptions.render.actor.AllMovementRenders;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.decoration.girder.GirderWrenchBehavior;
import com.simibubi.create.content.decoration.placard.PlacardRenderer;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import com.simibubi.create.content.fluids.drain.ItemDrainRenderer;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyRenderer;
import com.simibubi.create.content.fluids.particle.FluidStackParticle;
import com.simibubi.create.content.fluids.pipes.TransparentStraightPipeRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;
import com.simibubi.create.content.fluids.pump.PumpRenderer;
import com.simibubi.create.content.fluids.spout.SpoutRenderer;
import com.simibubi.create.content.fluids.potion.PotionFluidTint;
import com.simibubi.create.content.fluids.tank.FluidTankRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticle;
import com.simibubi.create.content.kinetics.belt.BeltRenderer;
import com.simibubi.create.content.kinetics.belt.item.BeltConnectorHandler;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.simibubi.create.content.kinetics.crank.HandCrankRenderer;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.content.kinetics.drill.DrillRenderer;
import com.simibubi.create.content.kinetics.fan.AirFlowParticle;
import com.simibubi.create.content.kinetics.fan.EncasedFanRenderer;
import com.simibubi.create.content.kinetics.gauge.GaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.GaugeRenderer;
import com.simibubi.create.content.kinetics.gearbox.GearboxRenderer;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointHandler;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import com.simibubi.create.content.kinetics.millstone.MillstoneRenderer;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerRenderer;
import com.simibubi.create.content.kinetics.motor.CreativeMotorRenderer;
import com.simibubi.create.content.kinetics.press.MechanicalPressRenderer;
import com.simibubi.create.content.kinetics.saw.SawRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftRenderer;
import com.simibubi.create.content.kinetics.speedController.SpeedControllerRenderer;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlockEntity;
import com.simibubi.create.content.kinetics.steamEngine.SteamEngineRenderer;
import com.simibubi.create.content.kinetics.steamEngine.SteamJetParticle;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.waterwheel.LargeWaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.content.logistics.chute.ChuteRenderer;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.content.logistics.depot.EjectorRenderer;
import com.simibubi.create.content.logistics.funnel.FunnelRenderer;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelRenderer;
import com.simibubi.create.content.processing.basin.BasinRenderer;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe.SequencedAssembly;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverRenderer;
import com.simibubi.create.content.redstone.diodes.BrassDiodeRenderer;
import com.simibubi.create.content.redstone.link.RedstoneLinkRenderer;
import com.simibubi.create.content.redstone.link.controller.LecternControllerRenderer;
import com.simibubi.create.content.schematics.cannon.SchematicannonRenderer;
import com.simibubi.create.content.schematics.client.ClientSchematicLoader;
import com.simibubi.create.content.schematics.client.SchematicAndQuillHandler;
import com.simibubi.create.content.schematics.client.SchematicHandler;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.foundation.lib.lang.FontHelper;
import com.simibubi.create.foundation.blockEntity.behaviour.edgeInteraction.EdgeInteractionRenderer;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SpriteShifter;
import com.simibubi.create.foundation.model.TiledBlock;
import com.simibubi.create.foundation.model.TiledBlockStateModel;
import com.simibubi.create.foundation.placement.PlacementClient;
import com.simibubi.create.foundation.recipe.CreateRecipeAccess;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;
import com.simibubi.create.infrastructure.config.CClient;
import com.simibubi.create.infrastructure.gui.CreateConfigScreen;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import com.simibubi.create.content.contraptions.render.actor.AllMovementRenders;
import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonRenderer;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyRenderer;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorRenderer;
import com.simibubi.create.content.redstone.link.RedstoneLinkRenderer;
import com.simibubi.create.content.redstone.link.controller.LecternControllerRenderer;
import com.simibubi.create.content.redstone.analogLever.AnalogLeverRenderer;
import com.simibubi.create.content.redstone.diodes.BrassDiodeRenderer;
import com.simibubi.create.content.logistics.depot.EjectorRenderer;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelRenderer;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterRenderer;
import com.simibubi.create.content.contraptions.chassis.StickerRenderer;
import com.simibubi.create.content.contraptions.actors.contraptionControls.ContraptionControlsRenderer;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceRenderer;
import com.simibubi.create.content.contraptions.actors.roller.RollerRenderer;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.contraptions.elevator.ElevatorPulleyRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.simibubi.create.content.decoration.placard.PlacardRenderer;
import com.simibubi.create.content.equipment.bell.BellRenderer;
import com.simibubi.create.content.redstone.deskBell.DeskBellRenderer;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterRenderer;
import com.simibubi.create.content.kinetics.clock.CuckooClockRenderer;
import com.simibubi.create.content.kinetics.flywheel.FlywheelRenderer;
import com.simibubi.create.content.decoration.steamWhistle.WhistleRenderer;
import com.simibubi.create.content.trains.display.FlapDisplayRenderer;
import com.simibubi.create.content.redstone.displayLink.LinkBulbRenderer;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeRenderer;
import com.simibubi.create.content.logistics.chute.SmartChuteRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxRenderer;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelRenderer;
import com.simibubi.create.content.trains.observer.TrackObserverRenderer;
import com.simibubi.create.content.trains.signal.SignalRenderer;
@Mod(value = Create.ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class CreateClient {

	public static final SuperGlueSelectionHandler GLUE_HANDLER = new SuperGlueSelectionHandler();

	public static final ClientSchematicLoader SCHEMATIC_SENDER = new ClientSchematicLoader();
	public static final SchematicHandler SCHEMATIC_HANDLER = new SchematicHandler();
	public static final SchematicAndQuillHandler SCHEMATIC_AND_QUILL_HANDLER = new SchematicAndQuillHandler();

	public static final CasingConnectivity CASING_CONNECTIVITY = new CasingConnectivity();
	public static final com.simibubi.create.content.trains.GlobalRailwayManager RAILWAYS =
		new com.simibubi.create.content.trains.GlobalRailwayManager();

	public CreateClient(ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.CLIENT, CClient.SPEC);
		modContainer.registerExtensionPoint(IConfigScreenFactory.class, CreateConfigScreen::create);
		AllPartialModels.init();
		PonderIndex.addPlugin(new CreatePonderPlugin());
		ValueSettingsInputHandler.clientHooks = ValueSettingsClient.INSTANCE;
	}

	@SubscribeEvent
	static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			AllVisuals.register();
			AllMovementRenders.registerDefaults();
			com.simibubi.create.content.contraptions.render.actor.AllActorVisuals.registerDefaults();
			for (Item item : BuiltInRegistries.ITEM) {
				if (Create.ID.equals(BuiltInRegistries.ITEM.getKey(item)
					.getNamespace()) && TooltipModifier.REGISTRY.get(item) == null)
					TooltipModifier.REGISTRY.register(item,
						new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
							.andThen(TooltipModifier.mapNull(KineticStats.create(item))));
			}
		});
	}

	@SubscribeEvent
	static void registerFluidModels(RegisterFluidModelsEvent event) {
		for (AllFluids.Placeable fluid : new AllFluids.Placeable[] { AllFluids.HONEY, AllFluids.CHOCOLATE })
			event.register(new FluidModel.Unbaked(new Material(Create.asResource("fluid/" + fluid.name + "_still")),
				new Material(Create.asResource("fluid/" + fluid.name + "_flow")), null, null), fluid.source,
				fluid.flowing);
		for (AllFluids.Virtual fluid : new AllFluids.Virtual[] { AllFluids.POTION, AllFluids.TEA })
			event.register(new FluidModel.Unbaked(new Material(Create.asResource("fluid/" + fluid.name + "_still")),
				new Material(Create.asResource("fluid/" + fluid.name + "_flow")), null,
				fluid == AllFluids.POTION ? new PotionFluidTint() : null), fluid.source, fluid.flowing);
	}

	@SubscribeEvent
	static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(AllParticleTypes.ROTATION_INDICATOR.get(), RotationIndicatorParticle.Factory::new);
		event.registerSpriteSet(AllParticleTypes.AIR_FLOW.get(), AirFlowParticle.Factory::new);
		event.registerSpriteSet(AllParticleTypes.STEAM_JET.get(), SteamJetParticle.Factory::new);
		event.registerSpriteSet(AllParticleTypes.AIR.get(), AirParticle.Factory::new);
		event.registerSpecial(AllParticleTypes.FLUID_PARTICLE.get(), new FluidStackParticle.Factory());
		event.registerSpecial(AllParticleTypes.BASIN_FLUID.get(), new FluidStackParticle.BasinFactory());
		event.registerSpecial(AllParticleTypes.FLUID_DRIP.get(), new FluidStackParticle.Factory());
		event.registerSpriteSet(AllParticleTypes.SOUL.get(), s -> new SoulParticle.Factory(s, false, false));
		event.registerSpriteSet(AllParticleTypes.SOUL_BASE.get(), SoulBaseParticle.Factory::new);
		event.registerSpriteSet(AllParticleTypes.SOUL_PERIMETER.get(), s -> new SoulParticle.Factory(s, true, false));
		event.registerSpriteSet(AllParticleTypes.SOUL_EXPANDING_PERIMETER.get(), s -> new SoulParticle.Factory(s, true, true));
	}

	@SubscribeEvent
	static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.CROSSHAIR, Create.asResource("goggle_info"),
			GoggleOverlayRenderer::renderOverlay);
		event.registerAbove(VanillaGuiLayers.CROSSHAIR, Create.asResource("placement_indicator"),
			PlacementClient::renderIndicator);
		event.registerAbove(VanillaGuiLayers.CROSSHAIR, Create.asResource("value_settings"),
			ValueSettingsClient.INSTANCE::render);
	}

	@SubscribeEvent
	static void registerReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(Create.asResource("sound_scapes"),
			(ResourceManagerReloadListener) manager -> SoundScapes.invalidateAll());
	}

	@SubscribeEvent
	static void onClientTickPre(ClientTickEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.player != null)
			AirCurrent.Client.tickClientPlayerSounds();
	}

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		GirderWrenchBehavior.tick();
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.player != null) {
			SoundScapes.tick();
			if (!mc.isPaused())
				ContraptionHandler.tick(mc.level);
			GLUE_HANDLER.tick();
			ChassisRangeDisplay.tick();
		}
		AnimationTickHolder.tick(Minecraft.getInstance());
		ServerSpeedProvider.clientTick();
		Outliner.getInstance().tickOutlines();
		PlacementClient.tick();
		ArmInteractionPointHandler.tick();
		ClickToLinkClient.clientTick();
		BeltConnectorHandler.tick();
		ValueSettingsClient.INSTANCE.tick();
		ScrollValueRenderer.tick();
		if (mc.level != null && mc.player != null)
			EdgeInteractionRenderer.tick();
		FilteringRenderer.tick();
	}

	@SubscribeEvent
	static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
		AnimationTickHolder.reset();
		PlayerSkyhookRenderer.updatePlayerList(List.of());
	}

	@SubscribeEvent
	static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
		PlacementClient.submitGhost(event);
		Outliner.getInstance().submit(event);
		ScrollValueRenderer.submit(event);
		FilteringRenderer.submit(event);
	}

	@SubscribeEvent
	static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null)
			return;
		KeyMapping key = event.getKeyMapping();
		if (key == mc.options.keyUse || key == mc.options.keyAttack) {
			if (GLUE_HANDLER.onMouseInput(key == mc.options.keyAttack))
				event.setCanceled(true);
		}
	}

	@SubscribeEvent
	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SIMPLE_KINETIC.get(), SimpleKineticBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MOTOR.get(), CreativeMotorRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_ARM.get(), ArmRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.BACKTANK.get(), BacktankRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ENCASED_SHAFT.get(), EncasedShaftRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ADJUSTABLE_CHAIN_GEARSHIFT.get(), EncasedShaftRenderer::new);
		event.<SimpleKineticBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.ENCASED_COGWHEEL.get(), EncasedCogRenderer::small);
		event.<SimpleKineticBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.ENCASED_LARGE_COGWHEEL.get(), EncasedCogRenderer::large);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MILLSTONE.get(), MillstoneRenderer::new);
		event.<CrushingWheelBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.CRUSHING_WHEEL.get(), KineticBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ENCASED_FAN.get(), EncasedFanRenderer::new);
		event.<GaugeBlockEntity, KineticRenderState>registerBlockEntityRenderer(AllBlockEntityTypes.SPEEDOMETER.get(),
			GaugeRenderer::speed);
		event.<GaugeBlockEntity, KineticRenderState>registerBlockEntityRenderer(AllBlockEntityTypes.STRESSOMETER.get(),
			GaugeRenderer::stress);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.GEARBOX.get(), GearboxRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.GEARSHIFT.get(), SplitShaftRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CLUTCH.get(), SplitShaftRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.BELT.get(), BeltRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.BASIN.get(), BasinRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.REDSTONE_LINK.get(), RedstoneLinkRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FrogportRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PACKAGE_POSTBOX.get(), PostboxRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TOOLBOX.get(), ToolboxRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ANALOG_LEVER.get(), AnalogLeverRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PULSE_EXTENDER.get(), BrassDiodeRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PULSE_REPEATER.get(), BrassDiodeRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PULSE_TIMER.get(), BrassDiodeRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.LECTERN_CONTROLLER.get(), LecternControllerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.DEPOT.get(), DepotRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.WEIGHTED_EJECTOR.get(), EjectorRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TRACK_SIGNAL.get(), SignalRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TRACK_OBSERVER.get(), TrackObserverRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SMART_OBSERVER.get(), SmartBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.THRESHOLD_SWITCH.get(), SmartBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FACTORY_PANEL.get(), FactoryPanelRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_PRESS.get(), MechanicalPressRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.DEPLOYER.get(), DeployerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SAW.get(), SawRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_MIXER.get(), MechanicalMixerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.HEATER.get(), BlazeBurnerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SPOUT.get(), SpoutRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SLIDING_DOOR.get(), SlidingDoorRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ITEM_DRAIN.get(), ItemDrainRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.GLASS_FLUID_PIPE.get(),
			TransparentStraightPipeRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_PUMP.get(), PumpRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CHAIN_CONVEYOR.get(), ChainConveyorRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.HOSE_PULLEY.get(), HosePulleyRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FLUID_VALVE.get(), FluidValveRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SMART_FLUID_PIPE.get(), SmartBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FLUID_TANK.get(), FluidTankRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FUNNEL.get(), FunnelRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ANDESITE_TUNNEL.get(), BeltTunnelRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.BRASS_TUNNEL.get(), BeltTunnelRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CHUTE.get(), ChuteRenderer::new);
		event.<WaterWheelBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.WATER_WHEEL.get(), WaterWheelRenderer::standard);
		event.<LargeWaterWheelBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.LARGE_WATER_WHEEL.get(), WaterWheelRenderer::large);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.STEAM_ENGINE.get(), SteamEngineRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.DRILL.get(), DrillRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.HARVESTER.get(), HarvesterRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.STICKER.get(), StickerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CONTRAPTION_CONTROLS.get(), ContraptionControlsRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.GANTRY_SHAFT.get(), KineticBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.GANTRY_PINION.get(), GantryCarriageRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_ROLLER.get(), RollerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PORTABLE_STORAGE_INTERFACE.get(), PortableStorageInterfaceRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PORTABLE_FLUID_INTERFACE.get(), PortableStorageInterfaceRenderer::new);

		event.registerBlockEntityRenderer(AllBlockEntityTypes.HAND_CRANK.get(), HandCrankRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(), SpeedControllerRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), SplitShaftRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.VALVE_HANDLE.get(), HandCrankRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_BEARING.get(), BearingRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.WINDMILL_BEARING.get(), BearingRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CLOCKWORK_BEARING.get(), BearingRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_PISTON.get(), MechanicalPistonRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ROPE_PULLEY.get(), PulleyRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ELEVATOR_PULLEY.get(), ElevatorPulleyRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PLACARD.get(), PlacardRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SCHEMATICANNON.get(), SchematicannonRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.DESK_BELL.get(), DeskBellRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.HAUNTED_BELL.get(), ctx -> new BellRenderer<>(AllPartialModels.HAUNTED_BELL));
		event.registerBlockEntityRenderer(AllBlockEntityTypes.PECULIAR_BELL.get(), ctx -> new BellRenderer<>(AllPartialModels.PECULIAR_BELL));
		event.registerBlockEntityRenderer(AllBlockEntityTypes.MECHANICAL_CRAFTER.get(), MechanicalCrafterRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CUCKOO_CLOCK.get(), CuckooClockRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FLYWHEEL.get(), FlywheelRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.STEAM_WHISTLE.get(), WhistleRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TURNTABLE.get(), KineticBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CREATIVE_FLUID_TANK.get(), FluidTankRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.DISPLAY_LINK.get(), LinkBulbRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.FLAP_DISPLAY.get(), FlapDisplayRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.NIXIE_TUBE.get(), NixieTubeRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.CREATIVE_CRATE.get(), SmartBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.ITEM_HATCH.get(), SmartBlockEntityRenderer::new);
		event.registerBlockEntityRenderer(AllBlockEntityTypes.SMART_CHUTE.get(), SmartChuteRenderer::new);
		event.<PoweredShaftBlockEntity, KineticRenderState>registerBlockEntityRenderer(
			AllBlockEntityTypes.POWERED_SHAFT.get(), KineticBlockEntityRenderer::new);
	}

	@SubscribeEvent
	static void onRecipesReceived(RecipesReceivedEvent event) {
		CreateRecipeAccess.setClientRecipes(event.getRecipeMap());
	}

	@SubscribeEvent
	static void onTooltip(ItemTooltipEvent event) {
		if (!CClient.enableTooltips())
			return;
		if (event.getEntity() == null)
			return;

		TooltipModifier modifier = TooltipModifier.REGISTRY.get(event.getItemStack()
			.getItem());
		if (modifier != null && modifier != TooltipModifier.EMPTY)
			modifier.modify(event);

		SequencedAssembly assembly = event.getItemStack()
			.get(AllDataComponents.SEQUENCED_ASSEMBLY.get());
		if (assembly == null)
			return;
		RecipeHolder<?> holder = CreateRecipeAccess.clientByKey(assembly.id());
		if (holder != null && holder.value() instanceof SequencedAssemblyRecipe recipe)
			recipe.appendTooltip(event.getItemStack(), event.getToolTip());
	}

	@SubscribeEvent
	static void wrapTiledModels(ModelEvent.ModifyBakingResult event) {
		Map<BlockState, BlockStateModel> models = event.getBakingResult()
			.blockStateModels();
		for (BlockState state : new ArrayList<>(models.keySet())) {
			BlockStateModel model = models.get(state);
			if (state.getBlock() instanceof TiledBlock && !(model instanceof TiledBlockStateModel))
				models.put(state, new TiledBlockStateModel(model));
		}
	}

	@SubscribeEvent
	static void wrapConnectedTextureModels(ModelEvent.ModifyBakingResult event) {
		AllCTBehaviours.wrapModels(event.getBakingResult()
			.blockStateModels());
	}

	@SubscribeEvent
	static void onModelsBaked(ModelEvent.BakingCompleted event) {
		CachedBuffers.invalidate();
		SpriteShifter.invalidateAll();
		CTSpriteShifter.invalidateAll();
	}

	@SubscribeEvent
	static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
		AllPartialModels.register(event);
	}

}
