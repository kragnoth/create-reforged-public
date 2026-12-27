package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public abstract class ChainLinkBlockEntity extends KineticBlockEntity implements TransformableBlockEntity {

	public record ChainRun(Vec3 start, Vec3 end) {
	}

	public Set<BlockPos> connections = new HashSet<>();
	public boolean cancelDrops;
	public boolean checkInvalid;

	private @Nullable BlockPos chainDestroyedEffectToSend;

	protected ChainLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		checkInvalid = true;
	}


	public abstract int maxChains();

	protected abstract @Nullable String chainProblem(ChainLinkBlockEntity other);

	protected abstract float chainRatioTo(ChainLinkBlockEntity target);

	public abstract List<ChainRun> chainRuns(BlockPos connection);

	public abstract Axis chainAxis();

	public abstract float outlineRadius();

	public abstract float outlineHalfHeight();

	public abstract float previewLineRadius();

	protected void chainsChanged() {}


	public static @Nullable String linkProblem(Level level, BlockPos from, BlockPos to) {
		if (from.equals(to) || !(level.getBlockEntity(from) instanceof ChainLinkBlockEntity a)
			|| !(level.getBlockEntity(to) instanceof ChainLinkBlockEntity b))
			return "blocks_invalid";
		if (!to.closerThan(from, AllConfigs.maxChainConveyorLength()))
			return "too_far";
		if (a.connections.contains(to.subtract(from)))
			return "already_connected";
		if (a.isFull() || b.isFull())
			return "cannot_add_more_connections";
		return a.chainProblem(b);
	}

	public static boolean link(Level level, BlockPos from, BlockPos to) {
		if (linkProblem(level, from, to) != null)
			return false;
		((ChainLinkBlockEntity) level.getBlockEntity(to)).addConnectionTo(from);
		((ChainLinkBlockEntity) level.getBlockEntity(from)).addConnectionTo(to);
		return true;
	}

	public void unlink(BlockPos target, boolean spawnDrops) {
		chainDestroyed(target.subtract(worldPosition), spawnDrops, true);
		if (level.getBlockEntity(target) instanceof ChainLinkBlockEntity other)
			other.removeConnectionTo(worldPosition);
		removeConnectionTo(target);
	}

	public boolean isFull() {
		return connections.size() >= maxChains();
	}

	public boolean addConnectionTo(BlockPos target) {
		boolean added = connections.add(target.subtract(worldPosition));
		if (added) {
			chainsChanged();
			notifyUpdate();
			updateChainShapes();
		}

		detachKinetics();
		updateSpeed = true;

		return added;
	}

	public boolean removeConnectionTo(BlockPos target) {
		BlockPos localTarget = target.subtract(worldPosition);
		if (!connections.contains(localTarget))
			return false;

		detachKinetics();
		connections.remove(localTarget);
		chainsChanged();
		notifyUpdate();
		updateChainShapes();
		updateSpeed = true;

		return true;
	}

	@Override
	public void tick() {
		super.tick();
		if (checkInvalid && !level.isClientSide()) {
			checkInvalid = false;
			removeInvalidConnections();
		}
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		updateChainShapes();
	}

	private void removeInvalidConnections() {
		boolean changed = connections.removeIf(next -> {
			BlockPos target = worldPosition.offset(next);
			return level.isLoaded(target) && !(level.getBlockEntity(target) instanceof ChainLinkBlockEntity other
				&& other.connections.contains(next.multiply(-1)));
		});
		if (!changed)
			return;
		chainsChanged();
		notifyUpdate();
	}

	public void notifyConnectedToValidate() {
		for (BlockPos blockPos : connections) {
			BlockPos target = worldPosition.offset(blockPos);
			if (level.isLoaded(target) && level.getBlockEntity(target) instanceof ChainLinkBlockEntity other)
				other.checkInvalid = true;
		}
	}

	private void updateChainShapes() {
		if (level != null && level.isClientSide())
			ChainConveyorInteractionHandler.updateShapes(this);
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if (level != null && level.isClientSide())
			ChainConveyorInteractionHandler.removeShapes(this);
	}


	private void chainDestroyed(BlockPos connection, boolean spawnDrops, boolean sendEffect) {
		if (sendEffect) {
			chainDestroyedEffectToSend = connection;
			sendData();
		}
		if (spawnDrops)
			forPointsAlongChains(connection, getChainCost(connection),
				vec -> level.addFreshEntity(new ItemEntity(level, vec.x, vec.y, vec.z, new ItemStack(Items.IRON_CHAIN))));
	}

	@Override
	public void destroy() {
		super.destroy();
		for (BlockPos blockPos : connections) {
			chainDestroyed(blockPos, !cancelDrops, false);
			if (level.getBlockEntity(worldPosition.offset(blockPos)) instanceof ChainLinkBlockEntity other)
				other.removeConnectionTo(worldPosition);
		}
	}

	@Override
	public void remove() {
		super.remove();
		if (level != null && level.isClientSide())
			connections.forEach(this::spawnDestroyParticles);
	}

	private void spawnDestroyParticles(BlockPos connection) {
		forPointsAlongChains(connection, (int) Math.round(Vec3.atLowerCornerOf(connection)
			.length() * 8),
			vec -> level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.IRON_CHAIN.defaultBlockState()),
				vec.x, vec.y, vec.z, 0, 0, 0));
	}

	private void forPointsAlongChains(BlockPos connection, int positions, Consumer<Vec3> callback) {
		List<ChainRun> runs = chainRuns(connection);
		for (int run = 0; run < 2; run++) {
			int steps = positions / 2 + (run == 0 ? positions % 2 : 0);
			for (int i = 0; i < steps; i++)
				callback.accept(runs.get(run)
					.start()
					.lerp(runs.get(run)
						.end(), (0.5 + i) / steps));
		}
	}

	public static void onCreativeBreak(Level level, BlockPos pos) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ChainLinkBlockEntity be)
			be.cancelDrops = true;
	}

	public static void onWrenchPickup(Level level, BlockPos pos, @Nullable Player player) {
		if (player == null || level.isClientSide() || !(level.getBlockEntity(pos) instanceof ChainLinkBlockEntity be))
			return;
		be.cancelDrops = true;
		if (player.isCreative())
			return;
		for (BlockPos connection : be.connections)
			giveChains(player, getChainCost(connection));
	}


	@Override
	public List<BlockPos> addPropagationLocations(IRotate block, BlockState state, List<BlockPos> neighbours) {
		for (BlockPos connection : connections)
			if (!neighbours.contains(worldPosition.offset(connection)))
				neighbours.add(worldPosition.offset(connection));
		return super.addPropagationLocations(block, state, neighbours);
	}

	@Override
	public float propagateRotationTo(KineticBlockEntity target, BlockState stateFrom, BlockState stateTo, BlockPos diff,
		boolean connectedViaAxes, boolean connectedViaCogs) {
		if (connections.contains(target.getBlockPos()
			.subtract(worldPosition)))
			return target instanceof ChainLinkBlockEntity other ? chainRatioTo(other) : 0;
		return super.propagateRotationTo(target, stateFrom, stateTo, diff, connectedViaAxes, connectedViaCogs);
	}


	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		super.write(compound, clientPacket);

		if (clientPacket && chainDestroyedEffectToSend != null) {
			compound.store("DestroyEffect", BlockPos.CODEC, chainDestroyedEffectToSend);
			chainDestroyedEffectToSend = null;
		}

		compound.store("Connections", BlockPos.CODEC.listOf(), List.copyOf(connections));
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		super.read(compound, clientPacket);

		if (clientPacket && level != null)
			compound.read("DestroyEffect", BlockPos.CODEC)
				.ifPresent(this::spawnDestroyParticles);

		connections.clear();
		compound.read("Connections", BlockPos.CODEC.listOf())
			.ifPresent(connections::addAll);
		chainsChanged();
		updateChainShapes();
	}

	@Override
	public void transform(BlockEntity be, StructureTransform transform) {
		if (connections.isEmpty())
			return;
		Set<BlockPos> transformed = new HashSet<>();
		connections.forEach(p -> transformed.add(transform.applyWithoutOffset(p)));
		connections = transformed;
		chainsChanged();
		notifyUpdate();
	}


	public static int getChainCost(BlockPos connection) {
		return (int) Math.max(Math.round(Vec3.atLowerCornerOf(connection)
			.length() / 2.5), 1);
	}

	public static void giveChains(Player player, int count) {
		while (count > 0) {
			player.getInventory()
				.placeItemBackInInventory(new ItemStack(Items.IRON_CHAIN, Math.min(count, 64)));
			count -= 64;
		}
	}

	public static boolean getChainsFromInventory(Player player, int cost, boolean simulate) {
		Inventory inv = player.getInventory();
		int size = inv.getNonEquipmentItems()
			.size();
		int found = 0;

		for (int j = 0; j <= size + 1 && found < cost; j++) {
			int slot = j == size ? inv.getSelectedSlot() : j == size + 1 ? Inventory.SLOT_OFFHAND : j;
			if (j == inv.getSelectedSlot())
				continue;

			ItemStack stackInSlot = inv.getItem(slot);
			if (!stackInSlot.is(Items.IRON_CHAIN))
				continue;

			int taken = Math.min(cost - found, stackInSlot.getCount());
			if (!simulate)
				inv.setItem(slot, stackInSlot.copyWithCount(stackInSlot.getCount() - taken));
			found += taken;
		}

		return found >= cost;
	}

	@Override
	public void writeSafe(ValueOutput output) {
		super.writeSafe(output);
		output.store("Connections", BlockPos.CODEC.listOf(), List.copyOf(connections));
	}

}
