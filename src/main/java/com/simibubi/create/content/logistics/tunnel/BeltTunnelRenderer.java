package com.simibubi.create.content.logistics.tunnel;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import java.util.EnumMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.FlapStuffs;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BeltTunnelRenderer implements BlockEntityRenderer<BeltTunnelBlockEntity, BeltTunnelRenderer.State> {

	public static class State extends BlockEntityRenderState {
		public boolean visualized;
		public final Map<Direction, Float> flaps = new EnumMap<>(Direction.class);
		public @Nullable BlockState state;
		public final FilteringRenderer.Slots filter = new FilteringRenderer.Slots();
	}

	private final ItemModelResolver itemModelResolver;

	public BeltTunnelRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BeltTunnelBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.visualized = KineticBlockEntityRenderer.hasVisual(be);
		state.filter.extract(be, itemModelResolver, cameraPosition);
		state.state = be.getBlockState();
		state.flaps.clear();
		be.flaps.forEach((direction, flap) -> state.flaps.put(direction, flap.getValue(partialTicks)));
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		state.filter.submit(ms, collector, state.lightCoords);
		if (state.state == null || state.flaps.isEmpty() || state.visualized)
			return;
		for (Map.Entry<Direction, Float> flap : state.flaps.entrySet())
			FlapStuffs.renderFlaps(ms, collector, CachedBuffers.partial(AllPartialModels.BELT_TUNNEL_FLAP, state.state),
				FlapStuffs.TUNNEL_PIVOT, flap.getKey(), flap.getValue(), 0, state.lightCoords);
	}

}
