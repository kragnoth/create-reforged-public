package com.simibubi.create.foundation.mixin.ponder;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.createmod.ponder.api.client.level.PonderLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PonderLevel.class, remap = false)
public abstract class PonderLevelMixin {
	@ModifyExpressionValue(method = "lambda$restore$1", at = @At(value = "FIELD",
		target = "Lnet/createmod/ponder/api/client/level/PonderLevel;originalEntities:Ljava/util/List;"))
	private List<Entity> create$restoreIntoLevel(List<Entity> originalEntities) {
		return ((PonderLevel) (Object) this).getEntityList();
	}
}
