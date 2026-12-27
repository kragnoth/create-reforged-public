package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
public class ChainConveyorBlockEntity extends ChainLinkBlockEntity implements net.minecraft.world.Clearable {

	public record ConnectionStats(float tangentAngle, float chainLength, Vec3 start, Vec3 end) {
	}

	public @Nullable Map<BlockPos, ConnectionStats> connectionStats;

	public boolean reversed;

	public ChainConveyorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void tick() {
		super.tick();
		boolean reversedPreviously = reversed;
		prepareStats();
		tickPackages(reversedPreviously);
	}

	@Override
	protected void chainsChanged() {
		connectionStats = null;
	}

	@Override
	public int maxChains() {
		return AllConfigs.maxChainConveyorConnections();
	}

	@Override
	protected @Nullable String chainProblem(ChainLinkBlockEntity other) {
		if (!(other instanceof ChainConveyorBlockEntity))
			return "blocks_invalid";
		if (worldPosition.closerThan(other.getBlockPos(), 2.5))
			return "too_close";
		Vec3 diff = Vec3.atLowerCornerOf(other.getBlockPos()
			.subtract(worldPosition));
		double horizontalDistance = diff.horizontalDistance() - 1.5;
		if (horizontalDistance <= 0)
			return "cannot_connect_vertically";
		if (Math.abs(diff.y) / horizontalDistance > 1)
			return "too_steep";
		return null;
	}

	@Override
	protected float chainRatioTo(ChainLinkBlockEntity target) {
		return target instanceof ChainConveyorBlockEntity ? 1 : 0;
	}

	@Override
	public List<ChainRun> chainRuns(BlockPos connection) {
		prepareStats();
		ConnectionStats stats = connectionStats.get(connection);
		if (stats == null)
			calculateConnectionStats(connection);
		stats = stats == null ? connectionStats.remove(connection) : stats;
		Vec3 normal = stats.end.subtract(stats.start)
			.cross(new Vec3(0, 1, 0))
			.normalize();
		Vec3 aside = normal.scale(-2 * normal.dot(stats.start.subtract(Vec3.atCenterOf(worldPosition))));
		return List.of(new ChainRun(stats.start, stats.end), new ChainRun(stats.start.add(aside), stats.end.add(aside)));
	}

	@Override
	public Axis chainAxis() {
		return Axis.Y;
	}

	@Override
	public float outlineRadius() {
		return 1.25f;
	}

	@Override
	public float outlineHalfHeight() {
		return .375f;
	}

	@Override
	public float previewLineRadius() {
		return .875f;
	}

	public boolean loopThresholdCrossed(float chainPosition, float prevChainPosition, float offBranchAngle) {
		int sign1 = Mth.sign(AngleHelper.getShortestAngleDiff(offBranchAngle, prevChainPosition));
		int sign2 = Mth.sign(AngleHelper.getShortestAngleDiff(offBranchAngle, chainPosition));
		boolean notCrossed = sign1 >= sign2 && !reversed || sign1 <= sign2 && reversed;
		return !notCrossed;
	}

	public void prepareStats() {
		float speed = getSpeed();
		if (reversed != speed < 0 && speed != 0) {
			reversed = speed < 0;
			connectionStats = null;
		}
		if (connectionStats == null) {
			connectionStats = new HashMap<>();
			connections.forEach(this::calculateConnectionStats);
		}
	}

	private void calculateConnectionStats(BlockPos connection) {
		int turn = reversed ? -1 : 1;
		float offBranchDistance = 35f;
		float direction = Mth.RAD_TO_DEG * (float) Mth.atan2(connection.getX(), connection.getZ());
		float angle = wrapAngle(direction - offBranchDistance * turn);
		float oppositeAngle = wrapAngle(angle + 180 + 2 * offBranchDistance * turn);

		Vec3 start = Vec3.atBottomCenterOf(worldPosition)
			.add(VecHelper.rotate(new Vec3(0, 0, 1.25), angle, Axis.Y))
			.add(0, 6 / 16f, 0);

		Vec3 end = Vec3.atBottomCenterOf(worldPosition.offset(connection))
			.add(VecHelper.rotate(new Vec3(0, 0, 1.25), oppositeAngle, Axis.Y))
			.add(0, 6 / 16f, 0);

		float length = (float) start.distanceTo(end);
		connectionStats.put(connection, new ConnectionStats(angle, length, start, end));
	}


