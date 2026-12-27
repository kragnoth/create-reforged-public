package com.simibubi.create.foundation.lib.outliner;

import java.util.ArrayList;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import net.createmod.catnip.api.theme.Color;

import net.createmod.catnip.api.client.outliner.Outline;
import net.createmod.catnip.api.client.render.BindableTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import java.util.HashMap;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import net.createmod.catnip.api.client.outliner.ItemOutline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
public class Outliner {
	public static final float LINE_PIXELS = 3.0f;

	private static final Outliner INSTANCE = new Outliner();
	private final Map<Object, ShownItem> items = new HashMap<>();

	public static Outliner getInstance() {
		return INSTANCE;
	}

	private static net.createmod.catnip.api.client.outliner.Outliner catnip() {
		return net.createmod.catnip.api.client.outliner.Outliner.getInstance();
	}

	public OutlineParams showLine(Object slot, Vec3 start, Vec3 end) {
		return new OutlineParams(catnip().showLine(slot, start, end));
	}

	public OutlineParams endChasingLine(Object slot, Vec3 start, Vec3 end, float chasingProgress, boolean lockStart) {
		return new OutlineParams(catnip().endChasingLine(slot, start, end, chasingProgress, lockStart));
	}

	public OutlineParams showAABB(Object slot, AABB bb, int ttl) {
		return new OutlineParams(catnip().showAABB(slot, bb, ttl));
	}

	public OutlineParams showAABB(Object slot, AABB bb) {
		return new OutlineParams(catnip().showAABB(slot, bb));
	}

	public OutlineParams chaseAABB(Object slot, AABB bb) {
		return new OutlineParams(catnip().chaseAABB(slot, bb));
	}

	public OutlineParams showCluster(Object slot, Iterable<BlockPos> selection) {
		return new OutlineParams(catnip().showCluster(slot, selection));
	}

	public OutlineParams showItem(Object slot, Vec3 pos, ItemStack stack) {
		items.put(slot, new ShownItem(pos, stack));
		return new OutlineParams(catnip().showItem(slot, pos, stack));
	}

	public void keep(Object slot) {
		catnip().keep(slot);
	}

	public void remove(Object slot) {
		catnip().remove(slot);
	}

	public Optional<OutlineParams> edit(Object slot) {
		return catnip().edit(slot)
			.map(OutlineParams::new);
	}

	public void tickOutlines() {}

	public void clear() {
		for (Object slot : new ArrayList<>(catnip().getOutlines()
			.keySet()))
			catnip().remove(slot);
	}

	public void submit(SubmitCustomGeometryEvent event) {
		if (items.isEmpty())
			return;
		var outlines = catnip().getOutlines();
		items.keySet()
			.removeIf(slot -> {
				var entry = outlines.get(slot);
				return entry == null || !(entry.getOutline() instanceof ItemOutline);
			});
		Minecraft mc = Minecraft.getInstance();
		PoseStack ms = event.getPoseStack();
		Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
		for (ShownItem item : items.values()) {
			ItemStackRenderState state = new ItemStackRenderState();
			mc.getItemModelResolver()
				.updateForTopItem(state, item.stack(), ItemDisplayContext.FIXED, mc.level, null, 0);
			ms.pushPose();
			ms.translate(item.pos().x - camera.x, item.pos().y - camera.y, item.pos().z - camera.z);
			state.submit(ms, event.getSubmitNodeCollector(), 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();
		}
	}

	private record ShownItem(Vec3 pos, ItemStack stack) {}

	public static class OutlineParams {
		private final Outline.OutlineParams delegate;
		public int color = 0xFFFFFFFF;
		public float lineWidth = 1 / 32f;
		public boolean lineNormals = true;
		public boolean cull = true;
		public boolean loops;
		public int lightmap = 0xF000F0;
		@Nullable public Direction highlightedFace;
		@Nullable public Object faceTexture, highlightedFaceTexture;

		public OutlineParams() {
			this(new Outline.OutlineParams());
		}

		private OutlineParams(Outline.OutlineParams delegate) {
			this.delegate = delegate;
		}

		public OutlineParams colored(int color) {
			this.color = color;
			delegate.colored(color);
			return this;
		}

		public OutlineParams colored(Color c) {
			return colored(c.getRGB());
		}

		public OutlineParams lightmap(int light) {
			lightmap = light;
			delegate.lightmap(light);
			return this;
		}

		public OutlineParams lineWidth(float width) {
			lineWidth = width;
			delegate.lineWidth(width);
			return this;
		}

		public OutlineParams withFaceTexture(@Nullable Object texture) {
			faceTexture = texture;
			delegate.withFaceTexture(texture instanceof BindableTexture t ? t : null);
			return this;
		}

		public OutlineParams withFaceTextures(@Nullable Object texture, @Nullable Object highlightTexture) {
			faceTexture = texture;
			highlightedFaceTexture = highlightTexture;
			delegate.withFaceTextures(texture instanceof BindableTexture t ? t : null,
				highlightTexture instanceof BindableTexture h ? h : null);
			return this;
		}

		public OutlineParams clearTextures() {
			return withFaceTextures(null, null);
		}

		public OutlineParams highlightFace(@Nullable Direction face) {
			highlightedFace = face;
			delegate.highlightFace(face);
			return this;
		}

		public OutlineParams disableLineNormals() {
			lineNormals = false;
			delegate.disableLineNormals();
			return this;
		}

		public OutlineParams disableCull() {
			cull = false;
			delegate.disableCull();
			return this;
		}

		public OutlineParams loops() {
			loops = true;
			return this;
		}

		public float getLineWidth() {
			return delegate.getLineWidth();
		}

		@Nullable
		public Direction getHighlightedFace() {
			return delegate.getHighlightedFace();
		}
	}
}
