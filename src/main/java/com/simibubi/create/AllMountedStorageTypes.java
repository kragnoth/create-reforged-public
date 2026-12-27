package com.simibubi.create;

import com.simibubi.create.content.equipment.toolbox.ToolboxMountedStorageType;
import com.simibubi.create.content.logistics.crate.CreativeCrateMountedStorageType;
import java.util.function.Supplier;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.chest.ChestMountedStorageType;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorageType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.impl.contraption.storage.FallbackMountedStorageType;

import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.simibubi.create.content.logistics.vault.ItemVaultMountedStorageType;
import com.simibubi.create.content.logistics.depot.storage.DepotMountedStorageType;
import com.simibubi.create.content.fluids.tank.storage.FluidTankMountedStorageType;
import com.simibubi.create.content.fluids.tank.storage.creative.CreativeFluidTankMountedStorageType;
import com.simibubi.create.content.contraptions.behaviour.dispenser.storage.DispenserMountedStorageType;
import net.minecraft.world.level.block.Blocks;
public class AllMountedStorageTypes {
	public static final DeferredRegister<MountedItemStorageType<?>> ITEM_REGISTER =
		DeferredRegister.create(CreateRegistries.MOUNTED_ITEM_STORAGE_TYPE, Create.ID);
	public static final DeferredRegister<MountedFluidStorageType<?>> FLUID_REGISTER =
		DeferredRegister.create(CreateRegistries.MOUNTED_FLUID_STORAGE_TYPE, Create.ID);

	public static final DeferredHolder<MountedItemStorageType<?>, FallbackMountedStorageType> FALLBACK =
		simpleItem("fallback", FallbackMountedStorageType::new);

	public static final DeferredHolder<MountedItemStorageType<?>, SimpleMountedStorageType.Impl> SIMPLE =
		simpleItem("simple", SimpleMountedStorageType.Impl::new);
	public static final DeferredHolder<MountedItemStorageType<?>, ChestMountedStorageType> CHEST =
		simpleItem("chest", ChestMountedStorageType::new);
	public static final DeferredHolder<MountedFluidStorageType<?>, CreativeFluidTankMountedStorageType> CREATIVE_FLUID_TANK =
		simpleFluid("creative_fluid_tank", CreativeFluidTankMountedStorageType::new);
	public static final DeferredHolder<MountedFluidStorageType<?>, FluidTankMountedStorageType> FLUID_TANK =
		simpleFluid("fluid_tank", FluidTankMountedStorageType::new);
	public static final DeferredHolder<MountedItemStorageType<?>, DepotMountedStorageType> DEPOT =
		simpleItem("depot", DepotMountedStorageType::new);

	public static final DeferredHolder<MountedItemStorageType<?>, ItemVaultMountedStorageType> VAULT =
		simpleItem("vault", ItemVaultMountedStorageType::new);
	public static final DeferredHolder<MountedItemStorageType<?>, CreativeCrateMountedStorageType> CREATIVE_CRATE =
		simpleItem("creative_crate", CreativeCrateMountedStorageType::new);
	public static final DeferredHolder<MountedItemStorageType<?>, DispenserMountedStorageType> DISPENSER =
		simpleItem("dispenser", DispenserMountedStorageType::new);
	public static final DeferredHolder<MountedItemStorageType<?>, ToolboxMountedStorageType> TOOLBOX =
		simpleItem("toolbox", ToolboxMountedStorageType::new);
	private static <T extends MountedItemStorageType<?>> DeferredHolder<MountedItemStorageType<?>, T> simpleItem(
		String name, Supplier<T> supplier) {
		return ITEM_REGISTER.register(name, supplier);
	}

	@SuppressWarnings("unused")
	private static <T extends MountedFluidStorageType<?>> DeferredHolder<MountedFluidStorageType<?>, T> simpleFluid(
		String name, Supplier<T> supplier) {
		return FLUID_REGISTER.register(name, supplier);
	}

	public static void register(IEventBus modEventBus) {
		ITEM_REGISTER.register(modEventBus);
		FLUID_REGISTER.register(modEventBus);
	}

	public static void registerDefaults() {
		SimpleRegistry<Block, MountedItemStorageType<?>> items = MountedItemStorageType.REGISTRY;
		items.registerProvider(SimpleRegistry.Provider.forBlockTag(AllBlockTags.SIMPLE_MOUNTED_STORAGE.tag, SIMPLE.get()));
		items.registerProvider(SimpleRegistry.Provider.forBlockTag(AllBlockTags.CHEST_MOUNTED_STORAGE.tag, CHEST.get()));
		items.register(AllBlocks.ITEM_VAULT.get(), VAULT.get());
		AllBlocks.TOOLBOXES.values()
			.forEach(block -> items.register(block.get(), TOOLBOX.get()));
		items.register(AllBlocks.CREATIVE_CRATE.get(), CREATIVE_CRATE.get());
		items.register(Blocks.DISPENSER, DISPENSER.get());
		items.register(Blocks.DROPPER, DISPENSER.get());
		MountedFluidStorageType.REGISTRY.register(AllBlocks.CREATIVE_FLUID_TANK.get(), CREATIVE_FLUID_TANK.get());
		MountedFluidStorageType.REGISTRY.register(AllBlocks.FLUID_TANK.get(), FLUID_TANK.get());
		items.register(AllBlocks.DEPOT.get(), DEPOT.get());
	}
}
