package com.simibubi.create;

import com.simibubi.create.content.kinetics.chainConveyor.ServerChainConveyorHandler;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileTypes;
import com.simibubi.create.content.schematics.ServerSchematicLoader;
import com.simibubi.create.api.stress.BlockStressValues;
import java.util.Random;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.api.registry.CreateDataMaps;
import com.simibubi.create.compat.catnip.CatnipArgumentTypes;
import com.simibubi.create.content.contraptions.ContraptionHandler;
import com.simibubi.create.content.decoration.MetalDecorationBlocks;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.CopperPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.VanillaPaletteBlocks;
import com.simibubi.create.content.decoration.palettes.WindowPaletteBlocks;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import com.simibubi.create.content.equipment.wrench.WrenchEventHandler;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.fluids.tank.BoilerHeaters;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.TorquePropagator;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.crank.ValveHandleBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.drill.CobbleGenOptimisation;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.logistics.item.filter.attribute.AllItemAttributeTypes;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler;
import com.simibubi.create.foundation.networking.AllPackets;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.recipe.RecipeFinder;
import com.simibubi.create.foundation.recipe.trie.RecipeTrieFinder;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.worldgen.AllFeatures;
import com.simibubi.create.infrastructure.worldgen.AllPlacementModifiers;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.compat.curios.Curios;
import com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.logistics.crate.CreativeCrateBlockEntity;
import com.simibubi.create.content.logistics.chute.SmartChuteBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.GlobalLogisticsManager;
import com.simibubi.create.content.logistics.packagePort.AllPackagePortTargetTypes;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.content.trains.station.StationBlockEntity;
@Mod(Create.ID)
public class Create {

	public static final String ID = "create";
	public static final String NAME = "Create Reforged";
	public static final Logger LOGGER = LogUtils.getLogger();
	public static final Random RANDOM = new Random();

