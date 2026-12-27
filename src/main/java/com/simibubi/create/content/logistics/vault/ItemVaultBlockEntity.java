package com.simibubi.create.content.logistics.vault;

import net.createmod.catnip.api.level.wrapper.SchematicLevel;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventory;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.SectionPos;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class ItemVaultBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Inventory, Clearable {

	protected class VaultInventory extends ItemStacksResourceHandler {
		private int version;
		private @Nullable CombinedVaultInventory usedBy;

		VaultInventory(int slots) {
			super(slots);
		}

		@Override
		public void deserialize(ValueInput input) {
			super.deserialize(input);
			version++;
		}

		@Override
		protected void onContentsChanged(int index, ItemStack previousContents) {
			super.onContentsChanged(index, previousContents);
			version++;
			if (level == null)
				return;
			updateComparators();
			level.blockEntityChanged(worldPosition);
		}

		private void dropHandler() {
			usedBy = null;
			if (level != null)
				level.invalidateCapabilities(worldPosition);
		}

		void clear() {
			for (int i = 0; i < size(); i++)
				if (!getResource(i).isEmpty())
					set(i, ItemResource.EMPTY, 0);
		}
	}

	private static class CombinedVaultInventory extends CombinedResourceHandler<ItemResource>
		implements VersionedInventory {

		private final int id = ID_GENERATOR.getAndIncrement();
		private final List<VaultInventory> parts;
		private final int slotsPerPart;
		private final ItemVaultBlockEntity owner;

		CombinedVaultInventory(ItemVaultBlockEntity owner, List<ResourceHandler<ItemResource>> handlers) {
			super(handlers);
			this.owner = owner;
			parts = new ArrayList<>(handlers.size());
			int slots = handlers.isEmpty() ? 0 : handlers.getFirst().size();
			for (ResourceHandler<ItemResource> handler : handlers) {
				if (handler.size() != slots)
					slots = 0;
				if (handler instanceof VaultInventory part) {
					parts.add(part);
					part.usedBy = this;
				}
			}
			slotsPerPart = slots;
		}

		private void discard() {
			if (owner.itemCapability == this)
				owner.itemCapability = null;
			for (VaultInventory part : parts)
				if (part.usedBy == this)
					part.dropHandler();
		}

		@Override
		protected int getHandlerIndex(int index) {
			if (slotsPerPart == 0 || index < 0 || index >= size())
				return super.getHandlerIndex(index);
			return index / slotsPerPart;
		}

		@Override
		public boolean canExtractFromEverySlot() {
			return true;
		}

		@Override
		public int getId() {
			return id;
		}

		@Override
		public int getVersion() {
			int version = 0;
			for (VaultInventory part : parts)
				version += part.version;
			return version;
		}
	}

	protected @Nullable ResourceHandler<ItemResource> itemCapability = null;

	protected VaultInventory inventory;
	protected @Nullable BlockPos controller;
	protected @Nullable BlockPos lastKnownPos;
	protected boolean updateConnectivity;
	protected int radius;
	protected int length;

	public ItemVaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inventory = new VaultInventory(AllConfigs.vaultCapacity());
		radius = 1;
		length = 1;
	}

	public com.simibubi.create.api.packager.InventoryIdentifier getInvId() {
		ItemVaultBlockEntity c = isController() ? this : getControllerBE();
		if (c == null)
			return new com.simibubi.create.api.packager.InventoryIdentifier.Single(worldPosition);
		boolean alongZ = ItemVaultBlock.getVaultBlockAxis(c.getBlockState()) == Axis.Z;
		BlockPos farCorner = alongZ ? c.worldPosition.offset(c.radius, c.radius, c.length)
			: c.worldPosition.offset(c.length, c.radius, c.radius);
		return new com.simibubi.create.api.packager.InventoryIdentifier.Bounds(
			net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(c.worldPosition, farCorner));
	}
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, AllBlockEntityTypes.ITEM_VAULT.get(),
			(be, context) -> be.getItemHandler());
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	protected void updateConnectivity() {
		updateConnectivity = false;
		if (level.isClientSide() && !isVirtual())
			return;
		if (!isController())
			return;
		ConnectivityHandler.formMulti(this);
	}

	protected void updateComparators() {
		ItemVaultBlockEntity controllerBE = getControllerBE();
		if (controllerBE == null)
			return;

		level.blockEntityChanged(controllerBE.worldPosition);

		BlockPos pos = controllerBE.getBlockPos();

		int radius = controllerBE.radius;
		int length = controllerBE.length;

		Axis axis = controllerBE.getMainConnectionAxis();

		int zMax = (axis == Axis.X ? radius : length);
		int xMax = (axis == Axis.Z ? radius : length);

		MutableBlockPos updatePos = new MutableBlockPos();
		MutableBlockPos provokingPos = new MutableBlockPos();

		for (int y = 0; y < radius; y++) {
			for (int z = 0; z < zMax; z++) {
				for (int x = 0; x < xMax; x++) {

					var sectionX = SectionPos.blockToSectionCoord(pos.getX() + x);
					var sectionZ = SectionPos.blockToSectionCoord(pos.getZ() + z);
					if (!level.hasChunk(sectionX, sectionZ)) {
						continue;
					}
					provokingPos.setWithOffset(pos, x, y, z);

					Block provokingBlock = level.getBlockState(provokingPos).getBlock();

					if (y == 0) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.DOWN);
					}
					if (y == radius - 1) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.UP);
					}
					if (z == 0) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.NORTH);
					}
					if (z == zMax - 1) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.SOUTH);
					}
					if (x == 0) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.WEST);
					}
					if (x == xMax - 1) {
						updateComaratorsInner(level, provokingBlock, provokingPos, updatePos, Direction.EAST);
					}
				}
			}
		}
	}

	private static void updateComaratorsInner(Level level, Block provokingBlock, BlockPos provokingPos, MutableBlockPos updatePos, Direction direction) {
		updatePos.setWithOffset(provokingPos, direction);

		var sectionX = SectionPos.blockToSectionCoord(updatePos.getX());
		var sectionZ = SectionPos.blockToSectionCoord(updatePos.getZ());
		if (!level.hasChunk(sectionX, sectionZ)) {
			return;
		}

		BlockState blockstate = level.getBlockState(updatePos);
		blockstate.onNeighborChange(level, updatePos, provokingPos);
		if (blockstate.isRedstoneConductor(level, updatePos)) {
			updatePos.move(direction);
			blockstate = level.getBlockState(updatePos);
			if (blockstate.getWeakChanges(level, updatePos)) {
				level.neighborChanged(blockstate, updatePos, provokingBlock, null, false);
			}
		}
	}

	@Override
	public void tick() {
		super.tick();

		if (lastKnownPos == null)
			lastKnownPos = getBlockPos();
		else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
			onPositionChanged();
			return;
		}

		if (updateConnectivity)
			updateConnectivity();
	}

	@Override
	public @Nullable BlockPos getLastKnownPos() {
		return lastKnownPos;
	}

	@Override
	public boolean isController() {
		return controller == null || worldPosition.getX() == controller.getX()
			&& worldPosition.getY() == controller.getY() && worldPosition.getZ() == controller.getZ();
	}

	private void onPositionChanged() {
		removeController(true);
		lastKnownPos = worldPosition;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ItemVaultBlockEntity getControllerBE() {
		if (isController())
			return this;
		BlockEntity blockEntity = level.getBlockEntity(controller);
		if (blockEntity instanceof ItemVaultBlockEntity)
			return (ItemVaultBlockEntity) blockEntity;
		return null;
	}

	public void removeController(boolean keepContents) {
		if (level.isClientSide())
			return;
		updateConnectivity = true;
		controller = null;
		radius = 1;
		length = 1;

		BlockState state = getBlockState();
		if (ItemVaultBlock.isVault(state)) {
			state = state.setValue(ItemVaultBlock.LARGE, false);
			getLevel().setBlock(worldPosition, state,
				Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE | Block.UPDATE_KNOWN_SHAPE);
		}

		itemCapability = null;
		invalidateCapabilities();
		setChanged();
		sendData();
	}

	@Override
	public void setController(BlockPos controller) {
		if (level.isClientSide() && !isVirtual() && !(level instanceof SchematicLevel))
			return;
		if (controller.equals(this.controller))
			return;
		this.controller = controller;
		itemCapability = null;
		invalidateCapabilities();
		setChanged();
		sendData();
	}

	@Override
	public BlockPos getController() {
		return isController() ? worldPosition : controller;
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		super.read(compound, clientPacket);

		BlockPos controllerBefore = controller;
		int prevSize = radius;
		int prevLength = length;

		updateConnectivity = compound.getBooleanOr("Uninitialized", false);

		lastKnownPos = compound.read("LastKnownPos", BlockPos.CODEC)
			.orElse(null);
		controller = compound.read("Controller", BlockPos.CODEC)
			.orElse(null);

		if (isController()) {
			radius = compound.getIntOr("Size", 1);
			length = compound.getIntOr("Length", 1);
			if (radius < 1 || length < 1) {
				radius = 1;
				length = 1;
				updateConnectivity = true;
			}
		}

		if (!clientPacket) {
			inventory.deserialize(compound.childOrEmpty("Inventory"));
			return;
		}

		boolean changeOfController =
			controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
		if (hasLevel() && (changeOfController || prevSize != radius || prevLength != length))
			level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
	}

	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		if (updateConnectivity)
			compound.putBoolean("Uninitialized", true);
		if (lastKnownPos != null)
			compound.store("LastKnownPos", BlockPos.CODEC, lastKnownPos);
		if (!isController())
			compound.store("Controller", BlockPos.CODEC, controller);
		if (isController()) {
			compound.putInt("Size", radius);
			compound.putInt("Length", length);
		}

		super.write(compound, clientPacket);

		if (!clientPacket) {
			compound.putString("StorageType", "CombinedInv");
			inventory.serialize(compound.child("Inventory"));
		}
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (inventory.usedBy != null)
			inventory.usedBy.discard();
	}

	@Override
	public void clearContent() {
		inventory.clear();
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level == null || level.isClientSide())
			return;
		ItemHelper.dropContents(level, pos, inventory);
		inventory.clear();
	}

	@Override
	public void remove() {
		super.remove();
		if (level != null && !level.isClientSide() && !level.getBlockState(worldPosition)
			.is(getBlockState().getBlock()))
			ConnectivityHandler.splitMulti(this);
	}

	public ResourceHandler<ItemResource> getInventoryOfBlock() {
		return inventory;
	}

	public @Nullable ResourceHandler<ItemResource> getItemHandler() {
		ItemVaultBlockEntity controllerBE = getControllerBE();
		return controllerBE == null ? null : controllerBE.combinedHandler();
	}

	public void applyInventoryToBlock(ResourceHandler<ItemResource> handler) {
		for (int i = 0; i < inventory.size(); i++) {
			ItemResource resource = i < handler.size() ? handler.getResource(i) : ItemResource.EMPTY;
			int amount = i < handler.size() ? handler.getAmountAsInt(i) : 0;
			inventory.set(i, resource, amount);
		}
	}

	private ResourceHandler<ItemResource> combinedHandler() {
		if (itemCapability != null)
			return itemCapability;

		boolean alongZ = ItemVaultBlock.getVaultBlockAxis(getBlockState()) == Axis.Z;
		List<ResourceHandler<ItemResource>> invs = new ArrayList<>(length * radius * radius);
		for (int yOffset = 0; yOffset < length; yOffset++) {
			for (int xOffset = 0; xOffset < radius; xOffset++) {
				for (int zOffset = 0; zOffset < radius; zOffset++) {
					BlockPos vaultPos = alongZ ? worldPosition.offset(xOffset, zOffset, yOffset)
						: worldPosition.offset(yOffset, xOffset, zOffset);
					ItemVaultBlockEntity vaultAt =
						ConnectivityHandler.partAt(AllBlockEntityTypes.ITEM_VAULT.get(), level, vaultPos);
					invs.add(vaultAt != null ? vaultAt.inventory : EmptyResourceHandler.instance());
				}
			}
		}
		itemCapability = new CombinedVaultInventory(this, invs);
		return itemCapability;
	}

	public static int getMaxLength(int radius) {
		return radius * 3;
	}

	@Override
	public void preventConnectivityUpdate() {
		updateConnectivity = false;
	}

	@Override
	public void notifyMultiUpdated() {
		BlockState state = this.getBlockState();
		if (ItemVaultBlock.isVault(state)) {
			level.setBlock(getBlockPos(), state.setValue(ItemVaultBlock.LARGE, radius > 2),
				Block.UPDATE_CLIENTS | Block.UPDATE_INVISIBLE);
		}
		itemCapability = null;
		boolean alongZ = ItemVaultBlock.getVaultBlockAxis(state) == Axis.Z;
		for (int y = 0; y < length; y++)
			for (int x = 0; x < radius; x++)
				for (int z = 0; z < radius; z++)
					level.invalidateCapabilities(alongZ ? worldPosition.offset(x, z, y) : worldPosition.offset(y, x, z));
		setChanged();
	}

	@Override
	public Direction.Axis getMainConnectionAxis() {
		return getMainAxisOf(this);
	}

	@Override
	public int getMaxLength(Direction.Axis longAxis, int width) {
		if (longAxis == Direction.Axis.Y)
			return getMaxWidth();
		return getMaxLength(width);
	}

	@Override
	public int getMaxWidth() {
		return 3;
	}

	@Override
	public int getHeight() {
		return length;
	}

	@Override
	public int getWidth() {
		return radius;
	}

	@Override
	public void setHeight(int height) {
		this.length = height;
	}

	@Override
	public void setWidth(int width) {
		this.radius = width;
	}

	@Override
	public boolean hasInventory() {
		return true;
	}
}
