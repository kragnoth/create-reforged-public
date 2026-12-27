package com.simibubi.create.compat.jei;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.sandPaper.SandPaperPolishingRecipe;
import com.simibubi.create.content.fluids.transfer.EmptyingRecipe;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.content.fluids.potion.PotionMixingRecipes;
import com.simibubi.create.AllFluids;
import com.simibubi.create.infrastructure.config.AllConfigs;
import mezz.jei.api.helpers.IPlatformFluidHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.mixer.CompactingRecipe;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.recipe.CreateRecipeAccess;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

import com.simibubi.create.compat.jei.animation.Machines;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import mezz.jei.api.runtime.IJeiRuntime;
@JeiPlugin
public class CreateJEI implements IModPlugin {

	private static final Identifier ID = Create.asResource("jei_plugin");

	private IRecipeHolderType<PressingRecipe> pressing;
	private IRecipeHolderType<MillingRecipe> milling;
	private IRecipeHolderType<ManualApplicationRecipe> itemApplication;
	private IRecipeHolderType<DeployerApplicationRecipe> deploying;
	private IRecipeHolderType<SequencedAssemblyRecipe> sequencedAssembly;
	private IRecipeHolderType<SplashingRecipe> fanWashing;
	private IRecipeHolderType<HauntingRecipe> fanHaunting;
	private IRecipeHolderType<CrushingRecipe> crushing;
	private IRecipeHolderType<MixingRecipe> mixing;
	private IRecipeHolderType<CompactingRecipe> compacting;
	private IRecipeHolderType<FillingRecipe> filling;
	private IRecipeHolderType<EmptyingRecipe> emptying;
	private IRecipeHolderType<SandPaperPolishingRecipe> polishing;
	private IRecipeHolderType<CuttingRecipe> sawing;
	private IRecipeHolderType<MechanicalCraftingRecipe> mechanicalCrafting;

	private static final IRecipeType<MachineRecipe> FAN_SMOKING = machineType("fan_smoking");
	private static final IRecipeType<MachineRecipe> FAN_BLASTING = machineType("fan_blasting");
	private static final IRecipeType<MachineRecipe> BLOCK_CUTTING = machineType("block_cutting");
	private static final IRecipeType<MachineRecipe> AUTOMATIC_SHAPELESS = machineType("automatic_shapeless");
	private static final IRecipeType<MachineRecipe> AUTOMATIC_PACKING = machineType("automatic_packing");
	private static final IRecipeType<MachineRecipe> MYSTERY_CONVERSION = machineType("mystery_conversion");

	private static IRecipeType<MachineRecipe> machineType(String name) {
		return IRecipeType.create(Create.asResource(name), MachineRecipe.class);
	}

	@Override
	public Identifier getPluginUid() {
		return ID;
	}

	@Override
	public <T> void registerFluidSubtypes(ISubtypeRegistration registration, IPlatformFluidHelper<T> platformFluidHelper) {
		registration.registerSubtypeInterpreter(NeoForgeTypes.FLUID_STACK, AllFluids.POTION.source.get(),
			(stack, context) -> stack.getComponentsPatch()
				.isEmpty() ? null : stack.getComponentsPatch());
	}

