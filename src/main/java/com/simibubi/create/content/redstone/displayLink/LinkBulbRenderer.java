package com.simibubi.create.content.redstone.displayLink;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class LinkBulbRenderer implements BlockEntityRenderer<LinkWithBulbBlockEntity, LinkBulbRenderer.State> {

	private static final RenderType ADDITIVE = RenderTypes.energySwirl(TextureAtlas.LOCATION_BLOCKS, 0, 0);

	public static class State extends BlockEntityRenderState {
		private int glow;
		private BlockState blockStateIn;
		private Direction face = Direction.UP;
		private Vec3 offset = Vec3.ZERO;
	}

	public LinkBulbRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(LinkWithBulbBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		float glow = be.getGlow(partialTicks);
		if (glow < .125f) {
			state.glow = -1;
			return;
		}
		glow = (float) (1 - (2 * Math.pow(glow - .75f, 2)));
		state.glow = Math.max(0, (int) (200 * Mth.clamp(glow, -1, 1)));
		BlockState blockState = be.getBlockState();
		state.blockStateIn = blockState;
		state.face = be.getBulbFacing(blockState);
		state.offset = be.getBulbOffset(blockState);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.glow < 0)
			return;

		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(state.face) + 180));
		ms.mulPose(Axis.XP.rotationDegrees(-AngleHelper.verticalAngle(state.face) - 90));
		ms.translate(-.5f, -.5f, -.5f);

		CachedBuffers.partial(AllPartialModels.DISPLAY_LINK_TUBE, state.blockStateIn)
			.translate(state.offset)
			.light(LightCoordsUtil.FULL_BRIGHT)
			.submit(ms, collector, Sheets.translucentBlockSheet());

		CachedBuffers.partial(AllPartialModels.DISPLAY_LINK_GLOW, state.blockStateIn)
			.translate(state.offset)
			.light(LightCoordsUtil.FULL_BRIGHT)
			.color(state.glow, state.glow, state.glow, 255)
			.disableDiffuse()
			.submit(ms, collector, ADDITIVE);

		ms.popPose();
	}

}
