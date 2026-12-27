package com.simibubi.create.content.processing.basin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.Create;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.FluidFX;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.SmartInventory;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;
import net.createmod.catnip.api.data.Couple;
import com.simibubi.create.foundation.lib.data.IntAttached;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.VecHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class BasinBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, Clearable {

	public static final TagKey<Block> PASSIVE_BOILER_HEATERS =
		TagKey.create(Registries.BLOCK, Create.asResource("passive_boiler_heaters"));

	public BasinInventory inputInventory;
	public SmartFluidTankBehaviour inputTank;
	protected BasinInventory outputInventory;

	public void readOnlyItems(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
		ValueInput input = net.minecraft.world.level.storage.TagValueInput
			.create(net.minecraft.util.ProblemReporter.DISCARDING, registries, tag);
		inputInventory.deserialize(input.childOrEmpty("InputItems"));
		outputInventory.deserialize(input.childOrEmpty("OutputItems"));
	}
	protected SmartFluidTankBehaviour outputTank;
	private boolean contentsChanged;

	private Couple<SmartInventory> invs;
	private Couple<SmartFluidTankBehaviour> tanks;

	protected ResourceHandler<ItemResource> itemCapability;
	protected ResourceHandler<FluidResource> fluidCapability;

	List<Direction> disabledSpoutputs;
	Direction preferredSpoutput;
	public static final int OUTPUT_ANIMATION_TIME = 10;
	private FilteringBehaviour filtering;

	LerpedFloat ingredientRotationSpeed;
	LerpedFloat ingredientRotation;
	boolean areFluidsMoving;
	final List<IntAttached<ItemStack>> visualizedOutputItems = Collections.synchronizedList(new ArrayList<>());
	final List<IntAttached<FluidStack>> visualizedOutputFluids = Collections.synchronizedList(new ArrayList<>());

	protected List<ItemStack> spoutputBuffer;
	protected List<FluidStack> spoutputFluidBuffer;
	int recipeBackupCheck;

	private @Nullable HeatLevel cachedHeatLevel;

	public BasinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inputInventory = new BasinInventory(9, this);
		inputInventory.whenContentsChanged($ -> contentsChanged = true);
		outputInventory = new BasinInventory(9, this);
		outputInventory.forbidInsertion()
			.withMaxStackSize(Item.ABSOLUTE_MAX_STACK_SIZE);
		itemCapability = new CombinedResourceHandler<>(List.of(inputInventory, outputInventory));
		contentsChanged = true;
		ingredientRotation = LerpedFloat.angular()
			.startWithValue(0);
		ingredientRotationSpeed = LerpedFloat.linear()
			.startWithValue(0);

		invs = Couple.create(inputInventory, outputInventory);
		tanks = Couple.create(inputTank, outputTank);
		disabledSpoutputs = new ArrayList<>();
		preferredSpoutput = null;
		spoutputBuffer = new ArrayList<>();
		spoutputFluidBuffer = new ArrayList<>();
		recipeBackupCheck = 20;
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, AllBlockEntityTypes.BASIN.get(),
			(be, context) -> be.itemCapability);
		event.registerBlockEntity(Capabilities.Fluid.BLOCK, AllBlockEntityTypes.BASIN.get(),
			(be, context) -> be.fluidCapability);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new DirectBeltInputBehaviour(this));
		filtering = new FilteringBehaviour(this, new BasinValueBox()).withCallback(newFilter -> contentsChanged = true)
			.forRecipes();
		behaviours.add(filtering);

		inputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 2, 1000, true)
			.whenFluidUpdates(() -> contentsChanged = true);
		outputTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.OUTPUT, this, 2, 1000, true)
			.whenFluidUpdates(() -> contentsChanged = true)
			.forbidInsertion();
		behaviours.add(inputTank);
		behaviours.add(outputTank);

		fluidCapability = new CombinedResourceHandler<>(List.of(outputTank.getCapability(), inputTank.getCapability()));
	}

	@Override
	protected void read(ValueInput input, boolean clientPacket) {
		super.read(input, clientPacket);
		inputInventory.deserialize(input.childOrEmpty("InputItems"));
		outputInventory.deserialize(input.childOrEmpty("OutputItems"));

		preferredSpoutput = input.read("PreferredSpoutput", Direction.CODEC)
			.orElse(null);
		disabledSpoutputs.clear();
		disabledSpoutputs.addAll(input.read("DisabledSpoutput", Direction.CODEC.listOf())
			.orElse(List.of()));
		spoutputBuffer = new ArrayList<>(input.read("Overflow", ItemStack.OPTIONAL_CODEC.listOf())
			.orElse(List.of()));
		spoutputFluidBuffer = new ArrayList<>(input.read("FluidOverflow", FluidStack.OPTIONAL_CODEC.listOf())
			.orElse(List.of()));

		if (!clientPacket)
			return;

		input.read("VisualizedItems", ItemStack.OPTIONAL_CODEC.listOf())
			.ifPresent(list -> list.forEach(stack -> visualizedOutputItems.add(IntAttached.with(OUTPUT_ANIMATION_TIME, stack))));
		input.read("VisualizedFluids", FluidStack.OPTIONAL_CODEC.listOf())
			.ifPresent(list -> list.forEach(stack -> visualizedOutputFluids.add(IntAttached.with(OUTPUT_ANIMATION_TIME, stack))));
	}

	@Override
	protected void write(ValueOutput output, boolean clientPacket) {
		super.write(output, clientPacket);
		inputInventory.serialize(output.child("InputItems"));
		outputInventory.serialize(output.child("OutputItems"));

		output.storeNullable("PreferredSpoutput", Direction.CODEC, preferredSpoutput);
		output.store("DisabledSpoutput", Direction.CODEC.listOf(), disabledSpoutputs);
		output.store("Overflow", ItemStack.OPTIONAL_CODEC.listOf(), spoutputBuffer);
		output.store("FluidOverflow", FluidStack.OPTIONAL_CODEC.listOf(), spoutputFluidBuffer);

		if (!clientPacket)
			return;

		synchronized (visualizedOutputItems) {
			output.store("VisualizedItems", ItemStack.OPTIONAL_CODEC.listOf(),
				visualizedOutputItems.stream().map(IntAttached::getValue).toList());
			visualizedOutputItems.clear();
		}
		synchronized (visualizedOutputFluids) {
			output.store("VisualizedFluids", FluidStack.OPTIONAL_CODEC.listOf(),
				visualizedOutputFluids.stream().map(IntAttached::getValue).toList());
			visualizedOutputFluids.clear();
		}
	}

	@Override
	public void clearContent() {
		spoutputBuffer.clear();
		inputInventory.clearContent();
		outputInventory.clearContent();
		filtering.setFilter(ItemStack.EMPTY);
	}

	@Override
	public void destroy() {
		super.destroy();
		ItemHelper.dropContents(level, worldPosition, inputInventory);
		ItemHelper.dropContents(level, worldPosition, outputInventory);
		spoutputBuffer.forEach(is -> Block.popResource(level, worldPosition, is));
	}

	@Override
	public void remove() {
		super.remove();
		onEmptied();
	}

	public void onEmptied() {}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (level.isClientSide()) {
			if (level.getBlockEntity(worldPosition.above(2)) instanceof MechanicalMixerBlockEntity mixer)
				setAreFluidsMoving(mixer.running && mixer.runningTicks <= 20);
			else
				setAreFluidsMoving(false);
			return;
		}
		updateSpoutput();
		if (recipeBackupCheck-- > 0)
			return;
		recipeBackupCheck = 20;
		if (isEmpty())
			return;
		notifyChangeOfContents();
	}

	public boolean isEmpty() {
		return inputInventory.isEmpty() && outputInventory.isEmpty() && inputTank.isEmpty() && outputTank.isEmpty();
	}

	public void onWrenched(Direction face) {
		BlockState blockState = getBlockState();
		Direction currentFacing = blockState.getValue(BasinBlock.FACING);

		disabledSpoutputs.remove(face);
		if (currentFacing == face) {
			if (preferredSpoutput == face)
				preferredSpoutput = null;
			disabledSpoutputs.add(face);
		} else
			preferredSpoutput = face;

		updateSpoutput();
	}

	private void updateSpoutput() {
		BlockState blockState = getBlockState();
		Direction currentFacing = blockState.getValue(BasinBlock.FACING);
		Direction newFacing = Direction.DOWN;
		for (Direction test : Iterate.horizontalDirections) {
			boolean canOutputTo = BasinBlock.canOutputTo(level, worldPosition, test);
			if (canOutputTo && !disabledSpoutputs.contains(test))
				newFacing = test;
		}

		if (preferredSpoutput != null && BasinBlock.canOutputTo(level, worldPosition, preferredSpoutput)
			&& preferredSpoutput != Direction.UP)
			newFacing = preferredSpoutput;

		if (newFacing == currentFacing)
			return;

		level.setBlockAndUpdate(worldPosition, blockState.setValue(BasinBlock.FACING, newFacing));

		if (newFacing.getAxis()
			.isVertical())
			return;

		for (int slot = 0; slot < outputInventory.getSlots(); slot++) {
			ItemStack extractItem = outputInventory.extractItem(slot, Item.ABSOLUTE_MAX_STACK_SIZE, true);
			if (extractItem.isEmpty())
				continue;
			if (acceptOutputs(List.of(extractItem), Collections.emptyList(), true))
				acceptOutputs(List.of(outputInventory.extractItem(slot, Item.ABSOLUTE_MAX_STACK_SIZE, false)),
					Collections.emptyList(), false);
		}

		SmartFluidTankBehaviour.Tanks handler = outputTank.getCapability();
		for (int slot = 0; slot < handler.size(); slot++) {
			FluidStack fs = handler.getFluid(slot)
				.copy();
			if (fs.isEmpty())
				continue;
			if (acceptOutputs(Collections.emptyList(), List.of(fs), true)) {
				FluidHelper.drain(handler, fs, false);
				acceptOutputs(Collections.emptyList(), List.of(fs), false);
			}
		}

		notifyChangeOfContents();
		notifyUpdate();
	}

	@Override
	public void tick() {
		cachedHeatLevel = null;

		super.tick();

		if (level.isClientSide()) {
			createFluidParticles();
			tickVisualizedOutputs();
			ingredientRotationSpeed.tickChaser();
			ingredientRotation.setValue(ingredientRotation.getValue() + ingredientRotationSpeed.getValue());
			return;
		}

		if ((!spoutputBuffer.isEmpty() || !spoutputFluidBuffer.isEmpty()) && !level.isClientSide())
			tryClearingSpoutputOverflow();
		if (!contentsChanged)
			return;

		contentsChanged = false;
		getOperator().ifPresent(be -> be.basinChecker.scheduleUpdate());

		for (Direction offset : Iterate.horizontalDirections) {
			BlockPos toUpdate = worldPosition.above()
				.relative(offset);
			BlockState stateToUpdate = level.getBlockState(toUpdate);
			if (stateToUpdate.getBlock() instanceof BasinBlock
				&& stateToUpdate.getValue(BasinBlock.FACING) == offset.getOpposite()) {
				BlockEntity be = level.getBlockEntity(toUpdate);
				if (be instanceof BasinBlockEntity basin)
					basin.contentsChanged = true;
			}
		}
	}

	private void tryClearingSpoutputOverflow() {
		BlockState blockState = getBlockState();
		if (!(blockState.getBlock() instanceof BasinBlock))
			return;
		Direction direction = blockState.getValue(BasinBlock.FACING);

		ResourceHandler<ItemResource> targetInv = null;
		ResourceHandler<FluidResource> targetTank = null;
		FilteringBehaviour filter = null;
		if (direction != Direction.DOWN) {
			BlockPos targetPos = worldPosition.below()
				.relative(direction);
			targetInv = level.getCapability(Capabilities.Item.BLOCK, targetPos, direction.getOpposite());
			if (targetInv == null) {
				InvManipulationBehaviour inserter =
					BlockEntityBehaviour.get(level, targetPos, InvManipulationBehaviour.TYPE);
				if (inserter != null)
					targetInv = inserter.getInventory();
			}
			targetTank = level.getCapability(Capabilities.Fluid.BLOCK, targetPos, direction.getOpposite());
			filter = BlockEntityBehaviour.get(level, targetPos, FilteringBehaviour.TYPE);
			if (filter != null && filter.isRecipeFilter())
				filter = null;
		}

		boolean update = false;

		for (Iterator<ItemStack> iterator = spoutputBuffer.iterator(); iterator.hasNext();) {
			ItemStack itemStack = iterator.next();

			if (direction == Direction.DOWN) {
				Block.popResource(level, worldPosition, itemStack);
				iterator.remove();
				update = true;
				continue;
			}

			if (targetInv == null)
				break;

			ItemStack remainder = ItemUtil.insertItemReturnRemaining(targetInv, itemStack, true, null);
			if (remainder.getCount() == itemStack.getCount())
				continue;
			if (filter != null && !filter.test(itemStack))
				continue;
			update = true;

			remainder = ItemUtil.insertItemReturnRemaining(targetInv, itemStack.copy(), false, null);
			if (visualizedOutputItems.size() < 3)
				visualizedOutputItems.add(IntAttached.withZero(itemStack.copyWithCount(itemStack.getCount() - remainder.getCount())));
			if (remainder.isEmpty())
				iterator.remove();
			else
				itemStack.setCount(remainder.getCount());
		}

		for (Iterator<FluidStack> iterator = spoutputFluidBuffer.iterator(); iterator.hasNext();) {
			FluidStack fluidStack = iterator.next();

			if (direction == Direction.DOWN) {
				iterator.remove();
				update = true;
				continue;
			}

			if (targetTank == null)
				break;

			if (FluidHelper.fill(targetTank, fluidStack, true) != fluidStack.getAmount())
				break;
			FluidHelper.fill(targetTank, fluidStack, false);
			if (visualizedOutputFluids.size() < 3)
				visualizedOutputFluids.add(IntAttached.withZero(fluidStack.copy()));
			update = true;
			iterator.remove();
		}

		if (update) {
			notifyChangeOfContents();
			sendData();
		}
	}

	private void tickVisualizedOutputs() {
		visualizedOutputFluids.forEach(IntAttached::decrement);
		visualizedOutputItems.forEach(IntAttached::decrement);
		visualizedOutputFluids.removeIf(IntAttached::isOrBelowZero);
		visualizedOutputItems.removeIf(IntAttached::isOrBelowZero);
	}

	private void createFluidParticles() {
		RandomSource r = level.getRandom();

		if (!visualizedOutputFluids.isEmpty())
			createOutputFluidParticles(r);

		if (!areFluidsMoving && r.nextFloat() > 1 / 8f)
			return;

		int segments = 0;
		for (SmartFluidTankBehaviour behaviour : getTanks()) {
			if (behaviour == null)
				continue;
			for (TankSegment tankSegment : behaviour.getTanks())
				if (!tankSegment.isEmpty(0))
					segments++;
		}
		if (segments < 2)
			return;

		float totalUnits = getTotalFluidUnits(0);
		if (totalUnits == 0)
			return;
		float fluidLevel = Mth.clamp(totalUnits / 2000, 0, 1);
		float rim = 2 / 16f;
		float space = 12 / 16f;
		float surface = worldPosition.getY() + rim + space * fluidLevel + 1 / 32f;

		if (areFluidsMoving) {
			createMovingFluidParticles(surface, segments);
			return;
		}

		for (SmartFluidTankBehaviour behaviour : getTanks()) {
			if (behaviour == null)
				continue;
			for (TankSegment tankSegment : behaviour.getTanks()) {
				if (tankSegment.isEmpty(0))
					continue;
				float x = worldPosition.getX() + rim + space * r.nextFloat();
				float z = worldPosition.getZ() + rim + space * r.nextFloat();
				level.addAlwaysVisibleParticle(
					new FluidParticleData(AllParticleTypes.BASIN_FLUID.get(), tankSegment.getRenderedFluid()), x,
					surface, z, 0, 0, 0);
			}
		}
	}

	private void createOutputFluidParticles(RandomSource r) {
		BlockState blockState = getBlockState();
		if (!(blockState.getBlock() instanceof BasinBlock))
			return;
		Direction direction = blockState.getValue(BasinBlock.FACING);
		if (direction == Direction.DOWN)
			return;
		Vec3 directionVec = Vec3.atLowerCornerOf(direction.getUnitVec3i());
		Vec3 outVec = VecHelper.getCenterOf(worldPosition)
			.add(directionVec.scale(.65)
				.subtract(0, 1 / 4f, 0));
		Vec3 outMotion = directionVec.scale(1 / 16f)
			.add(0, -1 / 16f, 0);

		for (int i = 0; i < 2; i++) {
			visualizedOutputFluids.forEach(ia -> {
				FluidStack fluidStack = ia.getValue();
				ParticleOptions fluidParticle = FluidFX.getFluidParticle(fluidStack);
				Vec3 m = VecHelper.offsetRandomly(outMotion, r, 1 / 16f);
				level.addAlwaysVisibleParticle(fluidParticle, outVec.x, outVec.y, outVec.z, m.x, m.y, m.z);
			});
		}
	}

	private void createMovingFluidParticles(float surface, int segments) {
		Vec3 pointer = new Vec3(1, 0, 0).scale(1 / 16f);
		float interval = 360f / segments;
		Vec3 centerOf = VecHelper.getCenterOf(worldPosition);
		float intervalOffset = (AnimationTickHolder.getTicks() * 18) % 360;

		int currentSegment = 0;
		for (SmartFluidTankBehaviour behaviour : getTanks()) {
			if (behaviour == null)
				continue;
			for (TankSegment tankSegment : behaviour.getTanks()) {
				if (tankSegment.isEmpty(0))
					continue;
				float angle = interval * (1 + currentSegment) + intervalOffset;
				Vec3 vec = centerOf.add(VecHelper.rotate(pointer, angle, Direction.Axis.Y));
				level.addAlwaysVisibleParticle(
					new FluidParticleData(AllParticleTypes.BASIN_FLUID.get(), tankSegment.getRenderedFluid()), vec.x(),
					surface, vec.z(), 1, 0, 0);
				currentSegment++;
			}
		}
	}

	public boolean areFluidsMoving() {
		return areFluidsMoving;
	}

	public boolean setAreFluidsMoving(boolean areFluidsMoving) {
		this.areFluidsMoving = areFluidsMoving;
		ingredientRotationSpeed.chase(areFluidsMoving ? 20 : 0, .1f, Chaser.EXP);
		return areFluidsMoving;
	}

	public boolean fluidCapabilityIsEmpty() {
		return inputTank.isEmpty() && outputTank.isEmpty();
	}

	public float getTotalFluidUnits(float partialTicks) {
		int renderedFluids = 0;
		float totalUnits = 0;

		for (SmartFluidTankBehaviour behaviour : getTanks()) {
			if (behaviour == null)
				continue;
			for (TankSegment tankSegment : behaviour.getTanks()) {
				if (tankSegment.getRenderedFluid()
					.isEmpty())
					continue;
				float units = tankSegment.getTotalUnits(partialTicks);
				if (units < 1)
					continue;
				totalUnits += units;
				renderedFluids++;
			}
		}

		if (renderedFluids == 0)
			return 0;
		if (totalUnits < 1)
			return 0;
		return totalUnits;
	}

	private Optional<BasinOperatingBlockEntity> getOperator() {
		if (level == null)
			return Optional.empty();
		if (level.getBlockEntity(worldPosition.above(2)) instanceof BasinOperatingBlockEntity operator)
			return Optional.of(operator);
		return Optional.empty();
	}

	public static HeatLevel getHeatLevelOf(BlockState state) {
		if (state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL))
			return state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
		return state.is(PASSIVE_BOILER_HEATERS) && BlockHelper.isNotUnheated(state) ? HeatLevel.SMOULDERING
			: HeatLevel.NONE;
	}

	public HeatLevel getHeatLevel() {
		if (cachedHeatLevel == null) {
			if (level == null)
				return HeatLevel.NONE;
			cachedHeatLevel = getHeatLevelOf(level.getBlockState(worldPosition.below()));
		}
		return cachedHeatLevel;
	}

	public void notifyChangeOfContents() {
		contentsChanged = true;
	}

	public FilteringBehaviour getFilter() {
		return filtering;
	}

	public SmartInventory getInputInventory() {
		return inputInventory;
	}

	public SmartInventory getOutputInventory() {
		return outputInventory;
	}

	public boolean canContinueProcessing() {
		return spoutputBuffer.isEmpty() && spoutputFluidBuffer.isEmpty();
	}

	public boolean acceptOutputs(List<ItemStack> outputItems, List<FluidStack> outputFluids, boolean simulate) {
		outputInventory.allowInsertion();
		outputTank.allowInsertion();
		boolean acceptOutputsInner = acceptOutputsInner(outputItems, outputFluids, simulate);
		outputInventory.forbidInsertion();
		outputTank.forbidInsertion();
		return acceptOutputsInner;
	}

	private boolean acceptOutputsInner(List<ItemStack> outputItems, List<FluidStack> outputFluids, boolean simulate) {
		BlockState blockState = getBlockState();
		if (!(blockState.getBlock() instanceof BasinBlock))
			return false;

		Direction direction = blockState.getValue(BasinBlock.FACING);
		if (direction != Direction.DOWN) {
			BlockPos targetPos = worldPosition.below()
				.relative(direction);
			ResourceHandler<ItemResource> targetInv =
				level.getCapability(Capabilities.Item.BLOCK, targetPos, direction.getOpposite());
			ResourceHandler<FluidResource> targetTank =
				level.getCapability(Capabilities.Fluid.BLOCK, targetPos, direction.getOpposite());
			boolean externalTankNotPresent = targetTank == null;

			if (!outputItems.isEmpty() && targetInv == null)
				return false;
			if (!outputFluids.isEmpty() && externalTankNotPresent) {
				targetTank = outputTank.getCapability();
				if (targetTank == null)
					return false;
				if (!acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank))
					return false;
			}

			if (simulate)
				return true;
			for (ItemStack itemStack : outputItems)
				if (!itemStack.isEmpty())
					spoutputBuffer.add(itemStack.copy());
			if (!externalTankNotPresent)
				for (FluidStack fluidStack : outputFluids)
					spoutputFluidBuffer.add(fluidStack.copy());
			return true;
		}

		ResourceHandler<ItemResource> targetInv = outputInventory;
		ResourceHandler<FluidResource> targetTank = outputTank.getCapability();

		if (!acceptItemOutputsIntoBasin(outputItems, simulate, targetInv))
			return false;
		if (outputFluids.isEmpty())
			return true;
		if (targetTank == null)
			return false;
		return acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank);
	}

	private boolean acceptFluidOutputsIntoBasin(List<FluidStack> outputFluids, boolean simulate,
		ResourceHandler<FluidResource> targetTank) {
		for (FluidStack fluidStack : outputFluids)
			if (FluidHelper.fill(targetTank, fluidStack, simulate) != fluidStack.getAmount())
				return false;
		return true;
	}

	private boolean acceptItemOutputsIntoBasin(List<ItemStack> outputItems, boolean simulate,
		ResourceHandler<ItemResource> targetInv) {
		for (ItemStack itemStack : outputItems)
			if (!ItemUtil.insertItemReturnRemaining(targetInv, itemStack.copy(), simulate, null)
				.isEmpty())
				return false;
		return true;
	}

	public Couple<SmartFluidTankBehaviour> getTanks() {
		return tanks;
	}

	public Couple<SmartInventory> getInvs() {
		return invs;
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		CreateLang.translate("gui.goggles.basin_contents")
			.forGoggles(tooltip);

		boolean isEmpty = true;

		for (int i = 0; i < itemCapability.size(); i++) {
			ItemStack stackInSlot = itemCapability.getResource(i)
				.toStack(itemCapability.getAmountAsInt(i));
			if (stackInSlot.isEmpty())
				continue;
			CreateLang.text("")
				.add(stackInSlot.getHoverName()
					.copy()
					.withStyle(ChatFormatting.GRAY))
				.add(CreateLang.text(" x" + stackInSlot.getCount())
					.style(ChatFormatting.GREEN))
				.forGoggles(tooltip, 1);
			isEmpty = false;
		}

		for (int i = 0; i < fluidCapability.size(); i++) {
			FluidStack fluidStack = fluidCapability.getResource(i)
				.toStack(fluidCapability.getAmountAsInt(i));
			if (fluidStack.isEmpty())
				continue;
			CreateLang.text("")
				.add(fluidStack.getHoverName()
					.copy()
					.withStyle(ChatFormatting.GRAY))
				.add(CreateLang.text(" ")
					.add(CreateLang.number(fluidStack.getAmount()))
					.add(CreateLang.translate("generic.unit.millibuckets"))
					.style(ChatFormatting.BLUE))
				.forGoggles(tooltip, 1);
			isEmpty = false;
		}

		if (isEmpty)
			tooltip.removeLast();

		return true;
	}


	static class BasinValueBox extends ValueBoxTransform.Sided {

		@Override
		protected Vec3 getSouthLocation() {
			return voxelSpace(8, 12, 16.05);
		}

		@Override
		public boolean isSideActive(BlockState state, Direction direction) {
			return direction.getAxis()
				.isHorizontal();
		}

	}
}
