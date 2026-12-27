package com.simibubi.create.content.kinetics.base;

import net.minecraft.world.level.block.state.BlockState;
import java.util.EnumMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

public class KineticRenderState extends BlockEntityRenderState {

	public boolean visualized;

	public int tint = -1;

	public @Nullable BlockState modelState;

	public final BlockModelRenderState model = new BlockModelRenderState();
	public boolean renderBlockModel;

	public @Nullable BlockStateModelPart partial;
	public Direction partialFacing = Direction.UP;

	public @Nullable BlockStateModelPart orientedPart;

	public @Nullable BlockStateModelPart secondaryPart;
	public float secondaryAngle;

	public @Nullable BlockStateModelPart staticPart;
	public float staticPartDrop;

	public Axis axis = Axis.Y;
	public float partialTicks;

	public float angle;

	public final Map<Direction, Float> halfAngles = new EnumMap<>(Direction.class);

}