	private void createTypes() {
		if (pressing != null)
			return;
		pressing = IRecipeHolderType.create(AllRecipeTypes.PRESSING.<PressingRecipe>type());
		milling = IRecipeHolderType.create(AllRecipeTypes.MILLING.<MillingRecipe>type());
		itemApplication = IRecipeHolderType.create(AllRecipeTypes.ITEM_APPLICATION.<ManualApplicationRecipe>type());
		deploying = IRecipeHolderType.create(AllRecipeTypes.DEPLOYING.<DeployerApplicationRecipe>type());
		sequencedAssembly = IRecipeHolderType.create(AllRecipeTypes.SEQUENCED_ASSEMBLY.<SequencedAssemblyRecipe>type());
		fanWashing = IRecipeHolderType.create(AllRecipeTypes.SPLASHING.<SplashingRecipe>type());
		fanHaunting = IRecipeHolderType.create(AllRecipeTypes.HAUNTING.<HauntingRecipe>type());
		crushing = IRecipeHolderType.create(AllRecipeTypes.CRUSHING.<CrushingRecipe>type());
		mixing = IRecipeHolderType.create(AllRecipeTypes.MIXING.<MixingRecipe>type());
		compacting = IRecipeHolderType.create(AllRecipeTypes.COMPACTING.<CompactingRecipe>type());
		filling = IRecipeHolderType.create(AllRecipeTypes.FILLING.<FillingRecipe>type());
		emptying = IRecipeHolderType.create(AllRecipeTypes.EMPTYING.<EmptyingRecipe>type());
		polishing = IRecipeHolderType.create(AllRecipeTypes.SANDPAPER_POLISHING.<SandPaperPolishingRecipe>type());
		sawing = IRecipeHolderType.create(AllRecipeTypes.CUTTING.<CuttingRecipe>type());
		mechanicalCrafting = IRecipeHolderType.create(AllRecipeTypes.MECHANICAL_CRAFTING.<MechanicalCraftingRecipe>type());
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		createTypes();
		IGuiHelper gui = registration.getJeiHelpers()
			.getGuiHelper();
		registration.addRecipeCategories(
			new ProcessingCategory<>(pressing, Component.translatable("create.recipe.pressing"),
				gui.createDrawableItemLike(AllItems.MECHANICAL_PRESS.get()), 1, 4, Machines.press()),
			new ProcessingCategory<>(milling, Component.translatable("create.recipe.milling"),
				gui.createDrawableItemLike(AllItems.MILLSTONE.get()), 1, 4, Machines.millstone()),
			new ItemApplicationCategory<>(itemApplication, Component.translatable("create.recipe.item_application"),
				gui.createDrawableItemLike(AllItems.ANDESITE_CASING.get())),
			new ItemApplicationCategory<>(deploying, Component.translatable("create.recipe.deploying"),
				gui.createDrawableItemLike(AllItems.DEPLOYER.get()), Machines.deployer()),
			new SequencedAssemblyCategory(sequencedAssembly,
				gui.createDrawableItemLike(AllItems.PRECISION_MECHANISM.get())),
			new ProcessingCategory<>(fanWashing, Component.translatable("create.recipe.fan_washing"),
				gui.createDrawableItemLike(net.minecraft.world.item.Items.WATER_BUCKET), 1, 4, Machines.fan(net.minecraft.world.level.material.Fluids.WATER)),
			new ProcessingCategory<>(fanHaunting, Component.translatable("create.recipe.fan_haunting"),
				gui.createDrawableItemLike(net.minecraft.world.item.Items.SOUL_CAMPFIRE), 1, 4, Machines.fan(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE)),
			new ProcessingCategory<>(crushing, Component.translatable("create.recipe.crushing"),
				gui.createDrawableItemLike(AllItems.CRUSHING_WHEEL.get()), 1, 8, Machines.crushingWheels()),
			new ProcessingCategory<>(mixing, Component.translatable("create.recipe.mixing"),
				gui.createDrawableItemLike(AllItems.MECHANICAL_MIXER.get()), 9, 4, Machines.mixing()),
			new ProcessingCategory<>(compacting, Component.translatable("create.recipe.packing"),
				gui.createDrawableItemLike(AllItems.MECHANICAL_PRESS.get()), 9, 4, Machines.packing()),
			new ProcessingCategory<>(filling, Component.translatable("create.recipe.spout_filling"),
				gui.createDrawableItemLike(AllItems.SPOUT.get()), 2, 1, Machines.spout()),
			new ProcessingCategory<>(emptying, Component.translatable("create.recipe.draining"),
				gui.createDrawableItemLike(AllItems.ITEM_DRAIN.get()), 1, 2, Machines.drain()),
			new ProcessingCategory<>(polishing, Component.translatable("create.recipe.sandpaper_polishing"),
				gui.createDrawableItemLike(AllItems.SAND_PAPER.get()), 1),
			new ProcessingCategory<>(sawing, Component.translatable("create.recipe.sawing"),
				gui.createDrawableItemLike(AllItems.MECHANICAL_SAW.get()), 1, 4, Machines.saw()));
		registration.addRecipeCategories(
			new MachineRecipeCategory(FAN_SMOKING, Component.translatable("create.recipe.fan_smoking"),
				gui.createDrawableItemLike(Items.CAMPFIRE), 1, 1, 1, Machines.fan(net.minecraft.world.level.block.Blocks.CAMPFIRE)),
			new MachineRecipeCategory(FAN_BLASTING, Component.translatable("create.recipe.fan_blasting"),
				gui.createDrawableItemLike(Items.LAVA_BUCKET), 1, 1, 1, Machines.fan(net.minecraft.world.level.material.Fluids.LAVA)),
			new MachineRecipeCategory(BLOCK_CUTTING, Component.translatable("create.recipe.block_cutting"),
				gui.createDrawableItemLike(Items.STONE_BRICK_STAIRS), 1, 5, 15, Machines.saw()),
			new MachineRecipeCategory(AUTOMATIC_SHAPELESS, Component.translatable("create.recipe.automatic_shapeless"),
				gui.createDrawableItemLike(Items.CRAFTING_TABLE), 9, 1, 1, Machines.automaticShapeless()),
			new MachineRecipeCategory(AUTOMATIC_PACKING, Component.translatable("create.recipe.automatic_packing"),
				gui.createDrawableItemLike(Items.CRAFTING_TABLE), 9, 1, 1, Machines.automaticPacking()),
			new MachineRecipeCategory(MYSTERY_CONVERSION, Component.translatable("create.recipe.mystery_conversion"),
				gui.createDrawableItemLike(AllItems.BLAZE_BURNER.get()), 1, 1, 1, null));
		registration.addRecipeCategories(new MechanicalCraftingCategory(mechanicalCrafting,
			gui.createDrawableItemLike(AllItems.MECHANICAL_CRAFTER.get())));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		createTypes();
		registration.addRecipes(pressing, recipes(AllRecipeTypes.PRESSING.<PressingRecipe>type()));
		registration.addRecipes(milling, recipes(AllRecipeTypes.MILLING.<MillingRecipe>type()));
		registration.addRecipes(itemApplication,
			recipes(AllRecipeTypes.ITEM_APPLICATION.<ManualApplicationRecipe>type()));
		registration.addRecipes(deploying, recipes(AllRecipeTypes.DEPLOYING.<DeployerApplicationRecipe>type()));
		registration.addRecipes(deploying, recipes(AllRecipeTypes.SANDPAPER_POLISHING.<SandPaperPolishingRecipe>type())
			.stream()
			.map(DeployerApplicationRecipe::convert)
			.toList());
		registration.addRecipes(deploying, recipes(AllRecipeTypes.ITEM_APPLICATION.<ManualApplicationRecipe>type())
			.stream()
			.map(MachineRecipes::asDeploying)
			.toList());
		registration.addRecipes(itemApplication, MachineRecipes.logStripping());
		registration.addRecipes(filling, MachineRecipes.filling(registration.getIngredientManager()));
		registration.addRecipes(emptying, MachineRecipes.emptying(registration.getIngredientManager()));
		registration.addRecipes(FAN_SMOKING, MachineRecipes.fanSmoking());
		registration.addRecipes(FAN_BLASTING, MachineRecipes.fanBlasting());
		registration.addRecipes(BLOCK_CUTTING, MachineRecipes.blockCutting());
		registration.addRecipes(AUTOMATIC_SHAPELESS, MachineRecipes.automaticShapeless());
		registration.addRecipes(AUTOMATIC_PACKING, MachineRecipes.automaticPacking());
		registration.addRecipes(MYSTERY_CONVERSION, MachineRecipes.mysteryConversions());
		registration.addRecipes(sequencedAssembly,
			recipes(AllRecipeTypes.SEQUENCED_ASSEMBLY.<SequencedAssemblyRecipe>type()));
		registration.addRecipes(fanWashing, recipes(AllRecipeTypes.SPLASHING.<SplashingRecipe>type()));
		registration.addRecipes(fanHaunting, recipes(AllRecipeTypes.HAUNTING.<HauntingRecipe>type()));
		registration.addRecipes(crushing, recipes(AllRecipeTypes.CRUSHING.<CrushingRecipe>type()));
		registration.addRecipes(mixing, recipes(AllRecipeTypes.MIXING.<MixingRecipe>type()));
		if (Minecraft.getInstance().level != null && AllConfigs.ALLOW_BREWING_IN_MIXER.get())
			registration.addRecipes(mixing, PotionMixingRecipes.createRecipes(Minecraft.getInstance().level));
		registration.addRecipes(compacting, recipes(AllRecipeTypes.COMPACTING.<CompactingRecipe>type()));
		registration.addRecipes(filling, recipes(AllRecipeTypes.FILLING.<FillingRecipe>type()));
		registration.addRecipes(emptying, recipes(AllRecipeTypes.EMPTYING.<EmptyingRecipe>type()));
		registration.addRecipes(polishing,
			recipes(AllRecipeTypes.SANDPAPER_POLISHING.<SandPaperPolishingRecipe>type()));
		registration.addRecipes(sawing, recipes(AllRecipeTypes.CUTTING.<CuttingRecipe>type()));
		registration.addRecipes(mechanicalCrafting,
			recipes(AllRecipeTypes.MECHANICAL_CRAFTING.<MechanicalCraftingRecipe>type()));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		createTypes();
		registration.addCraftingStation(pressing, AllItems.MECHANICAL_PRESS.get(), AllItems.DEPOT.get());
		registration.addCraftingStation(milling, AllItems.MILLSTONE.get(), AllItems.CRUSHING_WHEEL.get());
		registration.addCraftingStation(crushing, AllItems.CRUSHING_WHEEL.get());
		registration.addCraftingStation(mixing, AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get());
		registration.addCraftingStation(compacting, AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get());
		registration.addCraftingStation(filling, AllItems.SPOUT.get());
		registration.addCraftingStation(emptying, AllItems.ITEM_DRAIN.get());
		registration.addCraftingStation(polishing, AllItems.SAND_PAPER.get(), AllItems.RED_SAND_PAPER.get());
		registration.addCraftingStation(sawing, AllItems.MECHANICAL_SAW.get());
		registration.addCraftingStation(BLOCK_CUTTING, AllItems.MECHANICAL_SAW.get());
		registration.addCraftingStation(AUTOMATIC_SHAPELESS, AllItems.MECHANICAL_MIXER.get(), AllItems.BASIN.get());
		registration.addCraftingStation(AUTOMATIC_PACKING, AllItems.MECHANICAL_PRESS.get(), AllItems.BASIN.get());
		registration.addCraftingStation(fanWashing, fan("fan_washing"));
		registration.addCraftingStation(fanHaunting, fan("fan_haunting"));
		registration.addCraftingStation(FAN_SMOKING, fan("fan_smoking"));
		registration.addCraftingStation(FAN_BLASTING, fan("fan_blasting"));
		registration.addCraftingStation(mechanicalCrafting, AllItems.MECHANICAL_CRAFTER.get());
		registration.addCraftingStation(mezz.jei.api.constants.RecipeTypes.CRAFTING, AllItems.MECHANICAL_CRAFTER.get());
		registration.addCraftingStation(itemApplication, AllItems.DEPLOYER.get());
		registration.addCraftingStation(deploying, AllItems.DEPLOYER.get(), AllItems.DEPOT.get(),
			AllItems.BELT_CONNECTOR.get());
		registration.addCraftingStation(sequencedAssembly, AllItems.DEPLOYER.get(), AllItems.DEPOT.get(),
			AllItems.MECHANICAL_PRESS.get(), AllItems.SPOUT.get(), AllItems.MECHANICAL_SAW.get());
	}

