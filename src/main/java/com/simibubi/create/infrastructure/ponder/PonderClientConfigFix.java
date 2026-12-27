package com.simibubi.create.infrastructure.ponder;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import com.mojang.logging.LogUtils;
import com.simibubi.create.Create;

import net.createmod.catnip.api.config.definition.CatnipConfig;
import net.createmod.catnip.api.config.definition.ConfigValue;
import net.createmod.catnip.impl.config.CatnipModConfig;
import net.createmod.catnip.impl.neoforge.service.NeoForgeClientHooksHelper;
import net.createmod.ponder.impl.client.PonderClientConfig;
import net.createmod.ponder.impl.client.gui.PonderSceneRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public final class PonderClientConfigFix {
	private PonderClientConfigFix() {}

	@SubscribeEvent
	static void registerPictureInPicture(RegisterPictureInPictureRenderersEvent event) {
		if (!NeoForgeClientHooksHelper.PIP_RENDERERS.containsKey(PonderSceneRenderState.class))
			event.register(PonderSceneRenderState.class, PonderSlideFix::new);
	}

	@SubscribeEvent
	static void onLoadComplete(FMLLoadCompleteEvent event) {
		event.enqueueWork(() -> {
			loadIfMissing("ponder", PonderClientConfig.INSTANCE, PonderClientConfig.INSTANCE.editingMode);
			loadIfMissing("catnip", CatnipModConfig.INSTANCE, CatnipModConfig.INSTANCE.indicatorScale);
		});
	}

	private static void loadIfMissing(String mod, CatnipConfig root, ConfigValue<?> probe) {
		try {
			probe.get();
			return;
		} catch (IllegalStateException notLoaded) {
		}
		try {
			defaults(root);
			Field byMod = ConfigTracker.class.getDeclaredField("configsByMod");
			byMod.setAccessible(true);
			Method open = ConfigTracker.class.getDeclaredMethod("openConfig", ModConfig.class, Path.class, Path.class);
			open.setAccessible(true);
			@SuppressWarnings("unchecked")
			Map<String, List<ModConfig>> configs = (Map<String, List<ModConfig>>) byMod.get(ConfigTracker.INSTANCE);
			for (ModConfig config : configs.getOrDefault(mod, List.of())) {
				if (config.getType() == ModConfig.Type.CLIENT && config.getLoadedConfig() == null) {
					open.invoke(null, config, FMLPaths.CONFIGDIR.get(), null);
					LogUtils.getLogger().info("Loaded a library's client config late ({})", config.getFileName());
				}
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			LogUtils.getLogger().error("Could not load the client config of {} (its values stay at their defaults if they were set)", mod, e);
		}
	}

	private static void defaults(CatnipConfig config) throws ReflectiveOperationException {
		Field value = ConfigValue.class.getDeclaredField("value");
		value.setAccessible(true);
		for (ConfigValue<?> v : config.values())
			if (value.get(v) == null)
				value.set(v, v.defaultValue);
		for (CatnipConfig nested : config.nested().values())
			defaults(nested);
	}
}
