package com.simibubi.create.content.schematics.client;

import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;

class SchematicMesh {
	private final FloatArrayList geometry = new FloatArrayList();
	private final IntArrayList colors = new IntArrayList();
	private final IntArrayList lights = new IntArrayList();

	void put(float x, float y, float z, BakedQuad quad, QuadInstance instance) {
		int emission = quad.materialInfo()
			.lightEmission();
		for (int i = 0; i < 4; i++) {
			Vector3fc pos = quad.position(i);
			long uv = quad.packedUV(i);
			geometry.add(pos.x() + x);
			geometry.add(pos.y() + y);
			geometry.add(pos.z() + z);
			geometry.add(UVPair.unpackU(uv));
			geometry.add(UVPair.unpackV(uv));
			colors.add(ARGB.multiply(instance.getColor(i), quad.bakedColors()
				.color(i)));
			lights.add(instance.getLightCoordsWithEmission(i, emission));
		}
	}

	boolean isEmpty() {
		return colors.isEmpty();
	}

	void render(PoseStack.Pose pose, VertexConsumer buffer) {
		float[] g = geometry.elements();
		for (int i = 0, v = 0, count = colors.size(); i < count; i++, v += 5)
			buffer.addVertex(pose, g[v], g[v + 1], g[v + 2])
				.setColor(colors.getInt(i))
				.setUv(g[v + 3], g[v + 4])
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(lights.getInt(i))
				.setNormal(pose, 0, 1, 0);
	}
}
