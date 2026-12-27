package com.simibubi.create.foundation.gui;

import java.nio.ByteBuffer;

import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;

import net.createmod.catnip.api.client.gui.ILightingSettings;

public class CustomLightingSettings implements ILightingSettings {

	private Vector3f light1;
	private Vector3f light2;
	private GpuBuffer buffer;

	protected CustomLightingSettings(float yRot, float xRot) {
		init(yRot, xRot, 0, 0, false);
	}

	protected CustomLightingSettings(float yRot1, float xRot1, float yRot2, float xRot2) {
		init(yRot1, xRot1, yRot2, xRot2, true);
	}

	protected void init(float yRot1, float xRot1, float yRot2, float xRot2, boolean doubleLight) {
		light1 = direction(yRot1, xRot1);
		light2 = doubleLight ? direction(yRot2, xRot2) : new Vector3f();
	}

	private static Vector3f direction(float yRot, float xRot) {
		return new Vector3f(0, 0, 1).rotate(Axis.YP.rotationDegrees(yRot))
			.rotate(Axis.XN.rotationDegrees(xRot));
	}

	@Override
	public void apply() {
		if (buffer == null)
			try (MemoryStack stack = MemoryStack.stackPush()) {
				ByteBuffer lights = Std140Builder.onStack(stack, Lighting.UBO_SIZE)
					.putVec3(light1)
					.putVec3(light2)
					.get();
				buffer = RenderSystem.getDevice()
					.createBuffer(() -> "Create custom lighting", GpuBuffer.USAGE_UNIFORM, lights);
			}
		RenderSystem.setShaderLights(buffer.slice(0, Lighting.UBO_SIZE));
	}

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {

		private float yRot1, xRot1;
		private float yRot2, xRot2;
		private boolean doubleLight;

		public Builder firstLightRotation(float yRot, float xRot) {
			yRot1 = yRot;
			xRot1 = xRot;
			return this;
		}

		public Builder secondLightRotation(float yRot, float xRot) {
			yRot2 = yRot;
			xRot2 = xRot;
			doubleLight = true;
			return this;
		}

		public Builder doubleLight() {
			doubleLight = true;
			return this;
		}

		public CustomLightingSettings build() {
			return doubleLight ? new CustomLightingSettings(yRot1, xRot1, yRot2, xRot2)
				: new CustomLightingSettings(yRot1, xRot1);
		}

	}

}
