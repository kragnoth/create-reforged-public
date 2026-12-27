package com.simibubi.create.content.logistics.packagePort;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import net.createmod.catnip.api.theme.Color;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlock;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.InputEvent;
@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class PackagePortTargetSelectionHandler {

	public static @Nullable PackagePortTarget activePackageTarget;
	public static Vec3 exactPositionOfTarget;
	public static boolean isPostbox;

	public static void flushSettings(BlockPos pos) {
		if (activePackageTarget == null) {
			Minecraft.getInstance().player.sendOverlayMessage(CreateLang.translate("gui.package_port.not_targeting_anything")
				.component());
			return;
		}

		if (validateDiff(exactPositionOfTarget, pos) == null) {
			activePackageTarget.relativePos = activePackageTarget.relativePos.subtract(pos);
			Minecraft.getInstance().player.connection.send(new PackagePortPlacementPacket(activePackageTarget, pos));
		}

		activePackageTarget = null;
		isPostbox = false;
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.level != null)
			tick();
	}

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		boolean isWrench = player.getMainHandItem()
			.is(AllItems.WRENCH.get());

		if (!isWrench) {
			if (activePackageTarget == null)
				return;
			if (!player.getMainHandItem()
				.is(AllBlocks.PACKAGE_FROGPORT.get()
					.asItem()) && !holdsPostbox(player))
				return;
		}

		HitResult objectMouseOver = mc.hitResult;
		if (!(objectMouseOver instanceof BlockHitResult blockRayTraceResult))
			return;

		if (isWrench) {
			if (blockRayTraceResult.getType() == Type.MISS)
				return;
			BlockPos pos = blockRayTraceResult.getBlockPos();
			if (!(mc.level.getBlockEntity(pos) instanceof PackagePortBlockEntity ppbe))
				return;
			if (ppbe.target == null)
				return;
			Vec3 source = Vec3.atBottomCenterOf(pos);
			Vec3 target = ppbe.target.getExactTargetLocation(ppbe, mc.level, pos);
			if (target == Vec3.ZERO)
				return;
			Color color = new Color(0x9ede73);
			animateConnection(mc, source, target, color);
			Outliner.getInstance()
				.chaseAABB("ChainPointSelected", new AABB(target, target))
				.colored(color)
				.lineWidth(1 / 5f)
				.disableLineNormals();
			return;
		}

		Vec3 target = exactPositionOfTarget;
		if (blockRayTraceResult.getType() == Type.MISS) {
			Outliner.getInstance()
				.chaseAABB("ChainPointSelected", new AABB(target, target))
				.colored(0x9ede73)
				.lineWidth(1 / 5f)
				.disableLineNormals();
			return;
		}

		BlockPos pos = blockRayTraceResult.getBlockPos();
		if (!mc.level.getBlockState(pos)
			.canBeReplaced())
			pos = pos.relative(blockRayTraceResult.getDirection());

		String validateDiff = validateDiff(target, pos);
		boolean valid = validateDiff == null;
		Color color = new Color(valid ? 0x9ede73 : 0xff7171);
		Vec3 source = Vec3.atBottomCenterOf(pos);

		player.sendOverlayMessage(CreateLang.translate(validateDiff != null ? validateDiff : "package_port.valid")
			.color(color.getRGB())
			.component());

		Outliner.getInstance()
			.chaseAABB("ChainPointSelected", new AABB(target, target))
			.colored(color)
			.lineWidth(1 / 5f)
			.disableLineNormals();

		if (!mc.level.getBlockState(pos)
			.canBeReplaced())
			return;

		Outliner.getInstance()
			.chaseAABB("TargetedFrogPos", new AABB(pos).contract(0, 1, 0)
				.deflate(0.125, 0, 0.125))
			.colored(color)
			.lineWidth(1 / 16f)
			.disableLineNormals();

		animateConnection(mc, source, target, color);
	}

	@SubscribeEvent
	public static void onUseKey(InputEvent.InteractionKeyMappingTriggered event) {
		if (event.isUseItem() && onUse())
			event.setCanceled(true);
	}

	private static boolean holdsPostbox(LocalPlayer player) {
		return Block.byItem(player.getMainHandItem()
			.getItem()) instanceof PostboxBlock;
	}

	public static boolean onUse() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null)
			return false;
		HitResult hitResult = mc.hitResult;
		if (hitResult == null || hitResult.getType() == Type.MISS)
			return false;
		if (!(hitResult instanceof BlockHitResult bhr))
			return false;

		BlockPos pos = bhr.getBlockPos();
		if (!(mc.level.getBlockEntity(pos) instanceof StationBlockEntity sbe))
			return false;
		if (sbe.edgePoint == null)
			return false;
		if (!holdsPostbox(mc.player))
			return false;

		exactPositionOfTarget = Vec3.atCenterOf(pos);
		activePackageTarget = new PackagePortTarget.TrainStationFrogportTarget(pos);
		isPostbox = true;
		return true;
	}
	public static void animateConnection(Minecraft mc, Vec3 source, Vec3 target, Color color) {
		DustParticleOptions data = new DustParticleOptions(color.getRGB(), 1);
		ClientLevel world = mc.level;
		double totalFlyingTicks = 10;
		int segments = (((int) totalFlyingTicks) / 3) + 1;
		double tickOffset = totalFlyingTicks / segments;

		for (int i = 0; i < segments; i++) {
			double ticks = ((AnimationTickHolder.getRenderTime() / 3) % tickOffset) + i * tickOffset;
			Vec3 vec = source.lerp(target, ticks / totalFlyingTicks);
			world.addParticle(data, vec.x, vec.y, vec.z, 0, 0, 0);
		}
	}

	public static @Nullable String validateDiff(Vec3 target, BlockPos placedPos) {
		Vec3 source = Vec3.atBottomCenterOf(placedPos);
		Vec3 diff = target.subtract(source);
		if (diff.y < 0 && !isPostbox)
			return "package_port.cannot_reach_down";
		if (diff.length() > AllConfigs.PACKAGE_PORT_RANGE.get())
			return "package_port.too_far";
		return null;
	}

}
