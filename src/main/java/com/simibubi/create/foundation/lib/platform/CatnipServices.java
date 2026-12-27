package com.simibubi.create.foundation.lib.platform;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

public final class CatnipServices {
	public static final Platform PLATFORM = new Platform();

	private CatnipServices() {}

	public static final class Platform {
		public Env getEnv() {
			return FMLEnvironment.getDist() == Dist.CLIENT ? Env.CLIENT : Env.SERVER;
		}

		public boolean isDevelopmentEnvironment() {
			return !FMLEnvironment.isProduction();
		}
	}

	public enum Env {
		CLIENT, SERVER;

		public boolean isClient() {
			return this == CLIENT;
		}

		public boolean isServer() {
			return this == SERVER;
		}
	}
}
