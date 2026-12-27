package com.simibubi.create.content.trains.display;

import net.minecraft.util.FormattedCharSequence;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticRenderState;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.math.AngleHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.math.Axis;

public class FlapDisplayRenderer extends KineticBlockEntityRenderer<FlapDisplayBlockEntity> {

	private static final class State extends KineticRenderState {
		private @Nullable Map<RenderType, List<Glyph>> glyphs;
		private float yRot;
	}

	private record Glyph(TextRenderable drawable, int light) {}

	public FlapDisplayRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public KineticRenderState createRenderState() {
		return new State();
	}

	@Override
	protected void extractModel(FlapDisplayBlockEntity be, KineticRenderState state) {
		state.renderBlockModel = false;
		state.partial = null;
		state.secondaryPart = null;
		state.staticPart = null;
		state.orientedPart = AllPartialModels.SHAFTLESS_COGWHEEL.get(state.axis);
	}

	@Override
	public void extractRenderState(FlapDisplayBlockEntity be, KineticRenderState kineticState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, kineticState, partialTicks, cameraPosition, breakProgress);
		State state = (State) kineticState;
		state.glyphs = null;
		if (!be.isController)
			return;

		state.glyphs = new IdentityHashMap<>();
		state.yRot = AngleHelper.horizontalAngle(be.getBlockState()
			.getValue(FlapDisplayBlock.HORIZONTAL_FACING));
		List<FlapDisplayLayout> lines = be.getLines();
		boolean paused = !be.isSpeedRequirementFulfilled();
		int ticks = AnimationTickHolder.getTicks(be.getLevel());
		float time = AnimationTickHolder.getRenderTime(be.getLevel());

		for (int j = 0; j < lines.size(); j++) {
			List<FlapDisplaySection> line = lines.get(j)
				.getSections();
			float w = 0;
			for (FlapDisplaySection section : line)
				w += section.getSize() + (section.hasGap ? 8 : 1);

			LineLayout output = new LineLayout(state.glyphs, be.getLineColor(j), state.lightCoords, j, paused, ticks,
				time, be.isLineGlowing(j));
			float x = be.xSize * 16 - w / 2 + 1;
			for (int i = 0; i < line.size(); i++) {
				FlapDisplaySection section = line.get(i);
				output.section = section;
				output.x = x;
				String text = section.renderCharsIndividually() || !section.spinning[0] ? section.text
					: section.cyclingOptions[((ticks / 3) + i * 13) % section.cyclingOptions.length];
				StringDecomposer.iterateFormatted(text, Style.EMPTY, output);
				x += section.size + (section.hasGap ? 8 : 1);
			}
		}
	}

	@Override
	public void submit(KineticRenderState kineticState, PoseStack ms, SubmitNodeCollector collector,
		CameraRenderState camera) {
		super.submit(kineticState, ms, collector, camera);
		State state = (State) kineticState;
		if (state.glyphs == null || state.glyphs.isEmpty())
			return;

		float scale = 1 / 32f;
		ms.pushPose();
		ms.translate(.5f, .5f, .5f);
		ms.mulPose(Axis.YP.rotationDegrees(state.yRot));
		ms.translate(-.5f, .5f, .5f - 3 / 16f);
		ms.scale(scale, -scale, scale);
		ms.translate(0, 0, 1 / 2f);
		state.glyphs.forEach((renderType, glyphs) -> collector.submitCustomGeometry(ms, renderType,
			(pose, vc) -> draw(pose.pose(), vc, glyphs)));
		ms.popPose();
	}

	private static void draw(Matrix4f pose, VertexConsumer vc, List<Glyph> glyphs) {
		for (Glyph glyph : glyphs)
			glyph.drawable.render(pose, vc, glyph.light, true);
	}

	private static final class LineLayout implements FormattedCharSink, Font.GlyphVisitor {
		private final Font font = Minecraft.getInstance().font;
		private final Map<RenderType, List<Glyph>> out;
		private final int color, alpha, light, lineIndex, ticks;
		private final float time;
		private final boolean paused;

		private FlapDisplaySection section;
		private float x;

		private LineLayout(Map<RenderType, List<Glyph>> out, int color, int light, int lineIndex, boolean paused,
			int ticks, float time, boolean glowing) {
			this.out = out;
			this.color = color & 0xFFFFFF;
			this.alpha = glowing ? 0xF8000000 : 0xD8000000;
			this.light = glowing ? LightCoordsUtil.FULL_BRIGHT : light;
			this.lineIndex = lineIndex;
			this.paused = paused;
			this.ticks = paused ? 0 : ticks;
			this.time = paused ? 0 : time;
		}

		@Override
		public boolean accept(int charIndex, Style style, int glyph) {
			boolean dim = false;
			boolean individual = section.renderCharsIndividually();

			if (individual && charIndex < section.spinning.length && section.spinning[charIndex]) {
				float speed = section.spinningTicks > 5 && section.spinningTicks < 20 ? 1.75f : 2.5f;
				float cycle = (time / speed) + charIndex * 16.83f + lineIndex * 0.75f;
				float partial = cycle % 1;
				char cyclingGlyph = section.cyclingOptions[((int) cycle) % section.cyclingOptions.length].charAt(0);
				glyph = paused ? cyclingGlyph : partial > 1 / 2f ? partial > 3 / 4f ? '_' : '-' : cyclingGlyph;
				dim = true;
			}

			float glyphWidth = width(glyph, style);

			if (!individual && section.spinning[0]) {
				int phase = ticks % 3;
				if (phase == 0)
					glyph = glyphWidth == 6 ? '-' : glyphWidth == 1 ? '\'' : glyph;
				if (phase == 2)
					glyph = glyphWidth == 6 ? '_' : glyphWidth == 1 ? '.' : glyph;
				dim = phase != 1;
			}

			TextColor textColor = style.getColor();
			int rgb = textColor != null ? textColor.getValue()
				: dim ? ((color & 0xFCFCFC) >> 2) * 3
				: color;

			float standardWidth = section.wideFlaps ? FlapDisplaySection.WIDE_MONOSPACE : FlapDisplaySection.MONOSPACE;
			float offset = individual ? (standardWidth - glyphWidth) / 2f : 0;
			font.prepareText(FormattedCharSequence.codepoint(glyph, style.withColor((TextColor) null)), x + offset,
				4.5f + lineIndex * 16, alpha | rgb, false, false, 0)
				.visit(this);
			x += individual ? standardWidth : glyphWidth;
			return true;
		}

		private float width(int glyph, Style style) {
			return font.getSplitter()
				.stringWidth(FormattedCharSequence.codepoint(glyph, style));
		}

		@Override
		public void acceptGlyph(TextRenderable.Styled drawable) {
			out.computeIfAbsent(drawable.renderType(Font.DisplayMode.NORMAL), $ -> new ArrayList<>())
				.add(new Glyph(drawable, light));
		}
	}

	@Override
	public AABB getRenderBoundingBox(FlapDisplayBlockEntity be) {
		AABB box = new AABB(be.getBlockPos());
		if (!be.isController)
			return box.inflate(1);
		Direction right = be.getDirection()
			.getClockWise();
		BlockPos far = be.getBlockPos()
			.relative(right, be.xSize)
			.below(be.ySize);
		return box.minmax(new AABB(far))
			.inflate(1);
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

}