	private static ItemStack fan(String category) {
		ItemStack stack = new ItemStack(AllItems.ENCASED_FAN.get());
		stack.set(DataComponents.CUSTOM_NAME, Component.translatable("create.recipe." + category + ".fan")
			.withStyle(style -> style.withItalic(false)));
		return stack;
	}

	@Override
	public void registerRecipeTransferHandlers(mezz.jei.api.registration.IRecipeTransferRegistration registration) {
		registration.addRecipeTransferHandler(new BlueprintTransferHandler(), mezz.jei.api.constants.RecipeTypes.CRAFTING);
		registration.addUniversalRecipeTransferHandler(new StockKeeperTransferHandler(registration.getTransferHelper()));
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addGenericGuiContainerHandler(AbstractSimiContainerScreen.class, new SlotMover());
		registration.addGhostIngredientHandler(AbstractSimiContainerScreen.class, new GhostIngredientHandler());
		registration.addGuiContainerHandler(StockKeeperRequestScreen.class,
			new StockKeeperGuiContainerHandler(registration.getJeiHelpers().getIngredientManager()));
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		StockKeeperRequestScreen.setSearchSync(new StockKeeperSearchSync(runtime));
	}
	private static <I extends RecipeInput, R extends Recipe<I>> List<RecipeHolder<R>> recipes(RecipeType<R> type) {
		return List.copyOf(CreateRecipeAccess.clientByType(type));
	}

}
