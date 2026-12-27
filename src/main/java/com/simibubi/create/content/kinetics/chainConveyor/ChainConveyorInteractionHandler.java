package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorShape.ChainConveyorBB;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorShape.ChainConveyorOBB;
import com.simibubi.create.content.kinetics.chainConveyor.ChainLinkBlockEntity.ChainRun;
import com.simibubi.create.foundation.lib.data.WorldAttached;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import com.simibubi.create.foundation.utility.RaycastHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetSelectionHandler;
@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class ChainConveyorInteractionHandler {

	public static final TagKey<Item> CHAIN_RIDEABLE = TagKey.create(Registries.ITEM, Create.asResource("chain_rideable"));

	private static final WorldAttached<Map<BlockPos, List<ChainConveyorShape>>> LOADED_CHAINS =
		new WorldAttached<>($ -> new HashMap<>());

	private static @Nullable BlockPos selectedLift;
	private static float selectedChainPosition;
	private static @Nullable BlockPos selectedConnection;
	private static @Nullable ChainConveyorShape selectedShape;

	static void updateShapes(ChainLinkBlockEntity be) {
		Vec3 origin = Vec3.atLowerCornerOf(be.getBlockPos());
		List<ChainConveyorShape> shapes = new ArrayList<>();
		if (be instanceof ChainConveyorBlockEntity)
			shapes.add(new ChainConveyorBB(Vec3.atBottomCenterOf(BlockPos.ZERO)));
		for (BlockPos connection : be.connections) {
			ChainRun run = be.chainRuns(connection)
				.getFirst();
			shapes.add(new ChainConveyorOBB(connection, run.start()
				.subtract(origin),
				run.end()
					.subtract(origin),
				be instanceof ChainConveyorBlockEntity));
		}
		LOADED_CHAINS.get(be.getLevel())
			.put(be.getBlockPos(), shapes);
	}

	static void removeShapes(ChainLinkBlockEntity be) {
		LOADED_CHAINS.get(be.getLevel())
			.remove(be.getBlockPos());
	}

	static boolean holdsRideable(Minecraft mc) {
		return mc.player.isHolding(stack -> stack.is(CHAIN_RIDEABLE));
	}

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) {
			selectedLift = null;
			ChainConveyorRidingHandler.reset();
			ChainConveyorConnectionHandler.reset();
			return;
		}
		updateSelection(mc);
		ChainConveyorRidingHandler.clientTick();
		ChainConveyorConnectionHandler.clientTick();
	}

	private static void updateSelection(Minecraft mc) {
		selectedLift = null;
		selectedConnection = null;
		selectedShape = null;
		boolean placingPackage = !holdsRideable(mc) && (PackageItem.isPackage(mc.player.getMainHandItem())
			|| mc.player.getMainHandItem().is(com.simibubi.create.AllBlocks.PACKAGE_FROGPORT.asItem()));
		if (mc.player.isSpectator() || !holdsRideable(mc) && !placingPackage)
			return;

		boolean dismantling = !placingPackage && mc.player.isShiftKeyDown();
		double range = mc.player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1;
		Vec3 from = mc.player.getEyePosition();
		Vec3 to = RaycastHelper.getTraceTarget(mc.player, range, from);
		HitResult hitResult = mc.hitResult;
		double bestDiff = hitResult == null ? Float.MAX_VALUE
			: hitResult.getLocation()
				.distanceToSqr(from);

		for (Entry<BlockPos, List<ChainConveyorShape>> entry : LOADED_CHAINS.get(mc.level)
			.entrySet()) {
			Vec3 liftVec = Vec3.atLowerCornerOf(entry.getKey());
			for (ChainConveyorShape shape : entry.getValue()) {
				if (dismantling ? shape instanceof ChainConveyorBB : !shape.rideable())
					continue;
				Vec3 intersect = shape.intersect(from.subtract(liftVec), to.subtract(liftVec));
				if (intersect == null)
					continue;
				double distanceToSqr = intersect.add(liftVec)
					.distanceToSqr(from);
				if (distanceToSqr > bestDiff)
					continue;
				bestDiff = distanceToSqr;
				selectedLift = entry.getKey();
				selectedShape = shape;
				selectedChainPosition = shape.getChainPosition(intersect);
				selectedConnection = shape instanceof ChainConveyorOBB obb ? obb.connection : null;
			}
		}

		if (placingPackage && selectedLift != null
			&& mc.level.getBlockEntity(selectedLift) instanceof ChainConveyorBlockEntity lift) {
			lift.prepareStats();
			Vec3 point = lift.getPackagePosition(selectedChainPosition, selectedConnection);
			Outliner.getInstance()
				.chaseAABB("ChainPointSelection", new AABB(point, point))
				.colored(0xFFFFFF)
				.lineWidth(1 / 6f)
				.disableLineNormals();
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	static void onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null || mc.player == null || !event.isUseItem())
			return;
		if (ChainConveyorConnectionHandler.onRightClick() || onUse(mc) || ChainPackageInteractionHandler.onUse())
			event.setCanceled(true);
	}

	private static boolean onUse(Minecraft mc) {
		if (selectedLift != null && !holdsRideable(mc)
			&& mc.player.getMainHandItem().is(com.simibubi.create.AllBlocks.PACKAGE_FROGPORT.asItem())
			&& mc.level.getBlockEntity(selectedLift) instanceof ChainConveyorBlockEntity lift) {
			lift.prepareStats();
			PackagePortTargetSelectionHandler.exactPositionOfTarget =
				lift.getPackagePosition(selectedChainPosition, selectedConnection);
			PackagePortTargetSelectionHandler.activePackageTarget = new PackagePortTarget.ChainConveyorFrogportTarget(
				selectedLift, selectedChainPosition, selectedConnection, false);
			return true;
		}
		if (selectedLift != null && !holdsRideable(mc) && PackageItem.isPackage(mc.player.getMainHandItem())) {
			ClientPacketDistributor.sendToServer(new ChainPackageInteractionPacket(selectedLift, selectedConnection,
				selectedChainPosition, false));
			return true;
		}
		if (selectedLift == null || !holdsRideable(mc))
			return false;
		if (!mc.player.isShiftKeyDown())
			ChainConveyorRidingHandler.embark(selectedLift, selectedChainPosition, selectedConnection);
		else if (selectedConnection != null)
			ClientPacketDistributor.sendToServer(
				new ChainConveyorConnectionPacket(selectedLift, selectedLift.offset(selectedConnection), false));
		else
			return false;
		return true;
	}

	@SubscribeEvent
	static void drawCustomBlockSelection(SubmitCustomGeometryEvent event) {
		if (selectedLift == null || selectedShape == null)
			return;
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		ChainConveyorShape shape = selectedShape;
		PoseStack ms = event.getPoseStack();
		ms.pushPose();
		ms.translate(Vec3.atLowerCornerOf(selectedLift)
			.subtract(camera));
		shape.applyOutlinePose(ms);
		event.getSubmitNodeCollector()
			.submitCustomGeometry(ms, RenderTypes.lines(), (pose, buffer) -> {
				PoseStack local = new PoseStack();
				local.last()
					.set(pose);
				ShapeRenderer.renderShape(local, buffer, shape.outline(), 0, 0, 0, 0x66000000, Outliner.LINE_PIXELS);
			});
		ms.popPose();
	}

	@SubscribeEvent
	static void hideVanillaBlockSelection(ExtractBlockOutlineRenderStateEvent event) {
		if (selectedLift != null && selectedShape != null)
			event.setCanceled(true);
	}

}
