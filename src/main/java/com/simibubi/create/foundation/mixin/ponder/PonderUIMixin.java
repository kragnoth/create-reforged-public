package com.simibubi.create.foundation.mixin.ponder;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.createmod.ponder.api.client.scene.PonderScene;
import net.createmod.ponder.impl.client.gui.PonderUI;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PonderUI.class, remap = false)
public abstract class PonderUIMixin {
	@Shadow
	@Final
	private List<PonderScene> scenes;

	@ModifyExpressionValue(method = "renderVisibleScenes", at = @At(value = "INVOKE",
		target = "Lnet/createmod/catnip/api/animation/LerpedFloat;getValue(F)F"))
	private float create$clampScroll(float lazyIndex) {
		return Mth.clamp(lazyIndex, 0, scenes.size() - 1);
	}

	@ModifyExpressionValue(method = "renderWidgets", at = @At(value = "INVOKE",
		target = "Lnet/createmod/catnip/api/animation/LerpedFloat;getValue(F)F", ordinal = 1))
	private float create$clampWidgetScroll(float lazyIndex) {
		return Mth.clamp(lazyIndex, 0, scenes.size() - 1);
	}
}
