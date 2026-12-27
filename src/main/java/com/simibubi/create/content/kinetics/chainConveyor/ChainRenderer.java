package com.simibubi.create.content.kinetics.chainConveyor;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public final class ChainRenderer {

	private static final RenderType CHAIN = RenderType.create("create_chain",
		RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
			.withTexture("Sampler0", Identifier.withDefaultNamespace("textures/block/iron_chain.png"),
				() -> RenderSystem.getSamplerCache()
					.getRepeat(FilterMode.NEAREST))
			.useLightmap()
			.useOverlay()
			.createRenderSetup());

	private ChainRenderer() {}

	public static void submit(PoseStack ms, SubmitNodeCollector collector, float animation, float length, int lightStart,
		int lightEnd, boolean far) {
		if (!(length > 0) || !Float.isFinite(animation))
			return;
		float radius = far ? 1 / 16f : 1.5f / 16f;
		float minV = far ? 0 : animation - (float) Math.floor(animation);
		float maxV = far ? 1 / 16f : length + minV;
		float minU = far ? 3 / 16f : 0;
		float maxU = far ? 4 / 16f : 3 / 16f;
		float secondU = far ? 0 : 3 / 16f;

		collector.submitCustomGeometry(ms, CHAIN, (pose, vc) -> {
			strip(pose, vc, length, 0, radius, minU, maxU, minV, maxV, lightStart, lightEnd);
			strip(pose, vc, length, radius, 0, minU + secondU, maxU + secondU, minV, maxV, lightStart, lightEnd);
		});
	}

	private static void strip(PoseStack.Pose pose, VertexConsumer vc, float length, float x, float z, float minU,
		float maxU, float minV, float maxV, int lightStart, int lightEnd) {
		vertex(pose, vc, x, length, z, maxU, minV, lightEnd);
		vertex(pose, vc, x, 0, z, maxU, maxV, lightStart);
		vertex(pose, vc, -x, 0, -z, minU, maxV, lightStart);
		vertex(pose, vc, -x, length, -z, minU, minV, lightEnd);
	}

	private static void vertex(PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, float u, float v,
		int light) {
		vc.addVertex(pose, x, y, z)
			.setColor(-1)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(light)
			.setNormal(pose, 0, 1, 0);
	}

}
