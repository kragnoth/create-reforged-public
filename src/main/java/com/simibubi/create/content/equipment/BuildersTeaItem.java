package com.simibubi.create.content.equipment;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class BuildersTeaItem extends Item {

	public BuildersTeaItem(Properties properties) {
		super(properties);
	}

	public static Properties properties(Properties p) {
		return p.stacksTo(16)
			.usingConvertsTo(Items.GLASS_BOTTLE)
			.food(new FoodProperties.Builder().nutrition(1)
				.saturationModifier(.6f)
				.alwaysEdible()
				.build(),
				Consumables.defaultDrink()
					.consumeSeconds(2.1f)
					.onConsume(new ApplyStatusEffectsConsumeEffect(
						new MobEffectInstance(MobEffects.HASTE, 3 * 60 * 20, 0, false, false, false)))
					.build());
	}

}
