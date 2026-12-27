package com.simibubi.create.content.kinetics.waterwheel;

import com.simibubi.create.foundation.lib.outliner.Outliner;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.api.data.Pair;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public class LargeWaterWheelBlockItem extends BlockItem {

	public LargeWaterWheelBlockItem(Block pBlock, Properties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext ctx) {
		InteractionResult result = super.place(ctx);
		if (result != InteractionResult.FAIL)
			return result;
		Direction clickedFace = ctx.getClickedFace();
		if (clickedFace.getAxis() != ((LargeWaterWheelBlock) getBlock()).getAxisForPlacement(ctx))
			result = super.place(BlockPlaceContext.at(ctx, ctx.getClickedPos()
				.relative(clickedFace), clickedFace));
		if (result == InteractionResult.FAIL && ctx.getLevel()
			.isClientSide())
			Client.showBounds(ctx, ((LargeWaterWheelBlock) getBlock()).getAxisForPlacement(ctx));
		return result;
	}

	private static class Client {
		static void showBounds(BlockPlaceContext context, Axis axis) {
			if (!(context.getPlayer() instanceof LocalPlayer localPlayer))
				return;
			BlockPos pos = context.getClickedPos();
			Outliner.getInstance()
				.showAABB(Pair.of("waterwheel", pos), new AABB(pos).inflate(1)
					.deflate(axis == Axis.X ? 1 : 0, axis == Axis.Y ? 1 : 0, axis == Axis.Z ? 1 : 0))
				.colored(0xFF_ff5d6c);
			CreateLang.translate("large_water_wheel.not_enough_space")
				.color(0xFF_ff5d6c)
				.sendStatus(localPlayer);
		}
	}

}
