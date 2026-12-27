package com.simibubi.create.content.kinetics.chainConveyor;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.common.cache.Cache;
import com.simibubi.create.foundation.utility.TickBasedCache;

import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.data.WorldAttached;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorPackage {

	public static final AtomicInteger netIdGenerator = new AtomicInteger();

	private static final int ticksUntilExpired = 30;
	public static final WorldAttached<Cache<Integer, ChainConveyorPackagePhysicsData>> physicsDataCache =
		new WorldAttached<>($ -> new TickBasedCache<>(ticksUntilExpired, true));

	public class ChainConveyorPackagePhysicsData {
		public Vec3 targetPos;
		public Vec3 prevTargetPos;
		public Vec3 prevPos;
		public Vec3 pos;

		public Vec3 motion;
		public int lastTick;
		public float yaw;
		public float prevYaw;
		public boolean flipped;
		public Identifier modelKey;

		public WeakReference<ChainConveyorBlockEntity> beReference;

		public ChainConveyorPackagePhysicsData(Vec3 serverPosition) {
			this.targetPos = null;
			this.prevTargetPos = null;
			this.pos = null;
			this.prevPos = null;

			this.motion = Vec3.ZERO;
			this.lastTick = AnimationTickHolder.getTicks();
		}

		public boolean shouldTick() {
			if (lastTick == AnimationTickHolder.getTicks())
				return false;
			lastTick = AnimationTickHolder.getTicks();
			return true;
		}

		public void setBE(ChainConveyorBlockEntity ccbe) {
			if (beReference == null || beReference.get() != ccbe)
				beReference = new WeakReference<>(ccbe);
		}

	}

	public float chainPosition;
	public ItemStack item;
	public int netId;
	public boolean justFlipped;

	public Vec3 worldPosition;
	public float yaw;

	private ChainConveyorPackagePhysicsData physicsData;

	public ChainConveyorPackage(float chainPosition, ItemStack item) {
		this(chainPosition, item, netIdGenerator.incrementAndGet());
	}

	public ChainConveyorPackage(float chainPosition, ItemStack item, int netId) {
		this.chainPosition = chainPosition;
		this.item = item;
		this.netId = netId;
		this.physicsData = null;
	}

	public void writeToClient(ValueOutput output) {
		write(output);
		output.putInt("NetID", netId);
	}

	public void write(ValueOutput output) {
		output.putFloat("Position", chainPosition);
		output.store("Item", ItemStack.OPTIONAL_CODEC, item);
	}

	public static ChainConveyorPackage read(ValueInput input) {
		float pos = input.getFloatOr("Position", 0);
		ItemStack item = input.read("Item", ItemStack.OPTIONAL_CODEC)
			.orElse(ItemStack.EMPTY);
		return input.getInt("NetID")
			.map(id -> new ChainConveyorPackage(pos, item, id))
			.orElseGet(() -> new ChainConveyorPackage(pos, item));
	}

	public ChainConveyorPackagePhysicsData physicsData(LevelAccessor level) {
		if (physicsData == null) {
			try {
				return physicsData = physicsDataCache.get(level)
					.get(netId, () -> new ChainConveyorPackagePhysicsData(worldPosition));
			} catch (ExecutionException e) {
				e.printStackTrace();
			}
		}
		physicsDataCache.get(level)
			.getIfPresent(netId);
		return physicsData;
	}

}
