package com.simibubi.create.infrastructure.ponder;

import com.mojang.blaze3d.vertex.PoseStack;

import net.createmod.ponder.impl.client.gui.PonderSceneRenderState;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;

final class PonderSlideFix extends PonderSceneRenderer {
	PonderSlideFix(BufferSource bufferSource) {
		super(bufferSource);
	}

	@Override
	protected void renderToTexture(PonderSceneRenderState state, PoseStack poseStack) {
		super.renderToTexture(new PonderSceneRenderState(state.pose(), state.scene(), state.width(), state.height(),
			state.slide() * state.window().guiScale, state.finishingFlash(), state.partialTicks(), state.window()), poseStack);
	}
}
