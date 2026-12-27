package com.simibubi.create.foundation.lib.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidRenderer {

	public static void renderFluidBox(FluidStack fluid, float xMin, float yMin, float zMin, float xMax, float yMax,
		float zMax, PoseStack ms, SubmitNodeCollector collector, int light, boolean renderBottom,
		boolean invertGasses) {
		if (fluid.isEmpty())
			return;

		FluidModel model = Minecraft.getInstance()
			.getModelManager()
			.getFluidStateModelSet()
			.get(fluid.getFluid()
				.defaultFluidState());
		TextureAtlasSprite sprite = model.stillMaterial()
			.sprite();
		int color = tint(model.tintSource(), fluid);
		int emission = fluid.getFluidType()
			.getLightLevel();
		int packedLight = LightCoordsUtil.max(light, LightCoordsUtil.pack(emission, 0));

		Box box = new Box(sprite, color, packedLight, xMin, yMin, zMin, xMax, yMax, zMax, renderBottom);
		collector.submitCustomGeometry(ms, Sheets.translucentBlockSheet(), box::emit);
	}

	public static void renderFluidStream(FluidStack fluid, Direction side, float radius, float progress,
		boolean inbound, PoseStack ms, SubmitNodeCollector collector, int light) {
		if (fluid.isEmpty() || progress <= 0)
			return;
		float edge = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
		float length = .5f * Math.min(progress, 1);
		float from = inbound ? edge : .5f;
		float to = inbound ? edge + (.5f - edge) * (length * 2) : .5f + (edge - .5f) * (length * 2);
		float a = Math.min(from, to);
		float b = Math.max(from, to);
		float min = .5f - radius;
		float max = .5f + radius;
		switch (side.getAxis()) {
		case X -> renderFluidBox(fluid, a, min, min, b, max, max, ms, collector, light, true, false);
		case Y -> renderFluidBox(fluid, min, a, min, max, b, max, ms, collector, light, true, false);
		case Z -> renderFluidBox(fluid, min, min, a, max, max, b, ms, collector, light, true, false);
		}
	}

	public static void renderFluidBox(FluidStack fluid, float xMin, float yMin, float zMin, float xMax, float yMax,
		float zMax, PoseStack.Pose pose, VertexConsumer buffer, int light) {
		if (fluid.isEmpty())
			return;
		FluidModel model = Minecraft.getInstance()
			.getModelManager()
			.getFluidStateModelSet()
			.get(fluid.getFluid()
				.defaultFluidState());
		new Box(model.stillMaterial()
			.sprite(), tint(model.tintSource(), fluid), light, xMin, yMin, zMin, xMax, yMax, zMax, true)
				.emit(pose, buffer);
	}
	public static int tint(BlockTintSource tintSource, FluidStack fluid) {
		if (tintSource == null)
			return -1;
		int color = tintSource instanceof FluidTintSource fluidTint ? fluidTint.colorAsStack(fluid)
			: tintSource.color(fluid.getFluid()
				.defaultFluidState()
				.createLegacyBlock());
		return (color >>> 24) == 0 ? color | 0xFF000000 : color;
	}

	private record Box(TextureAtlasSprite sprite, int color, int light, float x0, float y0, float z0, float x1,
		float y1, float z1, boolean renderBottom) {

		void emit(PoseStack.Pose pose, VertexConsumer vc) {
			for (Direction side : Direction.values()) {
				if (side == Direction.DOWN && !renderBottom)
					continue;
				tiles(pose, vc, side);
			}
		}

		private void tiles(PoseStack.Pose pose, VertexConsumer vc, Direction side) {
			Direction.Axis axis = side.getAxis();
			float[] xs = cuts(x0, x1, axis != Direction.Axis.X);
			float[] ys = cuts(y0, y1, axis != Direction.Axis.Y);
			float[] zs = cuts(z0, z1, axis != Direction.Axis.Z);
			for (int x = 1; x < xs.length; x++)
				for (int y = 1; y < ys.length; y++)
					for (int z = 1; z < zs.length; z++)
						face(pose, vc, side, xs[x - 1], ys[y - 1], zs[z - 1], xs[x], ys[y], zs[z]);
		}

		private void face(PoseStack.Pose pose, VertexConsumer vc, Direction side, float x0, float y0, float z0,
			float x1, float y1, float z1) {
			float tileX = (float) Math.floor(x0);
			float tileY = (float) Math.floor(y0);
			float tileZ = (float) Math.floor(z0);
			float[][] corners = switch (side) {
				case UP -> new float[][] { { x0, y1, z0 }, { x0, y1, z1 }, { x1, y1, z1 }, { x1, y1, z0 } };
				case DOWN -> new float[][] { { x0, y0, z1 }, { x0, y0, z0 }, { x1, y0, z0 }, { x1, y0, z1 } };
				case NORTH -> new float[][] { { x1, y1, z0 }, { x1, y0, z0 }, { x0, y0, z0 }, { x0, y1, z0 } };
				case SOUTH -> new float[][] { { x0, y1, z1 }, { x0, y0, z1 }, { x1, y0, z1 }, { x1, y1, z1 } };
				case WEST -> new float[][] { { x0, y1, z0 }, { x0, y0, z0 }, { x0, y0, z1 }, { x0, y1, z1 } };
				case EAST -> new float[][] { { x1, y1, z1 }, { x1, y0, z1 }, { x1, y0, z0 }, { x1, y1, z0 } };
			};
			Matrix4f matrix = pose.pose();
			Vector3f normal = pose.transformNormal(side.getUnitVec3f(), new Vector3f());
			Vector3f pos = new Vector3f();
			for (float[] c : corners) {
				float u;
				float v;
				switch (side.getAxis()) {
				case Y -> {
					u = c[0] - tileX;
					v = c[2] - tileZ;
				}
				case X -> {
					u = c[2] - tileZ;
					v = 1 - (c[1] - tileY);
				}
				default -> {
					u = c[0] - tileX;
					v = 1 - (c[1] - tileY);
				}
				}
				matrix.transformPosition(c[0], c[1], c[2], pos);
				vc.addVertex(pos.x, pos.y, pos.z, color, sprite.getU(u), sprite.getV(v),
					OverlayTexture.NO_OVERLAY, light, normal.x, normal.y, normal.z);
			}
		}

		private static float[] cuts(float from, float to, boolean tiled) {
			int first = (int) Math.floor(from) + 1;
			int count = tiled ? Math.max(0, (int) Math.ceil(to) - first) : 0;
			float[] cuts = new float[count + 2];
			cuts[0] = from;
			for (int i = 0; i < count; i++)
				cuts[i + 1] = first + i;
			cuts[count + 1] = to;
			return cuts;
		}
	}

}
