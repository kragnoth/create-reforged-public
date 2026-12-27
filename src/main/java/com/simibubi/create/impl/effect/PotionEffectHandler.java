package com.simibubi.create.impl.effect;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

public class PotionEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(Level level, AABB area, FluidStack fluid) {
		PotionContents contents = fluid.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
		if (!contents.hasEffects() || !(level instanceof ServerLevel serverLevel))
			return;

		for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAffectedByPotions))
			contents.forEachEffect(effectInstance -> {
				MobEffect effect = effectInstance.getEffect()
					.value();
				if (effect.isInstantenous())
					effect.applyInstantenousEffect(serverLevel, null, null, entity, effectInstance.getAmplifier(), 0.5D);
				else
					entity.addEffect(new MobEffectInstance(effectInstance));
			}, 1);
	}
}
