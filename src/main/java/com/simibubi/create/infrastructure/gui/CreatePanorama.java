package com.simibubi.create.infrastructure.gui;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.Create;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.Panorama;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

public class CreatePanorama {

	private static final Identifier TEXTURE = Create.asResource("textures/gui/title/background/panorama");

	private static boolean textureLoaded;
	private static float spin;

	public static void render(GuiGraphicsExtractor graphics, int width, int height) {
		Minecraft mc = Minecraft.getInstance();
		loadTexture(mc.getTextureManager());
		double speed = mc.gameRenderer.getGameRenderState().optionsRenderState.panoramaSpeed;
		spin = Mth.wrapDegrees(spin + (float) (mc.getDeltaTracker()
			.getRealtimeDeltaTicks() * speed) * .1f);
		graphics.submitPictureInPictureRenderState(new State(-spin));
		graphics.blit(RenderPipelines.GUI_TEXTURED, Panorama.PANORAMA_OVERLAY, 0, 0, 0, 0, width, height, 16, 128, 16,
			128);
	}

	private static void loadTexture(TextureManager textureManager) {
		if (textureLoaded)
			return;
		textureManager.registerAndLoad(TEXTURE, new CubeMapTexture(TEXTURE));
		textureLoaded = true;
	}

	public record State(float spin) implements PictureInPictureRenderState {

		private static final ScreenRectangle BOUNDS = new ScreenRectangle(0, 0, 1, 1);

		@Override
		public int x0() {
			return 0;
		}

		@Override
		public int x1() {
			return 1;
		}

		@Override
		public int y0() {
			return 0;
		}

		@Override
		public int y1() {
			return 1;
		}

		@Override
		public float scale() {
			return 1;
		}

		@Override
		public @Nullable ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return BOUNDS;
		}
	}

	public static class Renderer extends PictureInPictureRenderer<State> {

		private @Nullable CubeMap cubeMap;

		public Renderer(BufferSource bufferSource) {
			super(bufferSource);
		}

		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected void renderToTexture(State state, PoseStack ms) {
			if (cubeMap == null)
				cubeMap = new CubeMap(TEXTURE);
			cubeMap.render(10, state.spin());
		}

		@Override
		protected String getTextureLabel() {
			return "create:panorama";
		}

		@Override
		public void close() {
			super.close();
			if (cubeMap != null)
				cubeMap.close();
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
