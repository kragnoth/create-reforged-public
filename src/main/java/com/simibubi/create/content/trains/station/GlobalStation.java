package com.simibubi.create.content.trains.station;

import java.util.ArrayList;
import java.util.List;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.item.Slots;
import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.signal.SingleBlockEntityEdgePoint;

import com.simibubi.create.foundation.lib.nbt.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.content.trains.entity.Carriage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
public class GlobalStation extends SingleBlockEntityEdgePoint {

	public String name;
	public WeakReference<Train> nearestTrain;
	public boolean assembling;

	public Map<BlockPos, GlobalPackagePort> connectedPorts;

	public GlobalStation() {
		name = "Track Station";
		nearestTrain = new WeakReference<>(null);
		connectedPorts = new HashMap<>();
	}

	@Override
	public void blockEntityAdded(BlockEntity blockEntity, boolean front) {
		super.blockEntityAdded(blockEntity, front);
		BlockState state = blockEntity.getBlockState();
		assembling =
			state != null && state.hasProperty(StationBlock.ASSEMBLING) && state.getValue(StationBlock.ASSEMBLING);
	}

	@Override
	public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean migration, DimensionPalette dimensions) {
		super.read(nbt, registries, migration, dimensions);
		name = nbt.getStringOr("Name", "");
		assembling = nbt.getBooleanOr("Assembling", false);
		nearestTrain = new WeakReference<>(null);

		connectedPorts.clear();
		ListTag portList = nbt.getListOrEmpty("Ports");
		NBTHelper.iterateCompoundList(portList, c -> {
			GlobalPackagePort port = new GlobalPackagePort();
			port.address = c.getStringOr("Address", "");
			List<ItemStack> stacks = NBTHelper.readItemList(c.getListOrEmpty("OfflineBuffer"), registries);
			for (int slot = 0; slot < Math.min(stacks.size(), port.offlineBuffer.getSlots()); slot++)
				port.offlineBuffer.setStackInSlot(slot, stacks.get(slot));
			port.primed = c.getBooleanOr("Primed", false);
			connectedPorts.put(c.read("Pos", BlockPos.CODEC).orElse(null), port);
		});
	}

	@Override
	public void read(FriendlyByteBuf buffer, DimensionPalette dimensions) {
		super.read(buffer, dimensions);
		name = buffer.readUtf();
		assembling = buffer.readBoolean();
		if (buffer.readBoolean())
			blockEntityPos = buffer.readBlockPos();
	}

	@Override
	public void write(CompoundTag nbt, HolderLookup.Provider registries, DimensionPalette dimensions) {
		super.write(nbt, registries, dimensions);
		nbt.putString("Name", name);
		nbt.putBoolean("Assembling", assembling);

		nbt.put("Ports", NBTHelper.writeCompoundList(connectedPorts.entrySet(), e -> {
			CompoundTag c = new CompoundTag();
			c.putString("Address", e.getValue().address);
			List<ItemStack> stacks = new ArrayList<>();
			for (int slot = 0; slot < e.getValue().offlineBuffer.getSlots(); slot++)
				stacks.add(e.getValue().offlineBuffer.getStackInSlot(slot));
			c.put("OfflineBuffer", NBTHelper.writeItemList(stacks, registries));
			c.putBoolean("Primed", e.getValue().primed);
			c.put("Pos", new net.minecraft.nbt.IntArrayTag(new int[]{e.getKey().getX(), e.getKey().getY(), e.getKey().getZ()}));
			return c;
		}));
	}

	@Override
	public void write(FriendlyByteBuf buffer, DimensionPalette dimensions) {
		super.write(buffer, dimensions);
		buffer.writeUtf(name);
		buffer.writeBoolean(assembling);
		buffer.writeBoolean(blockEntityPos != null);
		if (blockEntityPos != null)
			buffer.writeBlockPos(blockEntityPos);
	}

	public boolean canApproachFrom(TrackNode side) {
		return isPrimary(side) && !assembling;
	}

	@Override
	public boolean canNavigateVia(TrackNode side) {
		return super.canNavigateVia(side) && !assembling;
	}

	public void reserveFor(Train train) {
		Train nearestTrain = getNearestTrain();
		if (nearestTrain == null
			|| nearestTrain.navigation.distanceToDestination > train.navigation.distanceToDestination)
			this.nearestTrain = new WeakReference<>(train);
	}

	public void cancelReservation(Train train) {
		if (nearestTrain.get() == train)
			nearestTrain = new WeakReference<>(null);
	}

	public void trainDeparted(Train train) {
		cancelReservation(train);
	}

	@Nullable
	public Train getPresentTrain() {
		Train nearestTrain = getNearestTrain();
		if (nearestTrain == null || nearestTrain.getCurrentStation() != this)
			return null;
		return nearestTrain;
	}

	@Nullable
	public Train getImminentTrain() {
		Train nearestTrain = getNearestTrain();
		if (nearestTrain == null)
			return nearestTrain;
		if (nearestTrain.getCurrentStation() == this)
			return nearestTrain;
		if (!nearestTrain.navigation.isActive())
			return null;
		if (nearestTrain.navigation.distanceToDestination > 30)
			return null;
		return nearestTrain;
	}

	@Nullable
	public Train getNearestTrain() {
		return this.nearestTrain.get();
	}

	public void runMailTransfer() {
		Train train = getPresentTrain();
		if (train == null || connectedPorts.isEmpty())
			return;

		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		Level level = server.getLevel(getBlockEntityDimension());

		for (Carriage carriage : train.carriages) {
			ResourceHandler<ItemResource> carriageInventory = carriage.storage.getItemHandler();

			for (Map.Entry<BlockPos, GlobalPackagePort> entry : connectedPorts.entrySet()) {
				GlobalPackagePort port = entry.getValue();
				PostboxBlockEntity box = getLoadedPostbox(level, entry.getKey());
				int slots = box != null ? box.inventory.getSlots() : port.offlineBuffer.getSlots();

				for (int slot = 0; slot < slots; slot++) {
					if (box != null && !(box.inventory.getResource(slot)
						.getItem() instanceof PackageItem))
						continue;
					ItemStack stack = box != null ? box.inventory.getStackInSlot(slot)
						: port.offlineBuffer.getStackInSlot(slot);
					if (!PackageItem.isPackage(stack))
						continue;
					if (PackageItem.matchAddress(stack, port.address))
						continue;

					if (!insertAll(carriageInventory, stack))
						continue;

					if (box == null) {
						port.offlineBuffer.setStackInSlot(slot, ItemStack.EMPTY);
						port.primed = true;
					} else {
						box.inventory.setStackInSlot(slot, ItemStack.EMPTY);
						box.spawnParticles();
					}

					Create.RAILWAYS.markTracksDirty();
				}
			}

			for (int slot = 0; slot < carriageInventory.size(); slot++) {
				ItemResource resource = carriageInventory.getResource(slot);
				if (!(resource.getItem() instanceof PackageItem))
					continue;
				ItemStack stack = Slots.stack(carriageInventory, slot);
				if (!PackageItem.isPackage(stack))
					continue;

				for (Map.Entry<BlockPos, GlobalPackagePort> entry : connectedPorts.entrySet()) {
					GlobalPackagePort port = entry.getValue();
					if (!PackageItem.matchAddress(stack, port.address))
						continue;

					PostboxBlockEntity box = getLoadedPostbox(level, entry.getKey());
					ResourceHandler<ItemResource> target =
						box != null ? box.inventory : ItemHandlerResourceAdapter.of(port.offlineBuffer);
					try (Transaction transaction = Slots.open()) {
						int amount = stack.getCount();
						if (Slots.insertStacked(target, resource, amount, transaction) != amount
							|| carriageInventory.extract(slot, resource, amount, transaction) != amount)
							continue;
						transaction.commit();
					}

					if (box == null)
						port.primed = true;
					else
						box.spawnParticles();

					Create.RAILWAYS.markTracksDirty();
					break;
				}
			}
		}
	}

	private static boolean insertAll(ResourceHandler<ItemResource> inventory, ItemStack stack) {
		try (Transaction transaction = Slots.open()) {
			if (Slots.insertStacked(inventory, ItemResource.of(stack), stack.getCount(), transaction) != stack.getCount())
				return false;
			transaction.commit();
			return true;
		}
	}

	private static @Nullable PostboxBlockEntity getLoadedPostbox(@Nullable Level level, BlockPos pos) {
		if (level == null || !level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof PostboxBlockEntity box))
			return null;
		box.collectOfflineMail();
		return box;
	}

}