	public record ConnectedPort(float chainPosition, @Nullable BlockPos connection, String filter) {
	}

	public Map<BlockPos, ConnectedPort> loopPorts = new HashMap<>();
	public Map<BlockPos, ConnectedPort> travelPorts = new HashMap<>();
	public ChainConveyorRoutingTable routingTable = new ChainConveyorRoutingTable();

	java.util.List<ChainConveyorPackage> loopingPackages = new java.util.ArrayList<>();
	Map<BlockPos, java.util.List<ChainConveyorPackage>> travellingPackages = new HashMap<>();

	public boolean canAcceptMorePackages() {
		return loopingPackages.size() + travellingPackages.size() < AllConfigs.chainConveyorCapacity();
	}

	public boolean canAcceptPackagesFor(@Nullable BlockPos connection) {
		if (connection == null && !canAcceptMorePackages())
			return false;
		if (connection != null
			&& (!(level.getBlockEntity(worldPosition.offset(connection)) instanceof ChainConveyorBlockEntity otherClbe)
			|| !otherClbe.canAcceptMorePackages()))
			return false;
		return true;
	}

	public boolean canAcceptMorePackagesFromOtherConveyor() {
		return loopingPackages.size() < AllConfigs.chainConveyorCapacity();
	}

	protected void tickPackages(boolean reversedPreviously) {
		float serverSpeed = level.isClientSide() && !isVirtual() ? ServerSpeedProvider.get() : 1f;
		float speed = getSpeed() / 360f;
		float radius = 1.5f;
		float distancePerTick = Math.abs(speed);
		float degreesPerTick = (speed / (Mth.PI * radius)) * 360f;

		if (level.isClientSide())
			tickBoxVisuals();

		if (!level.isClientSide()) {
			routingTable.tick();
			if (routingTable.shouldAdvertise()) {
				for (BlockPos pos : connections)
					if (level.getBlockEntity(worldPosition.offset(pos)) instanceof ChainConveyorBlockEntity clbe)
						routingTable.advertiseTo(pos, clbe.routingTable);
				routingTable.changed = false;
				routingTable.lastUpdate = 0;
			}
		}

		if (speed == 0) {
			updateBoxWorldPositions();
			return;
		}

		if (reversedPreviously != reversed) {
			for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet()) {
				BlockPos offset = entry.getKey();
				if (!(level.getBlockEntity(worldPosition.offset(offset)) instanceof ChainConveyorBlockEntity otherLift))
					continue;
				for (java.util.Iterator<ChainConveyorPackage> iterator = entry.getValue()
					.iterator(); iterator.hasNext(); ) {
					ChainConveyorPackage box = iterator.next();
					if (box.justFlipped)
						continue;
					box.justFlipped = true;
					float length = (float) Vec3.atLowerCornerOf(offset)
						.length() - 22 / 16f;
					box.chainPosition = length - box.chainPosition;
					otherLift.addTravellingPackage(box, offset.multiply(-1));
					iterator.remove();
				}
			}
			notifyUpdate();
		}

