package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.List;
import java.util.Map.Entry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorPackage.ChainConveyorPackagePhysicsData;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ChainConveyorPackageRenderer {

	public record BoxState(Partial rigging, Partial box, Vec3 offset, float yaw, float zRot, float xRot, boolean flipped,
		float hookDistance, int light) {
	}

	public static void extract(ChainConveyorBlockEntity be, List<BoxState> boxes, float partialTicks) {
		boxes.clear();
		for (ChainConveyorPackage box : be.loopingPackages)
			extractBox(be, boxes, box, partialTicks);
		for (Entry<BlockPos, List<ChainConveyorPackage>> entry : be.travellingPackages.entrySet())
			for (ChainConveyorPackage box : entry.getValue())
				extractBox(be, boxes, box, partialTicks);
	}

	private static void extractBox(ChainConveyorBlockEntity be, List<BoxState> boxes, ChainConveyorPackage box,
		float partialTicks) {
		if (box.worldPosition == null)
			return;
		if (box.item == null || box.item.isEmpty())
			return;

		Level level = be.getLevel();
		ChainConveyorPackagePhysicsData physicsData = box.physicsData(level);
		if (physicsData.prevPos == null)
			return;

		BlockPos pos = be.getBlockPos();
		Vec3 position = physicsData.prevPos.lerp(physicsData.pos, partialTicks);
		Vec3 targetPosition = physicsData.prevTargetPos.lerp(physicsData.targetPos, partialTicks);
		float yaw = AngleHelper.angleLerp(partialTicks, physicsData.prevYaw, physicsData.yaw);
		Vec3 offset =
			new Vec3(targetPosition.x - pos.getX(), targetPosition.y - pos.getY(), targetPosition.z - pos.getZ());

		BlockPos containingPos = BlockPos.containing(position);
		int light = LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, containingPos),
			level.getBrightness(LightLayer.SKY, containingPos));

		if (physicsData.modelKey == null) {
			Identifier key = BuiltInRegistries.ITEM.getKey(box.item.getItem());
			if (key == BuiltInRegistries.ITEM.getDefaultKey())
				return;
			physicsData.modelKey = key;
		}

		Partial rigging = AllPartialModels.PACKAGE_RIGGING.get(physicsData.modelKey);
		Partial model = AllPartialModels.PACKAGES.get(physicsData.modelKey);
		if (rigging == null || model == null)
			return;

		Vec3 dangleDiff = VecHelper.rotate(targetPosition.add(0, 0.5, 0)
			.subtract(position), -yaw, Axis.Y);
		float zRot = Mth.wrapDegrees((float) Mth.atan2(-dangleDiff.x, dangleDiff.y) * Mth.RAD_TO_DEG) / 2;
		float xRot = Mth.wrapDegrees((float) Mth.atan2(dangleDiff.z, dangleDiff.y) * Mth.RAD_TO_DEG) / 2;
		zRot = Mth.clamp(zRot, -25, 25);
		xRot = Mth.clamp(xRot, -25, 25);

		boxes.add(new BoxState(rigging, model, offset, yaw, zRot, xRot, physicsData.flipped,
			PackageItem.getHookDistance(box.item), light));
	}

	public static void submit(List<BoxState> boxes, PoseStack ms, SubmitNodeCollector collector) {
		BlockState blockState = Blocks.AIR.defaultBlockState();
		for (BoxState box : boxes) {
			for (boolean rig : new boolean[] { true, false }) {
				SuperByteBuffer buf = CachedBuffers.partial(rig ? box.rigging() : box.box(), blockState);
				buf.translate(box.offset());
				buf.translate(0, 10 / 16f, 0);
				buf.rotateYDegrees(box.yaw());

				buf.rotateZDegrees(box.zRot());
				buf.rotateXDegrees(box.xRot());

				if (box.flipped() && rig)
					buf.rotateYDegrees(180);

				buf.uncenter();
				buf.translate(0, -box.hookDistance() + 7 / 16f, 0);

				buf.light(box.light())
					.submit(ms, collector);
			}
		}
	}

}
