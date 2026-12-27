package com.simibubi.create.foundation.mixin.ponder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.createmod.ponder.impl.client.scene.PonderWorldParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer.ParticleBufferCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PonderWorldParticles.class, remap = false)
public abstract class PonderWorldParticlesMixin {
	@WrapOperation(method = "render", at = @At(value = "NEW",
		target = "()Lnet/minecraft/client/renderer/feature/ParticleFeatureRenderer$ParticleBufferCache;"))
	private ParticleBufferCache create$pooledBuffer(Operation<ParticleBufferCache> original) {
		var dispatcher = (FeatureRenderDispatcherAccessor) Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
		var pool = (ParticleFeatureRendererAccessor) dispatcher.create$getParticleFeatureRenderer();
		ParticleBufferCache buffer = pool.create$getAvailableBuffers().poll();
		if (buffer == null)
			buffer = original.call();
		pool.create$getUsedBuffers().add(buffer);
		return buffer;
	}
}
