package com.simibubi.create.content.redstone.thresholdSwitch;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;
import com.simibubi.create.content.redstone.FilteredDetectorFilterSlot;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.CapManipulationBehaviourBase.InterfaceProvider;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.TankManipulationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryTrackerBehaviour;
import net.createmod.catnip.api.math.BlockFace;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ticks.TickPriority;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class ThresholdSwitchBlockEntity extends SmartBlockEntity implements Clearable {
	public int onWhenAbove;
	public int offWhenBelow;

	public int currentMinLevel;
	public int currentLevel;
	public int currentMaxLevel;
	public boolean inStacks;

	private boolean redstoneState;
	private boolean inverted;
	private boolean poweredAfterDelay;

	private FilteringBehaviour filtering;
	private InvManipulationBehaviour observedInventory;
	private TankManipulationBehaviour observedTank;
	private VersionedInventoryTrackerBehaviour invVersionTracker;


	public ThresholdSwitchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		onWhenAbove = 128;
		offWhenBelow = 64;
		currentLevel = -1;
		redstoneState = false;
		inverted = false;
		poweredAfterDelay = false;
		setLazyTickRate(10);
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		onWhenAbove = compound.getIntOr("OnAboveAmount", 0);
		offWhenBelow = compound.getIntOr("OffBelowAmount", 0);
		currentLevel = compound.getIntOr("CurrentAmount", 0);
		currentMinLevel = compound.getIntOr("CurrentMinAmount", 0);
		currentMaxLevel = compound.getIntOr("CurrentMaxAmount", 0);
		inStacks = compound.getBooleanOr("InStacks", false);
		redstoneState = compound.getBooleanOr("Powered", false);
		inverted = compound.getBooleanOr("Inverted", false);
		poweredAfterDelay = compound.getBooleanOr("PoweredAfterDelay", false);
		super.read(compound, clientPacket);
		invVersionTracker.reset();
	}

	protected void writeCommon(ValueOutput compound) {
		compound.putInt("OnAboveAmount", onWhenAbove);
		compound.putInt("OffBelowAmount", offWhenBelow);
		compound.putBoolean("Inverted", inverted);
	}

	@Override
	public void write(ValueOutput compound, boolean clientPacket) {
		writeCommon(compound);
		compound.putInt("CurrentAmount", currentLevel);
		compound.putInt("CurrentMinAmount", currentMinLevel);
		compound.putInt("CurrentMaxAmount", currentMaxLevel);
		compound.putBoolean("InStacks", inStacks);
		compound.putBoolean("Powered", redstoneState);
		compound.putBoolean("PoweredAfterDelay", poweredAfterDelay);
		super.write(compound, clientPacket);
	}


	public int getMinLevel() {
		return currentMinLevel;
	}

	public int getStockLevel() {
		return currentLevel;
	}

	public int getMaxLevel() {
		return currentMaxLevel;
	}

	public void updateCurrentLevel() {
		boolean changed = false;
		int prevLevel = currentLevel;
		int prevMaxLevel = currentMaxLevel;

		BlockPos target = getTargetPos();
		BlockEntity targetBlockEntity = level.getBlockEntity(target);

		observedInventory.findNewCapability();
		observedTank.findNewCapability();

		if (targetBlockEntity instanceof ThresholdSwitchObservable observable) {
			invVersionTracker.reset();
			currentMinLevel = observable.getMinValue();
			currentLevel = observable.getCurrentValue();
			currentMaxLevel = observable.getMaxValue();


		} else if (observedInventory.hasInventory() || observedTank.hasInventory()) {
			currentMinLevel = 0;
			currentLevel = 0;
			currentMaxLevel = 0;

			if (observedInventory.hasInventory()) {

				ResourceHandler<ItemResource> inv = observedInventory.getInventory();
				if (invVersionTracker.stillWaiting(inv)) {
					currentLevel = prevLevel;
					currentMaxLevel = prevMaxLevel;

				} else {
					invVersionTracker.awaitNewVersion(inv);
					for (int slot = 0; slot < inv.size(); slot++) {
						ItemResource resource = inv.getResource(slot);
						ItemStack stackInSlot = resource.toStack((int) Math.min(Integer.MAX_VALUE, inv.getAmountAsLong(slot)));

						long space = Math.min(stackInSlot.getOrDefault(DataComponents.MAX_STACK_SIZE, Item.DEFAULT_MAX_STACK_SIZE),
							inv.getCapacityAsLong(slot, resource));

						int count = stackInSlot.getCount();
						if (space == 0)
							continue;

						currentMaxLevel += space;
						if (filtering.test(stackInSlot))
							currentLevel += count;
					}
				}
			} else
				invVersionTracker.reset();

			if (observedTank.hasInventory()) {
				ResourceHandler<FluidResource> tank = observedTank.getInventory();
				for (int slot = 0; slot < tank.size(); slot++) {
					FluidResource resource = tank.getResource(slot);
					FluidStack stackInSlot = resource.toStack((int) Math.min(Integer.MAX_VALUE, tank.getAmountAsLong(slot)));
					int space = (int) Math.min(Integer.MAX_VALUE, tank.getCapacityAsLong(slot, resource));
					int count = stackInSlot.getAmount();
					if (space == 0)
						continue;

					currentMaxLevel += space;
					if (filtering.test(stackInSlot))
						currentLevel += count;
				}
			}

		} else {
			invVersionTracker.reset();
			currentMinLevel = -1;
			currentMaxLevel = -1;
			if (currentLevel == -1)
				return;

			level.setBlock(worldPosition, getBlockState().setValue(ThresholdSwitchBlock.LEVEL, 0), Block.UPDATE_ALL);
			currentLevel = -1;
			redstoneState = false;
			sendData();
			scheduleBlockTick();
			return;
		}

		currentLevel = Mth.clamp(currentLevel, currentMinLevel, currentMaxLevel);
		changed = currentLevel != prevLevel;

		boolean previouslyPowered = redstoneState;
		if (redstoneState && currentLevel <= offWhenBelow)
			redstoneState = false;
		else if (!redstoneState && currentLevel >= onWhenAbove)
			redstoneState = true;
		boolean update = previouslyPowered != redstoneState;

		int displayLevel = 0;
		float normedLevel = (float) (currentLevel - currentMinLevel) / (currentMaxLevel - currentMinLevel);
		if (currentLevel > 0)
			displayLevel = (int) (1 + normedLevel * 4);
		level.setBlock(worldPosition, getBlockState().setValue(ThresholdSwitchBlock.LEVEL, displayLevel),
			update ? 3 : 2);

		if (update)
			scheduleBlockTick();

		if (changed || update) {
			DisplayLinkBlock.notifyGatherers(level, worldPosition);
			notifyUpdate();
		}
	}

	private boolean isSuitableInventory(BlockEntity be) {
		return be != null && !(level.getCapability(Capabilities.Item.BLOCK, be.getBlockPos(), null, be, null) instanceof ProcessingInventory);
	}

	private BlockPos getTargetPos() {
		return worldPosition.relative(ThresholdSwitchBlock.getTargetDirection(getBlockState()));
	}

	public ItemStack getDisplayItemForScreen() {
		BlockPos target = getTargetPos();
		return new ItemStack(level.getBlockState(target)
			.getBlock());
	}

	public static enum ThresholdType {
		UNSUPPORTED, ITEM, FLUID, CUSTOM;
	}

	public MutableComponent format(int value, boolean stacks) {
		ThresholdType type = getTypeOfCurrentTarget();
		if (type == ThresholdType.CUSTOM)
			if (level.getBlockEntity(getTargetPos()) instanceof ThresholdSwitchObservable tso)
				return tso.format(value);

		String suffix = type == ThresholdType.ITEM
			? stacks ? "schedule.condition.threshold.stacks" : "schedule.condition.threshold.items"
			: "schedule.condition.threshold.buckets";
		return CreateLang.text(value + " ")
			.add(CreateLang.translate(suffix))
			.component();
	}

	public ThresholdType getTypeOfCurrentTarget() {
		if (observedInventory.hasInventory())
			return ThresholdType.ITEM;
		if (observedTank.hasInventory())
			return ThresholdType.FLUID;
		if (level.getBlockEntity(getTargetPos()) instanceof ThresholdSwitchObservable)
			return ThresholdType.CUSTOM;
		return ThresholdType.UNSUPPORTED;
	}

	protected void scheduleBlockTick() {
		Block block = getBlockState().getBlock();
		if (!level.getBlockTicks()
			.hasScheduledTick(worldPosition, block))
			level.scheduleTick(worldPosition, block, 2, TickPriority.NORMAL);
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (level.isClientSide())
			return;
		updateCurrentLevel();
	}

	@Override
	public void clearContent() {
		filtering.setFilter(ItemStack.EMPTY);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours
			.add(filtering = new FilteringBehaviour(this, new FilteredDetectorFilterSlot(true)).withCallback($ -> {
				this.updateCurrentLevel();
				invVersionTracker.reset();
			}));

		behaviours.add(invVersionTracker = new VersionedInventoryTrackerBehaviour(this));

		InterfaceProvider towardBlockFacing =
			(w, p, s) -> new BlockFace(p, DirectedDirectionalBlock.getTargetDirection(s));

		behaviours.add(observedInventory = new InvManipulationBehaviour(this, towardBlockFacing).bypassSidedness()
			.withFilter(this::isSuitableInventory));
		behaviours.add(observedTank = new TankManipulationBehaviour(this, towardBlockFacing).bypassSidedness());
	}

	public float getLevelForDisplay() {
		return currentLevel == -1 ? 0 : currentLevel;
	}

	public boolean getState() {
		return redstoneState;
	}

	public boolean shouldBePowered() {
		return inverted != redstoneState;
	}

	public void updatePowerAfterDelay() {
		poweredAfterDelay = shouldBePowered();
		level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
		sendData();
	}

	public boolean isPowered() {
		return poweredAfterDelay;
	}

	public boolean isInverted() {
		return inverted;
	}

	public void setInverted(boolean inverted) {
		if (inverted == this.inverted)
			return;
		this.inverted = inverted;
		updatePowerAfterDelay();
	}

	@Override
	public void writeSafe(ValueOutput output) {
		super.writeSafe(output);
		writeCommon(output);
	}

}
