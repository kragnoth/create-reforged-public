package com.simibubi.create.content.schematics.cannon;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity.CasingType;
import com.simibubi.create.content.kinetics.belt.BeltPart;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.kinetics.simpleRelays.ShaftBlock;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.ItemHelper.ExtractionCountMode;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.api.data.Iterate;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class SchematicannonBlockEntity extends SmartBlockEntity implements MenuProvider, Clearable {
	public static final int NEIGHBOUR_CHECKING = 100;
	public static final int MAX_ANCHOR_DISTANCE = 256;

	private static final Identifier CREATIVE_CRATE = Create.asResource("creative_crate");

	public SchematicannonInventory inventory;

	public boolean sendUpdate;
	public boolean dontUpdateChecklist;
	public int neighbourCheckCooldown;

	public SchematicPrinter printer;
	public ItemStack missingItem;
	public boolean positionNotLoaded;
	public boolean hasCreativeCrate;
	private int printerCooldown;
	private int skipsLeft;
	private boolean blockSkipped;
	private boolean inventoriesChanged;
	private final Map<Direction, BlockCapabilityCache<ResourceHandler<ItemResource>, @Nullable Direction>> inventoryCaches =
		new EnumMap<>(Direction.class);

	public BlockPos previousTarget;
	public LinkedHashSet<ResourceHandler<ItemResource>> attachedInventories;
	public List<LaunchedItem> flyingBlocks;
	public MaterialChecklist checklist;

	public int remainingFuel;
	public float bookPrintingProgress;
	public float schematicProgress;
	public String statusMsg;
	public State state;
	public int blocksPlaced;
	public int blocksToPlace;

	public int replaceMode;
	public boolean skipMissing;
	public boolean replaceBlockEntities;

	public boolean firstRenderTick;
	public float defaultYaw;

	public SchematicannonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		setLazyTickRate(30);
		attachedInventories = new LinkedHashSet<>();
		flyingBlocks = new LinkedList<>();
		inventory = new SchematicannonInventory(this);
		statusMsg = "idle";
		this.state = State.STOPPED;
		replaceMode = 2;
		checklist = new MaterialChecklist();
		printer = new SchematicPrinter();
	}

	public void findInventories() {
		hasCreativeCrate = false;
		inventoriesChanged = false;
		attachedInventories.clear();
		for (Direction facing : Iterate.directions) {

			if (!level.isLoaded(worldPosition.relative(facing)))
				continue;

			if (isCreativeCrate(level.getBlockState(worldPosition.relative(facing))))
				hasCreativeCrate = true;

			BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(facing));
			if (blockEntity != null) {
				ResourceHandler<ItemResource> capability = inventoryAt(facing);
				if (capability != null) {
					attachedInventories.add(capability);
				}
			}
		}
	}

	private @Nullable ResourceHandler<ItemResource> inventoryAt(Direction facing) {
		BlockPos pos = worldPosition.relative(facing);
		if (isRemoved() || !(level instanceof ServerLevel serverLevel))
			return level.getCapability(Capabilities.Item.BLOCK, pos, facing.getOpposite());
		return inventoryCaches.computeIfAbsent(facing,
			side -> BlockCapabilityCache.create(Capabilities.Item.BLOCK, serverLevel, pos, side.getOpposite(),
				() -> !isRemoved(), () -> inventoriesChanged = true))
			.getCapability();
	}

	private static boolean isCreativeCrate(BlockState state) {
		return BuiltInRegistries.BLOCK.getKey(state.getBlock())
			.equals(CREATIVE_CRATE);
	}

	@Override
	public void destroy() {
		super.destroy();
		if (level != null)
			Containers.dropContents(level, worldPosition, inventory);
	}

	@Override
	public void clearContent() {
		inventory.clearContent();
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		if (!clientPacket) {
			inventory.getItems()
				.clear();
			ContainerHelper.loadAllItems(compound.childOrEmpty("Inventory"), inventory.getItems());
		}

		statusMsg = compound.getStringOr("Status", "");
		schematicProgress = compound.getFloatOr("Progress", 0);
		bookPrintingProgress = compound.getFloatOr("PaperProgress", 0);
		remainingFuel = compound.getIntOr("RemainingFuel", 0);
		String stateString = compound.getStringOr("State", "");
		state = stateString.isEmpty() ? State.STOPPED : State.valueOf(stateString);
		blocksPlaced = compound.getIntOr("AmountPlaced", 0);
		blocksToPlace = compound.getIntOr("AmountToPlace", 0);

		missingItem = compound.read("MissingItem", ItemStack.OPTIONAL_CODEC)
			.filter(stack -> !stack.isEmpty())
			.orElse(null);

		SchematicannonOptions options = compound.read("Options", SchematicannonOptions.CODEC)
			.orElse(new SchematicannonOptions(2, false, false));
		replaceMode = options.replaceMode;
		skipMissing = options.skipMissing;
		replaceBlockEntities = options.replaceBlockEntities;

		compound.read("Printer", CompoundTag.CODEC)
			.ifPresent(tag -> printer.fromTag(tag, clientPacket));
		readFlyingBlocks(compound);

		defaultYaw = compound.getFloatOr("DefaultYaw", 0);

		super.read(compound, clientPacket);
	}

	protected void readFlyingBlocks(ValueInput compound) {
		List<LaunchedItem> read = compound.childrenListOrEmpty("FlyingBlocks")
			.stream()
			.map(LaunchedItem::read)
			.toList();
		if (read.isEmpty())
			flyingBlocks.clear();

		boolean pastDead = false;

		for (int i = 0; i < read.size(); i++) {
			LaunchedItem launched = read.get(i);
			BlockPos readBlockPos = launched.target;

			if (level == null || !level.isClientSide()) {
				flyingBlocks.add(launched);
				continue;
			}

			while (!pastDead && !flyingBlocks.isEmpty() && !flyingBlocks.get(0).target.equals(readBlockPos)) {
				flyingBlocks.remove(0);
			}

			pastDead = true;

			if (i >= flyingBlocks.size()) {
				flyingBlocks.add(launched);
				continue;
			}

		}
	}

	@Override
	public void write(ValueOutput compound, boolean clientPacket) {
		if (!clientPacket) {
			ContainerHelper.saveAllItems(compound.child("Inventory"), inventory.getItems());
			if (state == State.RUNNING) {
				compound.putBoolean("Running", true);
			}
		}

		compound.putFloat("Progress", schematicProgress);
		compound.putFloat("PaperProgress", bookPrintingProgress);
		compound.putInt("RemainingFuel", remainingFuel);
		compound.putString("Status", statusMsg);
		compound.putString("State", state.name());
		compound.putInt("AmountPlaced", blocksPlaced);
		compound.putInt("AmountToPlace", blocksToPlace);

		if (missingItem != null)
			compound.store("MissingItem", ItemStack.OPTIONAL_CODEC, missingItem);

		compound.store("Options", SchematicannonOptions.CODEC,
			new SchematicannonOptions(replaceMode, skipMissing, replaceBlockEntities));

		CompoundTag printerData = new CompoundTag();
		printer.write(printerData, clientPacket);
		compound.store("Printer", CompoundTag.CODEC, printerData);

		ValueOutput.ValueOutputList flying = compound.childrenList("FlyingBlocks");
		for (LaunchedItem b : flyingBlocks)
			if (clientPacket)
				b.writeForClient(flying.addChild());
			else
				b.write(flying.addChild());

		compound.putFloat("DefaultYaw", defaultYaw);

		super.write(compound, clientPacket);
	}

	@Override
	public void tick() {
		super.tick();

		if (inventoriesChanged || state != State.STOPPED && neighbourCheckCooldown-- <= 0) {
			neighbourCheckCooldown = NEIGHBOUR_CHECKING;
			findInventories();
		}

		firstRenderTick = true;
		previousTarget = printer.getCurrentTarget();
		tickFlyingBlocks();

		if (level.isClientSide())
			return;

		tickPaperPrinter();
		refillFuelIfPossible();

		skipsLeft = 1000;
		blockSkipped = true;

		while (blockSkipped && skipsLeft-- > 0)
			tickPrinter();

		schematicProgress = 0;
		if (blocksToPlace > 0)
			schematicProgress = (float) blocksPlaced / blocksToPlace;

		if (sendUpdate) {
			sendUpdate = false;
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 6);
		}
	}

	protected void tickPrinter() {
		ItemStack blueprint = inventory.getItem(0);
		blockSkipped = false;

		if (blueprint.isEmpty() && !statusMsg.equals("idle") && inventory.getItem(1)
			.isEmpty()) {
			state = State.STOPPED;
			statusMsg = "idle";
			sendUpdate = true;
			return;
		}

		if (state == State.STOPPED) {
			if (printer.isLoaded())
				resetPrinter();
			return;
		}

		if (state == State.PAUSED && !positionNotLoaded && missingItem == null && remainingFuel > 0)
			return;

		if (!printer.isLoaded()) {
			initializePrinter(blueprint);
			return;
		}

		if (printerCooldown > 0) {
			printerCooldown--;
			return;
		}

		if (remainingFuel <= 0 && !hasCreativeCrate) {
			refillFuelIfPossible();
			if (remainingFuel <= 0) {
				state = State.PAUSED;
				statusMsg = "noGunpowder";
				sendUpdate = true;
				return;
			}
		}

		if (hasCreativeCrate) {
			remainingFuel = 0;
			if (missingItem != null) {
				missingItem = null;
				state = State.RUNNING;
			}
		}

		if (missingItem == null && !positionNotLoaded) {
			if (!printer.advanceCurrentPos()) {
				finishedPrinting();
				return;
			}
			sendUpdate = true;
		}

		if (!getLevel().isLoaded(printer.getCurrentTarget())) {
			positionNotLoaded = true;
			statusMsg = "targetNotLoaded";
			state = State.PAUSED;
			return;
		} else {
			if (positionNotLoaded) {
				positionNotLoaded = false;
				state = State.RUNNING;
			}
		}

		ItemRequirement requirement = printer.shouldPlaceCurrent(level, this::shouldPlace)
			? printer.getCurrentRequirement() : ItemRequirement.INVALID;
		if (requirement.isInvalid()) {
			sendUpdate = !statusMsg.equals("searching");
			statusMsg = "searching";
			blockSkipped = true;
			return;
		}

		List<ItemRequirement.StackRequirement> requiredItems = requirement.getRequiredItems();
		if (!requirement.isEmpty()) {
			ItemRequirement.StackRequirement missing = takeRequirements(requiredItems);
			if (missing != null) {
				if (skipMissing) {
					statusMsg = "skipping";
					blockSkipped = true;
					if (missingItem != null) {
						missingItem = null;
						state = State.RUNNING;
					}
					return;
				}

				missingItem = missing.stack;
				state = State.PAUSED;
				statusMsg = "missingBlock";
				return;
			}
		}

		state = State.RUNNING;
		ItemStack icon = requirement.isEmpty() || requiredItems.isEmpty() ? ItemStack.EMPTY : requiredItems.get(0).stack;
		printer.handleCurrentTarget((target, blockState, blockEntity) -> {
			statusMsg = blockState.getBlock() != Blocks.AIR ? "placing" : "clearing";
			launchBlockOrBelt(target, icon, blockState, blockEntity);
		}, (target, entity) -> {
			statusMsg = "placing";
			launchEntity(target, icon, entity);
		});

		printerCooldown = AllConfigs.schematicannonDelay();
		remainingFuel -= 1;
		sendUpdate = true;
		missingItem = null;
	}

	public int getShotsPerGunpowder() {
		return hasCreativeCrate ? 0 : AllConfigs.schematicannonShotsPerGunpowder();
	}

	protected void initializePrinter(ItemStack blueprint) {
		if (!blueprint.has(AllDataComponents.SCHEMATIC_ANCHOR)) {
			state = State.STOPPED;
			statusMsg = "schematicInvalid";
			sendUpdate = true;
			return;
		}

		if (!blueprint.getOrDefault(AllDataComponents.SCHEMATIC_DEPLOYED, false)) {
			state = State.STOPPED;
			statusMsg = "schematicNotPlaced";
			sendUpdate = true;
			return;
		}

		printer.loadSchematic(blueprint, level, true);

		if (printer.isErrored()) {
			state = State.STOPPED;
			statusMsg = "schematicErrored";
			inventory.setItem(0, ItemStack.EMPTY);
			inventory.setItem(1, new ItemStack(AllItems.EMPTY_SCHEMATIC.get()));
			printer.resetSchematic();
			sendUpdate = true;
			return;
		}

		if (printer.isWorldEmpty()) {
			state = State.STOPPED;
			statusMsg = "schematicExpired";
			inventory.setItem(0, ItemStack.EMPTY);
			inventory.setItem(1, new ItemStack(AllItems.EMPTY_SCHEMATIC.get()));
			printer.resetSchematic();
			sendUpdate = true;
			return;
		}

		if (!printer.getAnchor()
			.closerThan(getBlockPos(), MAX_ANCHOR_DISTANCE)) {
			state = State.STOPPED;
			statusMsg = "targetOutsideRange";
			printer.resetSchematic();
			sendUpdate = true;
			return;
		}

		state = State.PAUSED;
		statusMsg = "ready";
		updateChecklist();
		sendUpdate = true;
		blocksToPlace += blocksPlaced;
	}

	protected ItemStack getItemForBlock(BlockState blockState) {
		Item item = BlockItem.BY_BLOCK.getOrDefault(blockState.getBlock(), Items.AIR);
		return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
	}

	private ItemRequirement.@Nullable StackRequirement takeRequirements(
		List<ItemRequirement.StackRequirement> requirements) {
		try (Transaction transaction = Transaction.openRoot()) {
			for (ItemRequirement.StackRequirement required : requirements)
				if (!grabItemsFromAttachedInventories(required, transaction))
					return required;
			transaction.commit();
		}
		return null;
	}

	protected boolean grabItemsFromAttachedInventories(ItemRequirement.StackRequirement required, boolean simulate) {
		try (Transaction transaction = Transaction.openRoot()) {
			if (!grabItemsFromAttachedInventories(required, transaction))
				return false;
			if (!simulate)
				transaction.commit();
		}
		return true;
	}

	private boolean grabItemsFromAttachedInventories(ItemRequirement.StackRequirement required,
		TransactionContext transaction) {
		if (hasCreativeCrate)
			return true;

		if (required.usage == ItemUseType.DAMAGE) {
			for (ResourceHandler<ItemResource> cap : attachedInventories)
				for (int slot = 0; slot < cap.size(); slot++)
					if (damageItem(cap, slot, required, transaction))
						return true;
			return false;
		}

		int needed = required.stack.getCount();
		for (ResourceHandler<ItemResource> cap : attachedInventories) {
			needed -= ItemHelper.extract(cap, required::matches, ExtractionCountMode.UPTO, needed, transaction)
				.getCount();
			if (needed <= 0)
				return true;
		}
		return needed <= 0;
	}

	private static boolean damageItem(ResourceHandler<ItemResource> cap, int slot,
		ItemRequirement.StackRequirement required, TransactionContext transaction) {
		ItemResource resource = cap.getResource(slot);
		if (resource.isEmpty())
			return false;
		ItemStack stack = resource.toStack();
		if (!required.matches(stack) || !stack.isDamageableItem())
			return false;
		try (Transaction tx = Transaction.open(transaction)) {
			if (cap.extract(slot, resource, 1, tx) != 1)
				return false;
			stack.setDamageValue(stack.getDamageValue() + 1);
			if (stack.getDamageValue() < stack.getMaxDamage()) {
				ItemResource damaged = ItemResource.of(stack);
				if (cap.insert(slot, damaged, 1, tx) != 1 && cap.insert(damaged, 1, tx) != 1)
					return false;
			}
			tx.commit();
		}
		return true;
	}

	public void finishedPrinting() {
		if (replaceMode == ConfigureSchematicannonPacket.Option.REPLACE_EMPTY.ordinal())
			printer.sendBlockUpdates(level);
		inventory.setItem(0, ItemStack.EMPTY);
		inventory.setItem(1, new ItemStack(AllItems.EMPTY_SCHEMATIC.get(), inventory.getItem(1)
			.getCount() + 1));
		state = State.STOPPED;
		statusMsg = "finished";
		resetPrinter();
		level.playSound(null, worldPosition, AllSoundEvents.SCHEMATICANNON_FINISH.get(), SoundSource.BLOCKS, 1, .7f);
		sendUpdate = true;
	}

	protected void resetPrinter() {
		printer.resetSchematic();
		missingItem = null;
		sendUpdate = true;
		schematicProgress = 0;
		blocksPlaced = 0;
		blocksToPlace = 0;
	}

	protected boolean shouldPlace(BlockPos pos, BlockState state, BlockEntity be, BlockState toReplace,
		BlockState toReplaceOther, boolean isNormalCube) {
		if (pos.closerThan(getBlockPos(), 2f))
			return false;
		if (!replaceBlockEntities
			&& (toReplace.hasBlockEntity() || (toReplaceOther != null && toReplaceOther.hasBlockEntity())))
			return false;

		if (shouldIgnoreBlockState(state, be))
			return false;

		boolean placingAir = state.isAir();

		if (replaceMode == 3)
			return true;
		if (replaceMode == 2 && !placingAir)
			return true;
		if (replaceMode == 1 && (isNormalCube || (!toReplace.isRedstoneConductor(level, pos)
			&& (toReplaceOther == null || !toReplaceOther.isRedstoneConductor(level, pos)))) && !placingAir)
			return true;
		if (replaceMode == 0 && !toReplace.isRedstoneConductor(level, pos)
			&& (toReplaceOther == null || !toReplaceOther.isRedstoneConductor(level, pos)) && !placingAir)
			return true;

		return false;
	}

	protected boolean shouldIgnoreBlockState(BlockState state, BlockEntity be) {
		if (state.getBlock() == Blocks.STRUCTURE_VOID)
			return true;

		ItemRequirement requirement = ItemRequirement.of(state, be);
		if (requirement.isEmpty())
			return false;
		if (requirement.isInvalid())
			return false;

		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
			&& state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER)
			return true;
		if (state.hasProperty(BlockStateProperties.BED_PART)
			&& state.getValue(BlockStateProperties.BED_PART) == BedPart.HEAD)
			return true;
		if (state.getBlock() instanceof PistonHeadBlock)
			return true;
		if (state.is(AllBlocks.BELT.get()))
			return state.getValue(BeltBlock.PART) == BeltPart.MIDDLE;

		return false;
	}

	protected void tickFlyingBlocks() {
		List<LaunchedItem> toRemove = new LinkedList<>();
		for (LaunchedItem b : flyingBlocks)
			if (b.update(level))
				toRemove.add(b);
		flyingBlocks.removeAll(toRemove);
	}

	private static boolean takeGunpowder(ResourceHandler<ItemResource> inventory) {
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemResource resource = inventory.getResource(slot);
			if (!resource.is(Items.GUNPOWDER))
				continue;
			try (Transaction transaction = Transaction.openRoot()) {
				if (inventory.extract(slot, resource, 1, transaction) != 1)
					continue;
				transaction.commit();
				return true;
			}
		}
		return false;
	}

	protected void refillFuelIfPossible() {
		if (hasCreativeCrate)
			return;
		if (remainingFuel > getShotsPerGunpowder()) {
			remainingFuel = getShotsPerGunpowder();
			sendUpdate = true;
			return;
		}

		if (remainingFuel > 0)
			return;

		if (!inventory.getItem(4)
			.isEmpty())
			inventory.removeItem(4, 1);
		else {
			boolean externalGunpowderFound = false;
			for (ResourceHandler<ItemResource> cap : attachedInventories) {
				if (!takeGunpowder(cap))
					continue;
				externalGunpowderFound = true;
				break;
			}
			if (!externalGunpowderFound)
				return;
		}

		remainingFuel += getShotsPerGunpowder();
		if (statusMsg.equals("noGunpowder")) {
			if (blocksPlaced > 0)
				state = State.RUNNING;
			statusMsg = "ready";
		}
		sendUpdate = true;
	}

	protected void tickPaperPrinter() {
		int BookInput = 2;
		int BookOutput = 3;

		ItemStack blueprint = inventory.getItem(0);
		ItemStack paper = inventory.getItem(BookInput);
		ItemStack printed = inventory.getItem(BookOutput);
		boolean outputFull = !printed.isEmpty() && (printed.getCount() >= printed.getMaxStackSize()
			|| printed.is(AllBlocks.CLIPBOARD.asItem()) != paper.is(AllBlocks.CLIPBOARD.asItem()));

		if (printer.isErrored())
			return;

		if (!printer.isLoaded()) {
			if (!blueprint.isEmpty())
				initializePrinter(blueprint);
			return;
		}

		if (paper.isEmpty() || outputFull) {
			if (bookPrintingProgress != 0)
				sendUpdate = true;
			bookPrintingProgress = 0;
			dontUpdateChecklist = false;
			return;
		}

		if (bookPrintingProgress >= 1) {
			bookPrintingProgress = 0;

			if (!dontUpdateChecklist)
				updateChecklist();

			dontUpdateChecklist = true;
			ItemStack stack = paper.is(AllBlocks.CLIPBOARD.asItem()) ? checklist.createWrittenClipboard()
				: checklist.createWrittenBook();
			inventory.removeItem(BookInput, 1);
			stack.setCount(inventory.getItem(BookOutput)
				.getCount() + 1);
			inventory.setItem(BookOutput, stack);
			sendUpdate = true;
			return;
		}

		bookPrintingProgress += 0.05f;
		sendUpdate = true;
	}

	public static BlockState stripBeltIfNotLast(BlockState blockState) {
		BeltPart part = blockState.getValue(BeltBlock.PART);
		if (part == BeltPart.MIDDLE)
			return Blocks.AIR.defaultBlockState();

		boolean isLastSegment = false;
		Direction facing = blockState.getValue(BeltBlock.HORIZONTAL_FACING);
		BeltSlope slope = blockState.getValue(BeltBlock.SLOPE);
		boolean positive = facing.getAxisDirection() == AxisDirection.POSITIVE;
		boolean start = part == BeltPart.START;
		boolean end = part == BeltPart.END;

		switch (slope) {
		case DOWNWARD:
			isLastSegment = start;
			break;
		case UPWARD:
			isLastSegment = end;
			break;
		default:
			isLastSegment = positive && end || !positive && start;
		}
		if (isLastSegment)
			return blockState;

		return AllBlocks.SHAFT.get().defaultBlockState()
			.setValue(ShaftBlock.AXIS, slope == BeltSlope.SIDEWAYS ? Axis.Y
				: facing.getClockWise()
					.getAxis());
	}

	protected void launchBlockOrBelt(BlockPos target, ItemStack icon, BlockState blockState, BlockEntity blockEntity) {
		if (blockState.is(AllBlocks.BELT.get())) {
			blockState = stripBeltIfNotLast(blockState);
			if (blockEntity instanceof BeltBlockEntity bbe && blockState.is(AllBlocks.BELT.get())) {
				CasingType[] casings = new CasingType[bbe.beltLength];
				Arrays.fill(casings, CasingType.NONE);
				BlockPos currentPos = target;
				for (int i = 0; i < bbe.beltLength; i++) {
					BlockState currentState = bbe.getLevel()
						.getBlockState(currentPos);
					if (!(currentState.getBlock() instanceof BeltBlock))
						break;
					if (!(bbe.getLevel()
						.getBlockEntity(currentPos) instanceof BeltBlockEntity beltAtSegment))
						break;
					casings[i] = beltAtSegment.casing;
					currentPos = BeltBlock.nextSegmentPosition(currentState, currentPos,
						blockState.getValue(BeltBlock.PART) != BeltPart.END);
				}
				launchBelt(target, blockState, bbe.beltLength, casings);
			} else if (blockState != Blocks.AIR.defaultBlockState())
				launchBlock(target, icon, blockState, null);
			return;
		}

		CompoundTag data = BlockHelper.prepareBlockEntityData(level, blockState, blockEntity);
		launchBlock(target, icon, blockState, data);
	}

	protected void launchBelt(BlockPos target, BlockState state, int length, CasingType[] casings) {
		blocksPlaced++;
		ItemStack connector = new ItemStack(AllItems.BELT_CONNECTOR.get());
		flyingBlocks.add(new LaunchedItem.ForBelt(this.getBlockPos(), target, connector, state, casings));
		playFiringSound();
	}

	protected void launchBlock(BlockPos target, ItemStack stack, BlockState state, @Nullable CompoundTag data) {
		if (!state.isAir())
			blocksPlaced++;
		flyingBlocks.add(new LaunchedItem.ForBlockState(this.getBlockPos(), target, stack, state, data));
		playFiringSound();
	}

	protected void launchEntity(BlockPos target, ItemStack stack, Entity entity) {
		blocksPlaced++;
		flyingBlocks.add(new LaunchedItem.ForEntity(this.getBlockPos(), target, stack, entity));
		playFiringSound();
	}

	public void playFiringSound() {
		level.playSound(null, worldPosition, AllSoundEvents.SCHEMATICANNON_LAUNCH_BLOCK.get(), SoundSource.BLOCKS, .1f, 1.1f);
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
		return SchematicannonMenu.create(id, inv, this);
	}

	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("gui.schematicannon.title");
	}

	public void updateChecklist() {
		checklist.required.clear();
		checklist.damageRequired.clear();
		checklist.blocksNotLoaded = false;

		if (printer.isLoaded() && !printer.isErrored()) {
			blocksToPlace = blocksPlaced;
			blocksToPlace += printer.markAllBlockRequirements(checklist, level, this::shouldPlace);
			printer.markAllEntityRequirements(checklist);
		}

		checklist.gathered.clear();
		findInventories();
		for (ResourceHandler<ItemResource> cap : attachedInventories) {
			for (int slot = 0; slot < cap.size(); slot++) {
				ItemResource resource = cap.getResource(slot);
				int amount = cap.getAmountAsInt(slot);
				if (resource.isEmpty() || amount <= 0)
					continue;
				try (Transaction tx = Transaction.openRoot()) {
					if (cap.extract(slot, resource, 1, tx) == 0)
						continue;
				}
				checklist.collect(resource.toStack(amount));
			}
		}
		sendUpdate = true;
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	@Override
	public void lazyTick() {
		super.lazyTick();
		findInventories();
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter componentInput) {
		SchematicannonOptions options = componentInput.getOrDefault(AllDataComponents.SCHEMATICANNON_OPTIONS,
				new SchematicannonOptions(2, true, false));
		replaceMode = options.replaceMode;
		skipMissing = options.skipMissing;
		replaceBlockEntities = options.replaceBlockEntities;
	}

	@Override
	protected void collectImplicitComponents(Builder components) {
		components.set(AllDataComponents.SCHEMATICANNON_OPTIONS,
			new SchematicannonOptions(replaceMode, skipMissing, replaceBlockEntities));
	}

	public enum State {
		STOPPED, PAUSED, RUNNING;
	}

	public record SchematicannonOptions(int replaceMode, boolean skipMissing, boolean replaceBlockEntities) {
		public static final Codec<SchematicannonOptions> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("replace_mode").forGetter(SchematicannonOptions::replaceMode),
				Codec.BOOL.fieldOf("skip_missing").forGetter(SchematicannonOptions::skipMissing),
				Codec.BOOL.fieldOf("replace_block_entities").forGetter(SchematicannonOptions::replaceBlockEntities)
		).apply(i, SchematicannonOptions::new));

		public static final StreamCodec<ByteBuf, SchematicannonOptions> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.INT, SchematicannonOptions::replaceMode,
				ByteBufCodecs.BOOL, SchematicannonOptions::skipMissing,
				ByteBufCodecs.BOOL, SchematicannonOptions::replaceBlockEntities,
				SchematicannonOptions::new
		);
	}
}
