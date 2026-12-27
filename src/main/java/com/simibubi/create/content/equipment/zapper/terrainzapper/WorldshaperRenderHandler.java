package com.simibubi.create.content.equipment.zapper.terrainzapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSpecialTextures;

import com.simibubi.create.foundation.lib.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class WorldshaperRenderHandler {

	private static Supplier<Collection<BlockPos>> renderedPositions;

	public static void tick() {
		gatherSelectedBlocks();
		if (renderedPositions == null)
			return;

		Outliner.getInstance().showCluster("terrainZapper", renderedPositions.get())
				.colored(0xbfbfbf)
				.disableLineNormals()
				.lineWidth(1 / 32f)
				.withFaceTexture(AllSpecialTextures.CHECKERED);
	}

	protected static void gatherSelectedBlocks() {
		LocalPlayer player = Minecraft.getInstance().player;
		ItemStack heldMain = player.getMainHandItem();
		ItemStack heldOff = player.getOffhandItem();
		boolean zapperInMain = heldMain.is(AllItems.WORLDSHAPER.get());
		boolean zapperInOff = heldOff.is(AllItems.WORLDSHAPER.get());

		if (zapperInMain) {
			if (!heldMain.has(AllDataComponents.SHAPER_SWAP.get()) || !zapperInOff) {
				createBrushOutline(player, heldMain);
				return;
			}
		}

		if (zapperInOff) {
			createBrushOutline(player, heldOff);
			return;
		}

		renderedPositions = null;
	}

	public static void createBrushOutline(LocalPlayer player, ItemStack zapper) {
		if (!zapper.has(AllDataComponents.SHAPER_BRUSH_PARAMS.get())) {
			renderedPositions = null;
			return;
		}

		Brush brush = zapper.getOrDefault(AllDataComponents.SHAPER_BRUSH.get(), TerrainBrushes.Cuboid).get();
		PlacementOptions placement = zapper.getOrDefault(AllDataComponents.SHAPER_PLACEMENT_OPTIONS.get(), PlacementOptions.Merged);
		TerrainTools tool = zapper.getOrDefault(AllDataComponents.SHAPER_TOOL.get(), TerrainTools.Fill);
		BlockPos params = zapper.get(AllDataComponents.SHAPER_BRUSH_PARAMS.get());
		brush.set(params.getX(), params.getY(), params.getZ());

		Vec3 start = player.position()
			.add(0, player.getEyeHeight(), 0);
		Vec3 range = player.getLookAngle()
			.scale(128);
		BlockHitResult raytrace = player.level()
			.clip(new ClipContext(start, start.add(range), Block.OUTLINE, Fluid.NONE, player));
		if (raytrace == null || raytrace.getType() == Type.MISS) {
			renderedPositions = null;
			return;
		}

		BlockPos pos = raytrace.getBlockPos()
			.offset(brush.getOffset(player.getLookAngle(), raytrace.getDirection(), placement));
		renderedPositions =
			() -> brush.addToGlobalPositions(player.level(), pos, raytrace.getDirection(), new ArrayList<>(), tool);
	}

}