		for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet()) {
			BlockPos target = entry.getKey();
			ConnectionStats stats = connectionStats.get(target);
			if (stats == null)
				continue;

			Travelling:
			for (java.util.Iterator<ChainConveyorPackage> iterator = entry.getValue()
				.iterator(); iterator.hasNext(); ) {
				ChainConveyorPackage box = iterator.next();
				box.justFlipped = false;

				float prevChainPosition = box.chainPosition;
				box.chainPosition += serverSpeed * distancePerTick;
				box.chainPosition = Math.min(stats.chainLength(), box.chainPosition);

				float anticipatePosition = box.chainPosition;
				anticipatePosition += serverSpeed * distancePerTick * 4;
				anticipatePosition = Math.min(stats.chainLength(), anticipatePosition);

				if (level.isClientSide() && !isVirtual())
					continue;

				for (Map.Entry<BlockPos, ConnectedPort> portEntry : travelPorts.entrySet()) {
					ConnectedPort port = portEntry.getValue();
					float chainPosition = port.chainPosition();

					if (prevChainPosition > chainPosition)
						continue;
					if (!target.equals(port.connection()))
						continue;

					boolean notAtPositionYet = box.chainPosition < chainPosition;
					if (notAtPositionYet && anticipatePosition < chainPosition)
						continue;
					if (!PackageItem.matchAddress(box.item, port.filter()))
						continue;
					if (notAtPositionYet) {
						notifyPortToAnticipate(portEntry.getKey());
						continue;
					}

					if (!exportToPort(box, portEntry.getKey()))
						continue;

					iterator.remove();
					notifyUpdate();
					continue Travelling;
				}

				if (box.chainPosition < stats.chainLength())
					continue;

				if (level.getBlockEntity(worldPosition.offset(target)) instanceof ChainConveyorBlockEntity clbe) {
					box.chainPosition = wrapAngle(stats.tangentAngle() + 180 + 2 * 35 * (reversed ? -1 : 1));
					clbe.addLoopingPackage(box);
					iterator.remove();
					notifyUpdate();
				}
			}
		}

		Looping:
		for (java.util.Iterator<ChainConveyorPackage> iterator = loopingPackages.iterator(); iterator.hasNext(); ) {
			ChainConveyorPackage box = iterator.next();
			box.justFlipped = false;

			float prevChainPosition = box.chainPosition;
			box.chainPosition += serverSpeed * degreesPerTick;
			box.chainPosition = wrapAngle(box.chainPosition);

			float anticipatePosition = box.chainPosition;
			anticipatePosition += serverSpeed * degreesPerTick * 4;
			anticipatePosition = wrapAngle(anticipatePosition);

			if (level.isClientSide())
				continue;

			for (Map.Entry<BlockPos, ConnectedPort> portEntry : loopPorts.entrySet()) {
				ConnectedPort port = portEntry.getValue();
				float offBranchAngle = port.chainPosition();

				boolean notAtPositionYet = !loopThresholdCrossed(box.chainPosition, prevChainPosition, offBranchAngle);
				if (notAtPositionYet && !loopThresholdCrossed(anticipatePosition, prevChainPosition, offBranchAngle))
					continue;
				if (!PackageItem.matchAddress(box.item, port.filter()))
					continue;
				if (notAtPositionYet) {
					notifyPortToAnticipate(portEntry.getKey());
					continue;
				}

				if (!exportToPort(box, portEntry.getKey()))
					continue;

				iterator.remove();
				notifyUpdate();
				continue Looping;
			}

			for (BlockPos connection : connections) {
				ConnectionStats stats = connectionStats.get(connection);
				if (stats == null)
					continue;
				float offBranchAngle = stats.tangentAngle();

				if (!loopThresholdCrossed(box.chainPosition, prevChainPosition, offBranchAngle))
					continue;
				if (level.getBlockEntity(worldPosition.offset(connection)) instanceof ChainConveyorBlockEntity ccbe
					&& !ccbe.canAcceptMorePackagesFromOtherConveyor())
					continue;
				if (!routingTable.getExitFor(box.item)
					.equals(connection))
					continue;

				box.chainPosition = 0;
				addTravellingPackage(box, connection);
				iterator.remove();
				continue Looping;
			}
		}

		updateBoxWorldPositions();
	}

	public void tickBoxVisuals() {
		for (ChainConveyorPackage box : loopingPackages)
			tickBoxVisuals(box);
		for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet())
			for (ChainConveyorPackage box : entry.getValue())
				tickBoxVisuals(box);
	}

	private boolean exportToPort(ChainConveyorPackage box, BlockPos offset) {
		if (!(level.getBlockEntity(worldPosition.offset(offset)) instanceof FrogportBlockEntity ppbe)
			|| ppbe.isAnimationInProgress() || ppbe.isBackedUp())
			return false;
		ppbe.startAnimation(box.item, false);
		return true;
	}

	private void notifyPortToAnticipate(BlockPos offset) {
		if (level.getBlockEntity(worldPosition.offset(offset)) instanceof FrogportBlockEntity ppbe)
			ppbe.sendAnticipate();
	}

	public boolean addTravellingPackage(ChainConveyorPackage box, BlockPos connection) {
		if (!connections.contains(connection))
			return false;
		travellingPackages.computeIfAbsent(connection, $ -> new java.util.ArrayList<>())
			.add(box);
		if (level.isClientSide())
			return true;
		notifyUpdate();
		return true;
	}

	public boolean addLoopingPackage(ChainConveyorPackage box) {
		loopingPackages.add(box);
		notifyUpdate();
		return true;
	}

	public void updateBoxWorldPositions() {
		prepareStats();

		for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet()) {
			BlockPos target = entry.getKey();
			ConnectionStats stats = connectionStats.get(target);
			if (stats == null)
				continue;
			for (ChainConveyorPackage box : entry.getValue()) {
				box.worldPosition = getPackagePosition(box.chainPosition, target);
				if (level == null || !level.isClientSide())
					continue;
				Vec3 diff = stats.end()
					.subtract(stats.start())
					.normalize();
				box.yaw = Mth.wrapDegrees((float) Mth.atan2(diff.x, diff.z) * Mth.RAD_TO_DEG - 90);
			}
		}

		for (ChainConveyorPackage box : loopingPackages) {
			box.worldPosition = getPackagePosition(box.chainPosition, null);
			box.yaw = Mth.wrapDegrees(box.chainPosition);
			if (reversed)
				box.yaw += 180;
		}
	}

	public Vec3 getPackagePosition(float chainPosition, @Nullable BlockPos travelTarget) {
		if (travelTarget == null)
			return Vec3.atBottomCenterOf(worldPosition)
				.add(VecHelper.rotate(new Vec3(0, 6 / 16f, 0.875), chainPosition, Axis.Y));
		prepareStats();
		ConnectionStats stats = connectionStats.get(travelTarget);
		if (stats == null)
			return Vec3.ZERO;
		Vec3 diff = stats.end()
			.subtract(stats.start())
			.normalize();
		return stats.start()
			.add(diff.scale(Math.min(stats.chainLength(), chainPosition)));
	}

	private void tickBoxVisuals(ChainConveyorPackage box) {
		if (box.worldPosition == null)
			return;

		ChainConveyorPackage.ChainConveyorPackagePhysicsData physicsData = box.physicsData(level);
		physicsData.setBE(this);

		if (!physicsData.shouldTick() && !isVirtual())
			return;

		physicsData.prevTargetPos = physicsData.targetPos;
		physicsData.prevPos = physicsData.pos;
		physicsData.prevYaw = physicsData.yaw;
		physicsData.flipped = reversed;

		if (physicsData.pos != null) {
			if (physicsData.pos.distanceToSqr(box.worldPosition) > 1.5f * 1.5f)
				physicsData.pos = box.worldPosition.add(physicsData.pos.subtract(box.worldPosition)
					.normalize()
					.scale(1.5));
			physicsData.motion = physicsData.motion.add(0, -0.25, 0)
				.scale(0.75)
				.add((box.worldPosition.subtract(physicsData.pos)).scale(0.25));
			physicsData.pos = physicsData.pos.add(physicsData.motion);
		}

		physicsData.targetPos = box.worldPosition.subtract(0, 9 / 16f, 0);

		if (physicsData.pos == null) {
			physicsData.pos = physicsData.targetPos;
			physicsData.prevPos = physicsData.targetPos;
			physicsData.prevTargetPos = physicsData.targetPos;
		}

		physicsData.yaw = AngleHelper.angleLerp(.25, physicsData.yaw, box.yaw);
	}

	private void drop(ChainConveyorPackage box) {
		if (box.worldPosition != null)
			level.addFreshEntity(PackageEntity.fromItemStack(level, box.worldPosition.subtract(0, 0.5, 0), box.item));
	}

	@Override
	public boolean removeConnectionTo(BlockPos target) {
		BlockPos localTarget = target.subtract(worldPosition);
		if (!connections.contains(localTarget))
			return false;
		java.util.List<ChainConveyorPackage> packages = travellingPackages.remove(localTarget);
		super.removeConnectionTo(target);
		if (packages != null && level != null && !level.isClientSide())

			for (ChainConveyorPackage box : packages)
				drop(box);
		return true;
	}

	@Override
	public void destroy() {
		super.destroy();
		for (ChainConveyorPackage box : loopingPackages)
			drop(box);
		for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet())
			for (ChainConveyorPackage box : entry.getValue())
				drop(box);
		loopingPackages.clear();
		travellingPackages.clear();
	}

	@Override
	public void clearContent() {
		connections.clear();
		travellingPackages.clear();
		loopingPackages.clear();
	}

	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		super.write(compound, clientPacket);
		ValueOutput.ValueOutputList travelling = compound.childrenList("TravellingPackages");
		for (Map.Entry<BlockPos, java.util.List<ChainConveyorPackage>> entry : travellingPackages.entrySet()) {
			ValueOutput child = travelling.addChild();
			child.store("Target", BlockPos.CODEC, entry.getKey());
			ValueOutput.ValueOutputList list = child.childrenList("Packages");
			for (ChainConveyorPackage p : entry.getValue()) {
				if (clientPacket)
					p.writeToClient(list.addChild());
				else
					p.write(list.addChild());
			}
		}
		ValueOutput.ValueOutputList looping = compound.childrenList("LoopingPackages");
		for (ChainConveyorPackage p : loopingPackages) {
			if (clientPacket)
				p.writeToClient(looping.addChild());
			else
				p.write(looping.addChild());
		}
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		super.read(compound, clientPacket);
		travellingPackages.clear();
		for (ValueInput child : compound.childrenListOrEmpty("TravellingPackages")) {
			java.util.Optional<BlockPos> target = child.read("Target", BlockPos.CODEC);
			if (target.isEmpty())
				continue;
			java.util.List<ChainConveyorPackage> list = new java.util.ArrayList<>();
			for (ValueInput p : child.childrenListOrEmpty("Packages"))
				list.add(ChainConveyorPackage.read(p));
			travellingPackages.put(target.get(), list);
		}
		loopingPackages = new java.util.ArrayList<>();
		for (ValueInput p : compound.childrenListOrEmpty("LoopingPackages"))
			loopingPackages.add(ChainConveyorPackage.read(p));
		connectionStats = null;
		updateBoxWorldPositions();
	}

	@Override
	public void transform(BlockEntity be, StructureTransform transform) {
		super.transform(be, transform);
		HashMap<BlockPos, java.util.List<ChainConveyorPackage>> newMap = new HashMap<>();
		travellingPackages.forEach((key, value) -> newMap.put(transform.applyWithoutOffset(key), value));
		travellingPackages = newMap;
	}

	public java.util.List<ChainConveyorPackage> getLoopingPackages() {
		return loopingPackages;
	}

	public Map<BlockPos, java.util.List<ChainConveyorPackage>> getTravellingPackages() {
		return travellingPackages;
	}


	public float wrapAngle(float angle) {
		angle %= 360;
		if (angle < 0)
			angle += 360;
		return angle;
	}

}
