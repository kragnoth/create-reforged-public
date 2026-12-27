package com.simibubi.create.content.kinetics.chainConveyor;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllShapes;
import net.createmod.catnip.api.math.VecHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class ChainConveyorShape {

	public abstract @Nullable Vec3 intersect(Vec3 from, Vec3 to);

	public abstract float getChainPosition(Vec3 intersection);

	public abstract VoxelShape outline();

	public void applyOutlinePose(PoseStack ms) {}

	public boolean rideable() {
		return true;
	}

	public static class ChainConveyorOBB extends ChainConveyorShape {

		private static final double RADIUS = 0.175;

		final BlockPos connection;
		private final double yaw, pitch;
		private final AABB bounds;
		private final Vec3 pivot;
		private final VoxelShape voxelShape;
		private final boolean rideable;

		public ChainConveyorOBB(BlockPos connection, Vec3 start, Vec3 end, boolean rideable) {
			this.rideable = rideable;
			this.connection = connection;
			Vec3 diff = end.subtract(start);
			double d = diff.length();
			double dxz = diff.multiply(1, 0, 1)
				.length();
			yaw = Mth.RAD_TO_DEG * Mth.atan2(diff.x, diff.z);
			pitch = Mth.RAD_TO_DEG * Mth.atan2(-diff.y, dxz);
			bounds = new AABB(start, start).expandTowards(new Vec3(0, 0, d))
				.inflate(RADIUS, RADIUS, 0);
			pivot = start;
			voxelShape = Shapes.create(bounds);
		}

		@Override
		public @Nullable Vec3 intersect(Vec3 from, Vec3 to) {
			return bounds.clip(counterTransform(from), counterTransform(to))
				.map(this::transform)
				.orElse(null);
		}

		@Override
		public boolean rideable() {
			return rideable;
		}

		private Vec3 counterTransform(Vec3 from) {
			from = from.subtract(pivot);
			from = VecHelper.rotate(from, -yaw, Direction.Axis.Y);
			from = VecHelper.rotate(from, -pitch, Direction.Axis.X);
			return from.add(pivot);
		}

		private Vec3 transform(Vec3 result) {
			result = result.subtract(pivot);
			result = VecHelper.rotate(result, pitch, Direction.Axis.X);
			result = VecHelper.rotate(result, yaw, Direction.Axis.Y);
			return result.add(pivot);
		}

		@Override
		public VoxelShape outline() {
			return voxelShape;
		}

		@Override
		public void applyOutlinePose(PoseStack ms) {
			ms.translate(pivot);
			ms.mulPose(Axis.YP.rotationDegrees((float) yaw));
			ms.mulPose(Axis.XP.rotationDegrees((float) pitch));
			ms.translate(pivot.scale(-1));
		}

		@Override
		public float getChainPosition(Vec3 intersection) {
			int dots = (int) Math.round(Vec3.atLowerCornerOf(connection)
				.length() - 3);
			double length = bounds.getZsize();
			double selection = Math.min(length, intersection.distanceTo(pivot));

			double margin = length - dots;
			selection = Mth.clamp(selection - margin, 0, Math.max(0, length - margin * 2));
			selection = Math.round(selection);

			return (float) (selection + margin + 0.025);
		}

	}

	public static class ChainConveyorBB extends ChainConveyorShape {

		private final AABB bounds;

		public ChainConveyorBB(Vec3 center) {
			bounds = new AABB(center, center.add(0, 0.5, 0)).inflate(1, 0, 1);
		}

		@Override
		public @Nullable Vec3 intersect(Vec3 from, Vec3 to) {
			return bounds.clip(from, to)
				.orElse(null);
		}

		@Override
		public VoxelShape outline() {
			return AllShapes.CHAIN_CONVEYOR_INTERACTION;
		}

		@Override
		public float getChainPosition(Vec3 intersection) {
			Vec3 diff = bounds.getCenter()
				.subtract(intersection);
			float angle = (float) (Mth.RAD_TO_DEG * Mth.atan2(diff.x, diff.z) + 360 + 180) % 360;
			return Math.round(angle / 45) * 45f;
		}

	}

}