	private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID);

	public static final TorquePropagator TORQUE_PROPAGATOR = new TorquePropagator();
	public static final RedstoneLinkNetworkHandler REDSTONE_LINK_NETWORK_HANDLER = new RedstoneLinkNetworkHandler();
	public static final com.simibubi.create.content.trains.GlobalRailwayManager RAILWAYS =
		new com.simibubi.create.content.trains.GlobalRailwayManager();
	public static final GlobalLogisticsManager LOGISTICS = new GlobalLogisticsManager();

	public static final ServerSchematicLoader SCHEMATIC_RECEIVER = new ServerSchematicLoader();

	public Create(IEventBus modEventBus, ModContainer modContainer) {
		AllBlocks.register(modEventBus);
		AllItems.register(modEventBus);
		AllFluids.register(modEventBus);
		NeoForgeMod.enableMilkFluid();
		AllPaletteBlocks.init();
		SlidingDoorBlocks.init();
		MetalDecorationBlocks.init();
		CopperPaletteBlocks.init();
		WindowPaletteBlocks.init();
		VanillaPaletteBlocks.init();
		AllBlockEntityTypes.register(modEventBus);
		AllCreativeModeTabs.register(modEventBus);
		AllRecipeTypes.register(modEventBus);
		AllAdvancements.register(modEventBus);
		AllDataComponents.register(modEventBus);
		AllMenuTypes.register();
		AllEntityTypes.register();
		REGISTRATE.registerEventListeners(modEventBus);
		AllContraptionTypes.register(modEventBus);
		AllPotatoProjectileTypes.register(modEventBus);
		AllDisplaySources.register(modEventBus);
		AllMapDecorationTypes.register(modEventBus);
		AllDisplayTargets.register(modEventBus);
		AllEntityDataSerializers.register(modEventBus);
		AllAttachmentTypes.register(modEventBus);
		AllStructureProcessorTypes.register(modEventBus);
		AllMountedStorageTypes.register(modEventBus);
		AllItemAttributeTypes.register(modEventBus);
		AllParticleTypes.register(modEventBus);
		AllSoundEvents.register(modEventBus);
		AllPackagePortTargetTypes.register(modEventBus);
		modEventBus.addListener(FrogportBlockEntity::registerCapabilities);
		modEventBus.addListener(PostboxBlockEntity::registerCapabilities);
		CatnipArgumentTypes.register(modEventBus);
		AllFeatures.register(modEventBus);
		AllPlacementModifiers.register(modEventBus);

		modEventBus.addListener(MillstoneBlockEntity::registerCapabilities);
		modEventBus.addListener(SawBlockEntity::registerCapabilities);
		modEventBus.addListener(CrushingWheelControllerBlockEntity::registerCapabilities);
		modEventBus.addListener(PortableItemInterfaceBlockEntity::registerCapabilities);
		modEventBus.addListener(PortableFluidInterfaceBlockEntity::registerCapabilities);
		modEventBus.addListener(CreateDataMaps::register);
		modEventBus.addListener(DepotBlockEntity::registerCapabilities);
		modEventBus.addListener(StationBlockEntity::registerCapabilities);
		modEventBus.addListener(EjectorBlockEntity::registerCapabilities);
		modEventBus.addListener(BeltTunnelBlockEntity::registerCapabilities);
		modEventBus.addListener(BrassTunnelBlockEntity::registerCapabilities);
		Curios.initIfLoaded(modEventBus);
		modEventBus.addListener(BasinBlockEntity::registerCapabilities);
		modEventBus.addListener(SpoutBlockEntity::registerCapabilities);
		modEventBus.addListener(ItemDrainBlockEntity::registerCapabilities);
		modEventBus.addListener(FluidTankBlockEntity::registerCapabilities);
		modEventBus.addListener(HosePulleyBlockEntity::registerCapabilities);
		modEventBus.addListener(ChuteBlockEntity::registerCapabilities);
		modEventBus.addListener(ItemVaultBlockEntity::registerCapabilities);
		modEventBus.addListener(DeployerBlockEntity::registerCapabilities);
		modEventBus.addListener(BeltBlockEntity::registerCapabilities);
		modEventBus.addListener(MechanicalCrafterBlockEntity::registerCapabilities);
		modEventBus.addListener(CreativeFluidTankBlockEntity::registerCapabilities);
		modEventBus.addListener(CreativeCrateBlockEntity::registerCapabilities);
		modEventBus.addListener(SmartChuteBlockEntity::registerCapabilities);
		modEventBus.addListener(AllPackets::register);
		modEventBus.addListener(CreateBuiltInRegistries::register);
		AllFanProcessingTypes.REGISTER.register(modEventBus);
		modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
			BoilerHeaters.registerDefaults();
			BlockStressValues.registerDefaults();
			AllDisplaySources.registerDefaults();
			AllDisplayTargets.registerDefaults();
			AllArmInteractionPointTypes.init();
			AllBlockSpoutingBehaviours.registerDefaults();
			AllContraptionMovementSettings.registerDefaults();
			AllMovementBehaviours.registerDefaults();
			AllMountedDispenseItemBehaviors.registerDefaults();
			AllInteractionBehaviours.registerDefaults();
			AllMountedStorageTypes.registerDefaults();
			AllFluids.registerFluidInteractions();
			AllFluids.registerDispenseBehaviours();
			AllOpenPipeEffectHandlers.registerDefaults();
			AllSchematicStateFilters.registerDefaults();
		}));

		modContainer.registerConfig(ModConfig.Type.COMMON, AllConfigs.COMMON_SPEC);
		modContainer.registerConfig(ModConfig.Type.SERVER, AllConfigs.SPEC);

		NeoForge.EVENT_BUS.addListener(Create::onLoadWorld);
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> ServerSpeedProvider.serverTick());
		NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> ServerChainConveyorHandler.tick());
		NeoForge.EVENT_BUS.addListener(Create::onUnloadWorld);
		NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> {
			if (!event.getLevel().isClientSide())
				ContraptionHandler.tick(event.getLevel());
		});
		NeoForge.EVENT_BUS.addListener((EntityJoinLevelEvent event) -> ContraptionHandler
			.addSpawnedContraptionsToCollisionList(event.getEntity(), event.getLevel()));
		NeoForge.EVENT_BUS.addListener(ValueSettingsInputHandler::onBlockActivated);
		NeoForge.EVENT_BUS.addListener(EventPriority.LOW, ValveHandleBlock::onBlockActivated);
		NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> BeltHelper.clearUprightCache());
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, WrenchEventHandler::useOwnWrenchLogicForCreateBlocks);
		NeoForge.EVENT_BUS.addListener(ManualApplicationRecipe::manualApplicationRecipesApplyInWorld);
		NeoForge.EVENT_BUS.addListener(Create::onDatapackSync);
		NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> clearRecipeCaches());
	}

	public static CreateRegistrate registrate() {
		return REGISTRATE;
	}

	private static void clearRecipeCaches() {
		RecipeFinder.invalidate();
		RecipeTrieFinder.invalidate();
	}

	private static void onDatapackSync(OnDatapackSyncEvent event) {
		if (event.getPlayer() == null)
			clearRecipeCaches();
		event.sendRecipes(AllRecipeTypes.ITEM_APPLICATION.getType(), AllRecipeTypes.DEPLOYING.getType(),
			AllRecipeTypes.SEQUENCED_ASSEMBLY.getType(), AllRecipeTypes.PRESSING.getType(),
			AllRecipeTypes.MILLING.getType(), AllRecipeTypes.SPLASHING.getType(), AllRecipeTypes.HAUNTING.getType(),
			AllRecipeTypes.FILLING.getType(), AllRecipeTypes.EMPTYING.getType(), AllRecipeTypes.CRUSHING.getType(),
			AllRecipeTypes.MIXING.getType(), AllRecipeTypes.COMPACTING.getType(),
			AllRecipeTypes.SANDPAPER_POLISHING.getType(), AllRecipeTypes.CUTTING.getType(),
			AllRecipeTypes.MECHANICAL_CRAFTING.getType());
		if (net.neoforged.fml.ModList.get()
			.isLoaded("jei"))
			event.sendRecipes(net.minecraft.world.item.crafting.RecipeType.SMELTING,
				net.minecraft.world.item.crafting.RecipeType.BLASTING,
				net.minecraft.world.item.crafting.RecipeType.SMOKING,
				net.minecraft.world.item.crafting.RecipeType.STONECUTTING,
				net.minecraft.world.item.crafting.RecipeType.CRAFTING);
	}

	private static void onLoadWorld(LevelEvent.Load event) {
		TORQUE_PROPAGATOR.onLoadWorld(event.getLevel());
		REDSTONE_LINK_NETWORK_HANDLER.onLoadWorld(event.getLevel());
	}

	private static void onUnloadWorld(LevelEvent.Unload event) {
		TORQUE_PROPAGATOR.onUnloadWorld(event.getLevel());
		REDSTONE_LINK_NETWORK_HANDLER.onUnloadWorld(event.getLevel());
		CobbleGenOptimisation.invalidateWorld(event.getLevel());
	}

	public static Identifier asResource(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

}
