package com.simibubi.create.foundation.damageTypes;

import com.simibubi.create.Create;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class AllDamageTypes {

	public static final ResourceKey<DamageType> CRUSH =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("crush"));

	public static final ResourceKey<DamageType> DRILL =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("mechanical_drill"));

	public static final ResourceKey<DamageType> SAW =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("mechanical_saw"));

	public static final ResourceKey<DamageType> ROLLER =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("mechanical_roller"));
	public static final ResourceKey<DamageType> POTATO_CANNON =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("potato_cannon"));

	public static final ResourceKey<DamageType> CUCKOO_SURPRISE =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("cuckoo_surprise"));
	public static final ResourceKey<DamageType> RUN_OVER =
		ResourceKey.create(Registries.DAMAGE_TYPE, Create.asResource("run_over"));
	private AllDamageTypes() {}

}
