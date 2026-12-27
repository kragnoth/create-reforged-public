package com.simibubi.create.content.redstone.nixieTube;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.content.redstone.nixieTube.DoubleFaceAttachedBlock.DoubleAttachFace;
import net.createmod.catnip.api.data.Couple;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.theme.Color;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.utility.DyeHelper;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class NixieTubeRenderer implements BlockEntityRenderer<NixieTubeBlockEntity, NixieTubeRenderer.State> {

	private static final int GLOW_VIEW_DISTANCE = 96;
	private static final RenderType ADDITIVE = RenderTypes.energySwirl(TextureAtlas.LOCATION_BLOCKS, 0, 0);
	private static final List<Partial> SIGNAL_MODELS = List.of(AllPartialModels.SIGNAL_PANEL,
		AllPartialModels.SIGNAL_WHITE_CUBE, AllPartialModels.SIGNAL_WHITE_GLOW, AllPartialModels.SIGNAL_WHITE,
		AllPartialModels.SIGNAL_RED_GLOW, AllPartialModels.SIGNAL_RED, AllPartialModels.SIGNAL_YELLOW_GLOW,
		AllPartialModels.SIGNAL_YELLOW);

	public static class State extends BlockEntityRenderState {
		private final FormattedCharSequence[] text = new FormattedCharSequence[2];
		private final float[] width = new float[2];
		private float yRot, zRot, height;
		private int brightColor, darkColor, backColor;
		private boolean signal, redLight, yellowLight, greenLight, glow, invertTubes;
		private Direction facing = Direction.UP;
		private BlockState blockStateIn;
	}

	private static @Nullable BlockStateModelPart checkedPanel;
	private static boolean signalModelsUsable;

	private final Font font;

	public NixieTubeRenderer(BlockEntityRendererProvider.Context context) {
		font = context.font();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(NixieTubeBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = be.getBlockState();
		DoubleAttachFace face = blockState.getValue(NixieTubeBlock.FACE);
		state.yRot = AngleHelper.horizontalAngle(blockState.getValue(NixieTubeBlock.FACING)) - 90
			+ (face == DoubleAttachFace.WALL_REVERSED ? 180 : 0);
		state.zRot = face == DoubleAttachFace.WALL ? -90 : face == DoubleAttachFace.WALL_REVERSED ? 90 : 0;
		state.height = face == DoubleAttachFace.CEILING ? 5 : 3;

		SignalState signalState = be.signalState;
		state.signal = signalState != null && hasSignalModels();
		if (state.signal) {
			float renderTime = AnimationTickHolder.getRenderTime(be.getLevel());
			state.blockStateIn = blockState;
			state.facing = NixieTubeBlock.getFacing(blockState);
			state.invertTubes = state.facing == Direction.DOWN || face == DoubleAttachFace.WALL_REVERSED;
			state.redLight = signalState.isRedLight(renderTime);
			state.yellowLight = signalState.isYellowLight(renderTime);
			state.greenLight = signalState.isGreenLight(renderTime);
			state.glow = Vec3.atCenterOf(be.getBlockPos())
				.distanceToSqr(cameraPosition) < GLOW_VIEW_DISTANCE * GLOW_VIEW_DISTANCE;
			return;
		}

		Couple<String> strings = be.getDisplayedStrings();
		for (int i = 0; i < 2; i++) {
			String c = i == 0 ? strings.getFirst() : strings.getSecond();
			state.text[i] = c.isBlank() ? null : FormattedCharSequence.forward(c, Style.EMPTY);
			state.width[i] = font.width(c);
		}

		Couple<Integer> colors = DyeHelper.getDyeColors(NixieTubeBlock.colorOf(blockState));
		float flicker = be.getLevel() == null ? 0
			: be.getLevel()
				.getRandom()
				.nextFloat();
		state.darkColor = 0xFF000000 | colors.getSecond();
		state.brightColor =
			0xFF000000 | Color.mixColors(0xFF000000 | colors.getFirst(), state.darkColor, flicker / 4);
		state.backColor = 0xFF000000 | Color.mixColors(state.darkColor, 0xFF000000, .35f);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		float scale = 1 / 20f;
		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		ms.mulPose(Axis.YP.rotationDegrees(state.yRot));
		ms.mulPose(Axis.ZP.rotationDegrees(state.zRot));
		if (state.signal) {
			ms.translate(-.5f, -.5f, -.5f);
			renderAsSignal(state, ms, collector);
			ms.popPose();
			return;
		}
		for (int i = 0; i < 2; i++) {
			if (state.text[i] == null)
				continue;
			ms.pushPose();
			ms.translate(i == 0 ? -4 / 16f : 4 / 16f, 0, 0);
			ms.scale(scale, -scale, scale);
			drawTube(state, i, ms, collector);
			ms.popPose();
		}
		ms.popPose();
	}

	private static boolean hasSignalModels() {
		BlockStateModelPart panel = AllPartialModels.SIGNAL_PANEL.get();
		if (panel == null)
			return false;
		if (panel != checkedPanel) {
			signalModelsUsable = checkSignalModels();
			checkedPanel = panel;
		}
		return signalModelsUsable;
	}

	private static boolean checkSignalModels() {
		for (Partial partial : SIGNAL_MODELS) {
			BlockStateModelPart part = partial.get();
			if (part == null || hasMissingTexture(part.getQuads(null)))
				return false;
			for (Direction side : Iterate.directions)
				if (hasMissingTexture(part.getQuads(side)))
					return false;
		}
		return true;
	}

	private static boolean hasMissingTexture(List<BakedQuad> quads) {
		for (BakedQuad quad : quads)
			if (quad.materialInfo()
				.sprite()
				.contents()
				.name()
				.equals(MissingTextureAtlasSprite.getLocation()))
				return true;
		return false;
	}

	private static void renderAsSignal(State state, PoseStack ms, SubmitNodeCollector collector) {
		if (state.facing == Direction.DOWN) {
			ms.translate(.5f, .5f, .5f);
			ms.mulPose(Axis.ZP.rotationDegrees(180));
			ms.translate(-.5f, -.5f, -.5f);
		}

		CachedBuffers.partial(AllPartialModels.SIGNAL_PANEL, state.blockStateIn)
			.light(state.lightCoords)
			.submit(ms, collector);

		ms.pushPose();
		ms.translate(1 / 2f, 7.5f / 16f, 1 / 2f);

		boolean yellow = state.yellowLight;
		for (boolean first : Iterate.trueAndFalse) {
			if (first && !state.redLight)
				continue;
			if (!first && !state.greenLight && !yellow)
				continue;

			boolean flip = first == state.invertTubes;

			ms.pushPose();
			ms.translate(flip ? 4 / 16f : -4 / 16f, 0, 0);

			if (state.glow) {
				boolean vert = first ^ state.facing.getAxis()
					.isHorizontal();
				float longSide = yellow ? 1 : 4;
				float longSideGlow = yellow ? 2 : 5.125f;

				CachedBuffers.partial(AllPartialModels.SIGNAL_WHITE_CUBE, state.blockStateIn)
					.light(LightCoordsUtil.FULL_BRIGHT)
					.disableDiffuse()
					.scale(vert ? longSide : 1, vert ? 1 : longSide, 1)
					.submit(ms, collector, Sheets.translucentBlockSheet());

				CachedBuffers
					.partial(first ? AllPartialModels.SIGNAL_RED_GLOW
						: yellow ? AllPartialModels.SIGNAL_YELLOW_GLOW : AllPartialModels.SIGNAL_WHITE_GLOW,
						state.blockStateIn)
					.light(LightCoordsUtil.FULL_BRIGHT)
					.disableDiffuse()
					.scale(vert ? longSideGlow : 2, vert ? 2 : longSideGlow, 2)
					.submit(ms, collector, ADDITIVE);
			}

			CachedBuffers
				.partial(first ? AllPartialModels.SIGNAL_RED
					: yellow ? AllPartialModels.SIGNAL_YELLOW : AllPartialModels.SIGNAL_WHITE, state.blockStateIn)
				.light(LightCoordsUtil.FULL_BRIGHT)
				.disableDiffuse()
				.scale(1 + 1 / 16f)
				.submit(ms, collector, ADDITIVE);

			ms.popPose();
		}

		ms.popPose();
	}

	private static void drawTube(State state, int i, PoseStack ms, SubmitNodeCollector collector) {
		float shadowOffset = .5f;
		float x = (state.width[i] - shadowOffset) / -2f;
		FormattedCharSequence c = state.text[i];

		drawInWorldString(ms, collector, c, x, -state.height, 0, state.brightColor);
		drawInWorldString(ms, collector, c, x + shadowOffset, -state.height + shadowOffset, -1 / 16f, state.darkColor);

		ms.pushPose();
		ms.scale(-1, 1, 1);
		drawInWorldString(ms, collector, c, x, -state.height, 0, state.darkColor);
		drawInWorldString(ms, collector, c, x - shadowOffset, -state.height + shadowOffset, -1 / 16f, state.backColor);
		ms.popPose();
	}

	private static void drawInWorldString(PoseStack ms, SubmitNodeCollector collector, FormattedCharSequence c, float x,
		float y, float z, int color) {
		ms.pushPose();
		ms.translate(x, y, z);
		collector.submitText(ms, 0, 0, c, false, Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, color, 0, 0);
		ms.popPose();
	}

	@Override
	public int getViewDistance() {
		return 128;
	}

}
