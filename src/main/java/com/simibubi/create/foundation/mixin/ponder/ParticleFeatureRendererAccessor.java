package com.simibubi.create.foundation.mixin.ponder;

import java.util.List;
import java.util.Queue;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer.ParticleBufferCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleFeatureRenderer.class)
public interface ParticleFeatureRendererAccessor {
	@Accessor("availableBuffers")
	Queue<ParticleBufferCache> create$getAvailableBuffers();

	@Accessor("usedBuffers")
	List<ParticleBufferCache> create$getUsedBuffers();
}
