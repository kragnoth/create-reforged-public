package com.simibubi.create.foundation.damageTypes;

import org.jspecify.annotations.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class CreateDamageSources {

	public static DamageSource crush(Level level) {
		return source(level, AllDamageTypes.CRUSH);
	}

	public static DamageSource drill(Level level) {
		return source(level, AllDamageTypes.DRILL);
	}

	public static DamageSource saw(Level level) {
		return source(level, AllDamageTypes.SAW);
	}

	public static DamageSource roller(Level level) {
		return source(level, AllDamageTypes.ROLLER);
	}

	public static DamageSource potatoCannon(Level level, @Nullable Entity projectile, @Nullable Entity shooter) {
		return new DamageSource(level.registryAccess()
			.lookupOrThrow(Registries.DAMAGE_TYPE)
			.getOrThrow(AllDamageTypes.POTATO_CANNON), projectile, shooter);
	}

	public static DamageSource cuckooSurprise(Level level) {
		return source(level, AllDamageTypes.CUCKOO_SURPRISE);
	}

	public static boolean hurt(Entity entity, DamageSource source, float amount) {
		return entity.level() instanceof ServerLevel serverLevel && entity.hurtServer(serverLevel, source, amount);
	}

	public static DamageSource runOver(Level level, Entity carriage) {
		return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
			.getOrThrow(AllDamageTypes.RUN_OVER), carriage);
	}
	private static DamageSource source(Level level, ResourceKey<DamageType> key) {
		return new DamageSource(level.registryAccess()
			.lookupOrThrow(Registries.DAMAGE_TYPE)
			.getOrThrow(key), null, null);
	}

	private CreateDamageSources() {}

}
