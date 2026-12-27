package com.simibubi.create.compat.jei.animation;

import java.util.function.Consumer;

import org.joml.Matrix3x2f;
import org.joml.Vector2f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.gui.CustomLightingSettings;

import net.createmod.catnip.api.client.gui.ILightingSettings;
import net.createmod.catnip.api.client.level.SinglePosVirtualBlockGetter;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import net.createmod.catnip.api.client.render.model.BakedModelBufferer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

public class MachineCanvas {

	private static final int LEFT = 80, RIGHT = 80, ABOVE = 48, BELOW = 112;

	public static final ILightingSettings DEFAULT_LIGHTING = CustomLightingSettings.builder()
		.firstLightRotation(12.5f, -45)
		.secondLightRotation(-20, -50)
		.build();

	public final PoseStack ms;
	private final BufferSource buffers;

	private MachineCanvas(PoseStack ms, BufferSource buffers) {
		this.ms = ms;
		this.buffers = buffers;
	}

	public static void submit(GuiGraphicsExtractor graphics, float x, float y, Consumer<MachineCanvas> drawing) {
		Matrix3x2f pose = graphics.pose();
		Vector2f origin = pose.transformPosition(x, y, new Vector2f());
		float scale = pose.m00();
		int x0 = Math.round(origin.x - LEFT * scale);
		int x1 = x0 + Math.round((LEFT + RIGHT) * scale);
		int y0 = Math.round(origin.y - ABOVE * scale);
		int y1 = y0 + Math.round((ABOVE + BELOW) * scale);
		ScreenRectangle scissor = graphics.peekScissorStack();
		graphics.submitPictureInPictureRenderState(new State(x0, y0, x1, y1, scale,
			(origin.x - (x0 + x1) / 2f) / scale, (origin.y - y0) / scale, drawing, scissor,
			PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor)));
	}

	public Element block(BlockState state) {
		return new Element(state, null);
	}

	public Element partial(@Nullable BlockStateModelPart part) {
		return new Element(null, part);
	}

	public VertexConsumer fluidBuffer() {
		return buffers.getBuffer(Sheets.translucentBlockSheet());
	}

	public class Element {
		private final @Nullable BlockState state;
		private final @Nullable BlockStateModelPart part;
		private double xLocal, yLocal, zLocal;
		private double xRot, yRot, zRot;
		private float centre;
		private float scale = 1;
		private @Nullable SpriteShiftEntry shift;
		private float uScroll, vScroll;

		private Element(@Nullable BlockState state, @Nullable BlockStateModelPart part) {
			this.state = state;
			this.part = part;
		}

		public Element atLocal(double x, double y, double z) {
			xLocal = x;
			yLocal = y;
			zLocal = z;
			return this;
		}

		public Element rotate(double x, double y, double z) {
			xRot = x;
			yRot = y;
			zRot = z;
			return this;
		}

		public Element rotateBlock(double x, double y, double z) {
			centre = .5f;
			return rotate(x, y, z);
		}

		public Element scale(float scale) {
			this.scale = scale;
			return this;
		}

		public Element scroll(SpriteShiftEntry shift, float u, float v) {
			this.shift = shift;
			uScroll = u;
			vScroll = v;
			return this;
		}

		public void draw() {
			ms.pushPose();
			ms.scale(scale, scale, scale);
			ms.translate(xLocal, yLocal, zLocal);
			ms.scale(1, -1, 1);
			ms.translate(centre, centre, centre);
			ms.mulPose(Axis.ZP.rotationDegrees((float) zRot));
			ms.mulPose(Axis.XP.rotationDegrees((float) xRot));
			ms.mulPose(Axis.YP.rotationDegrees((float) yRot));
			ms.translate(-centre, -centre, -centre);
			if (state != null)
				drawState(state);
			else if (part != null && shift != null)
				drawScrolled(part, shift, uScroll, vScroll);
			else if (part != null)
				drawPart(part);
			ms.popPose();
		}
	}

	private void drawState(BlockState state) {
		SinglePosVirtualBlockGetter level = SinglePosVirtualBlockGetter.createFullBright();
		level.blockState(state);
		BakedModelBufferer.bufferModel(Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state), BlockPos.ZERO, level, state, ms,
			(layer, shade) -> buffers.getBuffer(layer == ChunkSectionLayer.TRANSLUCENT
				? Sheets.translucentBlockItemSheet()
				: Sheets.cutoutBlockSheet()));
	}

	private void drawPart(BlockStateModelPart part) {
		QuadInstance instance = new QuadInstance();
		instance.setColor(-1);
		instance.setLightCoords(LightCoordsUtil.FULL_BRIGHT);
		instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
		VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
		for (Direction side : Direction.values())
			part.getQuads(side)
				.forEach(quad -> buffer.putBakedQuad(ms.last(), quad, instance));
		part.getQuads(null)
			.forEach(quad -> buffer.putBakedQuad(ms.last(), quad, instance));
	}

	private void drawScrolled(BlockStateModelPart part, SpriteShiftEntry shift, float uScroll, float vScroll) {
		VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
		float du = shift.getTarget()
			.getU0()
			- shift.getOriginal()
				.getU0() + uScroll;
		float dv = shift.getTarget()
			.getV0()
			- shift.getOriginal()
				.getV0() + vScroll;
		for (Direction side : Direction.values())
			part.getQuads(side)
				.forEach(quad -> putScrolled(buffer, quad, du, dv));
		part.getQuads(null)
			.forEach(quad -> putScrolled(buffer, quad, du, dv));
	}

	private void putScrolled(VertexConsumer buffer, BakedQuad quad, float du, float dv) {
		Direction normal = quad.direction();
		for (int i = 0; i < 4; i++) {
			Vector3fc pos = quad.position(i);
			long uv = quad.packedUV(i);
			buffer.addVertex(ms.last(), pos.x(), pos.y(), pos.z())
				.setColor(-1)
				.setUv(UVPair.unpackU(uv) + du, UVPair.unpackV(uv) + dv)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightCoordsUtil.FULL_BRIGHT)
				.setNormal(ms.last(), normal.getStepX(), normal.getStepY(), normal.getStepZ());
		}
	}

	public record State(int x0, int y0, int x1, int y1, float scale, float originX, float originY,
		Consumer<MachineCanvas> drawing, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
		implements PictureInPictureRenderState {
	}

	public static class Renderer extends PictureInPictureRenderer<State> {
		public Renderer(BufferSource bufferSource) {
			super(bufferSource);
		}

		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected void renderToTexture(State state, PoseStack ms) {
			DEFAULT_LIGHTING.apply();
			ms.scale(1, 1, -1);
			ms.translate(state.originX(), state.originY(), 0);
			state.drawing()
				.accept(new MachineCanvas(ms, bufferSource));
			bufferSource.endBatch();
		}

		@Override
		protected float getTranslateY(int height, int guiScale) {
			return 0;
		}

		@Override
		protected String getTextureLabel() {
			return "create:jei_machine";
		}
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	public static final class Registration {
		@SubscribeEvent
		static void register(RegisterPictureInPictureRenderersEvent event) {
			event.register(State.class, Renderer::new);
		}
	}
}
